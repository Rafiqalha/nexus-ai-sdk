import { Injectable, BadRequestException, NotFoundException, UnauthorizedException } from '@nestjs/common';
import { DataSource } from 'typeorm';
import * as crypto from 'crypto';
import { UserEntity } from './entities/user.entity';
import { AccountEntity } from './entities/account.entity';
import { JournalEntryEntity } from './entities/journal-entry.entity';
import { LedgerEntryEntity } from './entities/ledger-entry.entity';
import { AuditLogEntity } from './entities/audit-log.entity';

export function hashPin(pin: string): string {
  return crypto.createHash('sha256').update(pin).digest('hex');
}

@Injectable()
export class LedgerService {
  constructor(private readonly dataSource: DataSource) {}

  private async dispatchPushNotification(userId: string, title: string, message: string, metadata?: Record<string, any>) {
    try {
      const response = await fetch('http://localhost:3004/v1/notifications/push', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ user_id: userId, title, message, metadata }),
      });
      if (response.ok) {
        console.log(`[Notification Dispatch] Push sent to user ${userId}`);
      }
    } catch (e) {
      console.warn(`[Notification Dispatch Warning] Failed to reach notification service: ${(e as Error).message}`);
    }
  }

  private async getOrCreateUser(userId: string, queryRunnerManager?: any): Promise<UserEntity> {
    const manager = queryRunnerManager || this.dataSource.manager;
    let user = await manager.findOne(UserEntity, { where: { id: userId } });
    if (!user) {
      user = manager.create(UserEntity, {
        id: userId,
        phone_number: `0812${Math.floor(10000000 + Math.random() * 90000000)}`,
        pin_hash: hashPin('123456'), // Default PIN for test users: 123456
        full_name: `User ${userId}`,
      });
      await manager.save(user);
    }
    return user;
  }

  async getOrCreateUserAccount(userId: string, queryRunnerManager?: any): Promise<AccountEntity> {
    const manager = queryRunnerManager || this.dataSource.manager;
    await this.getOrCreateUser(userId, manager);
    let account = await manager.findOne(AccountEntity, { where: { user_id: userId, account_type: 'USER' } });
    if (!account) {
      const cleanNum = userId.replace(/\D/g, '') || '123456';
      const vaNum = `880${cleanNum.padEnd(9, '0').slice(0, 9)}`;
      account = manager.create(AccountEntity, {
        user_id: userId,
        account_number: vaNum,
        account_type: 'USER',
        balance: 1500000.0, // Default initial balance
        currency: 'IDR',
        status: 'ACTIVE',
      });
      await manager.save(account);

      // Seed 20 dummy transactions for clean filtering test
      await this.seedDummyTransactions(account, manager);
    }
    return account;
  }

  private async seedDummyTransactions(account: AccountEntity, manager: any) {
    const dummyTypes = ['TOPUP', 'TRANSFER', 'TOPUP', 'TRANSFER', 'TRANSFER'];
    const dummyDescs = [
      'Top Up via Virtual Account BCA',
      'Transfer ke Budi Santoso',
      'Top Up via Virtual Account Mandiri',
      'Transfer ke Siti Rahma',
      'Transfer ke Merchant Kopi Kenangan',
    ];

    let currentBalance = 500000.0;
    const now = Date.now();

    for (let i = 20; i >= 1; i--) {
      const isTopUp = i % 2 === 0;
      const amount = isTopUp ? 100000.0 * (i % 5 + 1) : 25000.0 * (i % 4 + 1);
      const entryType = isTopUp ? 'CREDIT' : 'DEBIT';

      if (isTopUp) {
        currentBalance += amount;
      } else {
        currentBalance = Math.max(0, currentBalance - amount);
      }

      const txDate = new Date(now - i * 86400000 / 2); // Spread across last 10 days
      const refId = `${isTopUp ? 'VA-TOPUP' : 'TRF'}-SEED-${i}-${Date.now()}`;

      const journal = manager.create(JournalEntryEntity, {
        reference_id: refId,
        type: isTopUp ? 'TOPUP' : 'TRANSFER',
        description: dummyDescs[i % dummyDescs.length],
        status: 'SUCCESS',
        created_at: txDate,
      });
      await manager.save(journal);

      const ledger = manager.create(LedgerEntryEntity, {
        journal_entry_id: journal.id,
        account_id: account.id,
        entry_type: entryType,
        amount,
        balance_after: currentBalance,
        created_at: txDate,
      });
      await manager.save(ledger);
    }

    account.balance = currentBalance;
    await manager.save(account);
  }

  private async getOrCreateSystemClearingAccount(queryRunnerManager?: any): Promise<AccountEntity> {
    const manager = queryRunnerManager || this.dataSource.manager;
    let account = await manager.findOne(AccountEntity, { where: { account_type: 'SYSTEM_VA_CLEARING' } });
    if (!account) {
      account = manager.create(AccountEntity, {
        user_id: 'SYSTEM',
        account_number: '000000000000',
        account_type: 'SYSTEM_VA_CLEARING',
        balance: 0.0,
        currency: 'IDR',
        status: 'ACTIVE',
      });
      await manager.save(account);
    }
    return account;
  }

  async getAccountMe(userId: string) {
    const account = await this.getOrCreateUserAccount(userId);

    const entries = await this.dataSource.manager.find(LedgerEntryEntity, {
      where: { account_id: account.id },
      order: { created_at: 'DESC' },
      take: 5,
    });

    const recentTransactions = await Promise.all(
      entries.map(async (entry) => {
        const journal = await this.dataSource.manager.findOne(JournalEntryEntity, {
          where: { id: entry.journal_entry_id },
        });
        return {
          id: entry.id,
          reference_id: journal?.reference_id || '',
          type: journal?.type || 'UNKNOWN',
          entry_type: entry.entry_type,
          amount: entry.amount,
          balance_after: entry.balance_after,
          description: journal?.description || '',
          created_at: entry.created_at,
        };
      })
    );

    return {
      status: 'SUCCESS',
      account: {
        id: account.id,
        user_id: account.user_id,
        account_number: account.account_number,
        balance: account.balance,
        currency: account.currency,
        status: account.status,
      },
      recent_transactions: recentTransactions,
    };
  }

  async getTransactions(
    userId: string,
    type?: string,
    status?: string,
    startDate?: string,
    endDate?: string,
    limit = 50,
    offset = 0
  ) {
    const account = await this.getOrCreateUserAccount(userId);

    const entries = await this.dataSource.manager.find(LedgerEntryEntity, {
      where: { account_id: account.id },
      order: { created_at: 'DESC' },
    });

    let items = await Promise.all(
      entries.map(async (entry) => {
        const journal = await this.dataSource.manager.findOne(JournalEntryEntity, {
          where: { id: entry.journal_entry_id },
        });
        return {
          id: entry.id,
          reference_id: journal?.reference_id || '',
          type: journal?.type || 'UNKNOWN',
          entry_type: entry.entry_type,
          amount: entry.amount,
          balance_after: entry.balance_after,
          description: journal?.description || '',
          status: journal?.status || 'SUCCESS',
          created_at: entry.created_at,
        };
      })
    );

    // Apply filtering
    if (type && type.toUpperCase() !== 'ALL') {
      items = items.filter((i) => i.type.toUpperCase() === type.toUpperCase());
    }

    if (status && status.toUpperCase() !== 'ALL') {
      items = items.filter((i) => i.status.toUpperCase() === status.toUpperCase());
    }

    if (startDate) {
      const startMs = new Date(startDate).getTime();
      items = items.filter((i) => new Date(i.created_at).getTime() >= startMs);
    }

    if (endDate) {
      const endMs = new Date(endDate).getTime();
      items = items.filter((i) => new Date(i.created_at).getTime() <= endMs);
    }

    const totalCount = items.length;
    const paginatedItems = items.slice(offset, offset + limit);

    return {
      status: 'SUCCESS',
      total: totalCount,
      limit,
      offset,
      transactions: paginatedItems,
    };
  }

  async requestTopUpVirtualAccount(userId: string, amount: number, bankCode = 'BCA') {
    if (amount <= 0) {
      throw new BadRequestException('Top up amount must be greater than 0');
    }

    const account = await this.getOrCreateUserAccount(userId);
    const referenceId = `VA-TOPUP-${Date.now()}-${Math.floor(1000 + Math.random() * 9000)}`;

    const auditLog = this.dataSource.manager.create(AuditLogEntity, {
      user_id: userId,
      event_type: 'TOPUP_REQUEST',
      metadata: { amount, bank_code: bankCode, virtual_account: account.account_number, reference_id: referenceId },
    });
    await this.dataSource.manager.save(auditLog);

    return {
      status: 'SUCCESS',
      message: 'Virtual Account created',
      reference_id: referenceId,
      virtual_account_number: account.account_number,
      amount,
      bank_code: bankCode,
      payment_status: 'PENDING',
    };
  }

  async handleTopUpWebhook(referenceId: string, accountNo: string, amount: number, paymentStatus = 'PAID') {
    if (amount <= 0) {
      throw new BadRequestException('Webhook amount must be greater than 0');
    }

    const queryRunner = this.dataSource.createQueryRunner();
    await queryRunner.connect();
    await queryRunner.startTransaction();

    try {
      const existingJournal = await queryRunner.manager.findOne(JournalEntryEntity, {
        where: { reference_id: referenceId },
      });
      if (existingJournal) {
        await queryRunner.rollbackTransaction();
        return {
          status: 'SUCCESS',
          message: 'Webhook already processed (Idempotent)',
          reference_id: referenceId,
        };
      }

      let userAccount = await queryRunner.manager.findOne(AccountEntity, {
        where: { account_number: accountNo },
      });
      if (!userAccount) {
        throw new NotFoundException(`Account with number ${accountNo} not found`);
      }

      let systemAccount = await this.getOrCreateSystemClearingAccount(queryRunner.manager);

      userAccount = await queryRunner.manager.findOne(AccountEntity, {
        where: { id: userAccount.id },
        lock: { mode: 'pessimistic_write' },
      });

      systemAccount = await queryRunner.manager.findOne(AccountEntity, {
        where: { id: systemAccount.id },
        lock: { mode: 'pessimistic_write' },
      });

      userAccount.balance = Number(userAccount.balance) + Number(amount);
      systemAccount.balance = Number(systemAccount.balance) - Number(amount);

      await queryRunner.manager.save(userAccount);
      await queryRunner.manager.save(systemAccount);

      const journal = queryRunner.manager.create(JournalEntryEntity, {
        reference_id: referenceId,
        type: 'TOPUP',
        description: `Top up VA ${accountNo} via Payment Gateway`,
        status: paymentStatus === 'PAID' ? 'SUCCESS' : 'FAILED',
      });
      await queryRunner.manager.save(journal);

      const debitEntry = queryRunner.manager.create(LedgerEntryEntity, {
        journal_entry_id: journal.id,
        account_id: systemAccount.id,
        entry_type: 'DEBIT',
        amount,
        balance_after: systemAccount.balance,
      });

      const creditEntry = queryRunner.manager.create(LedgerEntryEntity, {
        journal_entry_id: journal.id,
        account_id: userAccount.id,
        entry_type: 'CREDIT',
        amount,
        balance_after: userAccount.balance,
      });

      await queryRunner.manager.save([debitEntry, creditEntry]);

      const auditLog = queryRunner.manager.create(AuditLogEntity, {
        user_id: userAccount.user_id,
        event_type: 'TOPUP_WEBHOOK',
        metadata: { reference_id: referenceId, account_number: accountNo, amount, new_balance: userAccount.balance },
      });
      await queryRunner.manager.save(auditLog);

      await queryRunner.commitTransaction();

      // Dispatch Push Notification
      this.dispatchPushNotification(
        userAccount.user_id,
        'Top Up Berhasil 💰',
        `Saldo sebesar Rp ${amount.toLocaleString('id-ID')} telah berhasil masuk ke rekening Anda.`,
        { reference_id: referenceId, amount }
      );

      return {
        status: 'SUCCESS',
        message: 'Top up webhook processed successfully',
        reference_id: referenceId,
        account_number: accountNo,
        amount,
        new_balance: userAccount.balance,
      };
    } catch (err) {
      await queryRunner.rollbackTransaction();
      throw err;
    } finally {
      await queryRunner.release();
    }
  }

  async transfer(userId: string, recipientAccountNo: string, amount: number, pin: string, note?: string) {
    if (amount <= 0) {
      throw new BadRequestException('Transfer amount must be greater than 0');
    }

    if (!pin || pin.trim().length !== 6) {
      throw new BadRequestException('PIN must be 6 digits');
    }

    const user = await this.getOrCreateUser(userId);
    const inputPinHash = hashPin(pin);
    if (user.pin_hash !== inputPinHash) {
      throw new UnauthorizedException('Invalid PIN');
    }

    const senderAccount = await this.getOrCreateUserAccount(userId);
    const recipientAccount = await this.dataSource.manager.findOne(AccountEntity, {
      where: { account_number: recipientAccountNo },
    });

    if (!recipientAccount) {
      throw new NotFoundException(`Recipient account number ${recipientAccountNo} not found`);
    }

    if (senderAccount.id === recipientAccount.id) {
      throw new BadRequestException('Cannot transfer to your own account');
    }

    const queryRunner = this.dataSource.createQueryRunner();
    await queryRunner.connect();
    await queryRunner.startTransaction();

    try {
      const accountIds = [senderAccount.id, recipientAccount.id].sort();

      let lockedSender: AccountEntity;
      let lockedRecipient: AccountEntity;

      for (const id of accountIds) {
        const lockedAcc = await queryRunner.manager.findOne(AccountEntity, {
          where: { id },
          lock: { mode: 'pessimistic_write' },
        });
        if (id === senderAccount.id) lockedSender = lockedAcc;
        if (id === recipientAccount.id) lockedRecipient = lockedAcc;
      }

      if (Number(lockedSender.balance) < Number(amount)) {
        const failedAudit = queryRunner.manager.create(AuditLogEntity, {
          user_id: userId,
          event_type: 'TRANSFER_FAILED',
          metadata: { recipient_account: recipientAccountNo, amount, reason: 'INSUFFICIENT_BALANCE' },
        });
        await queryRunner.manager.save(failedAudit);
        await queryRunner.commitTransaction();
        throw new BadRequestException('Insufficient balance');
      }

      lockedSender.balance = Number(lockedSender.balance) - Number(amount);
      lockedRecipient.balance = Number(lockedRecipient.balance) + Number(amount);

      await queryRunner.manager.save(lockedSender);
      await queryRunner.manager.save(lockedRecipient);

      const referenceId = `TRF-${Date.now()}-${Math.floor(1000 + Math.random() * 9000)}`;
      const journal = queryRunner.manager.create(JournalEntryEntity, {
        reference_id: referenceId,
        type: 'TRANSFER',
        description: note || `Transfer to ${recipientAccountNo}`,
        status: 'SUCCESS',
      });
      await queryRunner.manager.save(journal);

      const debitEntry = queryRunner.manager.create(LedgerEntryEntity, {
        journal_entry_id: journal.id,
        account_id: lockedSender.id,
        entry_type: 'DEBIT',
        amount,
        balance_after: lockedSender.balance,
      });

      const creditEntry = queryRunner.manager.create(LedgerEntryEntity, {
        journal_entry_id: journal.id,
        account_id: lockedRecipient.id,
        entry_type: 'CREDIT',
        amount,
        balance_after: lockedRecipient.balance,
      });

      await queryRunner.manager.save([debitEntry, creditEntry]);

      const auditLog = queryRunner.manager.create(AuditLogEntity, {
        user_id: userId,
        event_type: 'TRANSFER_SUCCESS',
        metadata: {
          reference_id: referenceId,
          recipient_account: recipientAccountNo,
          amount,
          sender_balance_after: lockedSender.balance,
        },
      });
      await queryRunner.manager.save(auditLog);

      await queryRunner.commitTransaction();

      // Dispatch Push Notifications to both Sender and Recipient
      this.dispatchPushNotification(
        userId,
        'Transfer Berhasil 💸',
        `Transfer sebesar Rp ${amount.toLocaleString('id-ID')} ke ${recipientAccountNo} telah berhasil.`,
        { reference_id: referenceId, amount, recipient: recipientAccountNo }
      );

      this.dispatchPushNotification(
        recipientAccount.user_id,
        'Transfer Masuk 📲',
        `Anda telah menerima dana sebesar Rp ${amount.toLocaleString('id-ID')} dari ${senderAccount.account_number}.`,
        { reference_id: referenceId, amount, sender: senderAccount.account_number }
      );

      return {
        status: 'SUCCESS',
        message: 'Transfer successful',
        reference_id: referenceId,
        amount,
        recipient: {
          account_number: recipientAccount.account_number,
          user_id: recipientAccount.user_id,
        },
        sender_balance_after: lockedSender.balance,
      };
    } catch (err) {
      await queryRunner.rollbackTransaction();
      throw err;
    } finally {
      await queryRunner.release();
    }
  }
}
