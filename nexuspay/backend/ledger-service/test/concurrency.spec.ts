import { Test, TestingModule } from '@nestjs/testing';
import { BadRequestException, NotFoundException, UnauthorizedException } from '@nestjs/common';
import { LedgerService, hashPin } from '../src/ledger.service';
import { DataSource } from 'typeorm';

describe('LedgerService Concurrency & Security Tests', () => {
  let ledgerService: LedgerService;
  let mockAccounts: Map<string, any>;
  let mockJournals: any[];
  let mockLedgers: any[];
  let mockAudits: any[];

  beforeEach(async () => {
    mockAccounts = new Map();
    mockJournals = [];
    mockLedgers = [];
    mockAudits = [];

    let dbLock: Promise<void> = Promise.resolve();

    const mockQueryRunner = {
      connect: jest.fn(),
      startTransaction: jest.fn(async () => {
        let releaseLock: () => void;
        const currentLock = dbLock;
        dbLock = new Promise<void>((resolve) => {
          releaseLock = resolve;
        });
        await currentLock;
        (mockQueryRunner as any)._releaseLock = releaseLock!;
      }),
      commitTransaction: jest.fn(async () => {
        if ((mockQueryRunner as any)._releaseLock) {
          (mockQueryRunner as any)._releaseLock();
        }
      }),
      rollbackTransaction: jest.fn(async () => {
        if ((mockQueryRunner as any)._releaseLock) {
          (mockQueryRunner as any)._releaseLock();
        }
      }),
      release: jest.fn(),
      manager: {
        findOne: jest.fn(async (entity, opts) => {
          let found: any = null;
          if (opts?.where?.account_number) {
            for (const acc of mockAccounts.values()) {
              if (acc.account_number === opts.where.account_number) found = acc;
            }
          } else if (opts?.where?.id) {
            found = mockAccounts.get(opts.where.id) || null;
          } else if (opts?.where?.user_id) {
            for (const acc of mockAccounts.values()) {
              if (acc.user_id === opts.where.user_id) found = acc;
            }
          }
          return found ? { ...found } : null;
        }),
        find: jest.fn(async () => Array.from(mockAccounts.values())),
        create: jest.fn((entity, data) => ({ ...data, id: data.id || `uuid_${Math.random()}` })),
        save: jest.fn(async (data) => {
          if (Array.isArray(data)) {
            data.forEach((item) => {
              if (item.account_number) mockAccounts.set(item.id, { ...item });
            });
            return data;
          }
          if (data.account_number) mockAccounts.set(data.id, { ...data });
          if (data.reference_id && data.type) mockJournals.push(data);
          if (data.entry_type) mockLedgers.push(data);
          if (data.event_type) mockAudits.push(data);
          return data;
        }),
      },
    };

    const mockDataSource = {
      manager: mockQueryRunner.manager,
      createQueryRunner: jest.fn(() => mockQueryRunner),
    };

    const module: TestingModule = await Test.createTestingModule({
      providers: [
        LedgerService,
        { provide: DataSource, useValue: mockDataSource },
      ],
    }).compile();

    ledgerService = module.get<LedgerService>(LedgerService);
  });

  it('should compute PIN hash correctly with SHA-256', () => {
    const pin = '123456';
    const hashed = hashPin(pin);
    expect(hashed).toBeDefined();
    expect(hashed).toHaveLength(64);
    expect(hashPin('123456')).toEqual(hashed);
    expect(hashPin('654321')).not.toEqual(hashed);
  });

  it('should initialize account with initial seeded balance', async () => {
    const acc = await ledgerService.getOrCreateUserAccount('usr_test_1');
    expect(acc.user_id).toBe('usr_test_1');
    expect(acc.account_number).toContain('880');
    expect(acc.balance).toBe(2750000.0);
  });

  it('should execute double-entry webhook topup successfully', async () => {
    const userAcc = await ledgerService.getOrCreateUserAccount('usr_topup_1');
    const refId = `VA-TOPUP-${Date.now()}`;

    const res = await ledgerService.handleTopUpWebhook(refId, userAcc.account_number, 250000.0, 'PAID');
    expect(res.status).toBe('SUCCESS');
    expect(res.amount).toBe(250000.0);

    const updatedAcc = await ledgerService.getOrCreateUserAccount('usr_topup_1');
    expect(updatedAcc.balance).toBe(3000000.0);
    expect(mockJournals.some((j) => j.type === 'TOPUP')).toBe(true);
    expect(mockAudits.some((a) => a.event_type === 'TOPUP_WEBHOOK')).toBe(true);
  });

  it('should prevent race condition overdraft during concurrent transfers', async () => {
    const senderAcc = await ledgerService.getOrCreateUserAccount('usr_sender_conc');
    const recipientAcc = await ledgerService.getOrCreateUserAccount('usr_recipient_conc');

    // Initial sender balance: 2,750,000. Fire 2 concurrent transfers of 1,500,000 each (total 3,000,000 > 2,750,000).
    const [t1, t2] = await Promise.allSettled([
      ledgerService.transfer('usr_sender_conc', recipientAcc.account_number, 1500000, '123456', 'Trf 1'),
      ledgerService.transfer('usr_sender_conc', recipientAcc.account_number, 1500000, '123456', 'Trf 2'),
    ]);

    const fulfilled = [t1, t2].filter((r) => r.status === 'fulfilled');
    const rejected = [t1, t2].filter((r) => r.status === 'rejected');

    expect(fulfilled.length).toBe(1);
    expect(rejected.length).toBe(1);

    const err = (rejected[0] as PromiseRejectedResult).reason;
    expect(err).toBeInstanceOf(BadRequestException);
    expect(err.message).toContain('Insufficient balance');

    // Final balance consistency check (2,750,000 - 1,500,000 = 1,250,000)
    const finalSender = await ledgerService.getOrCreateUserAccount('usr_sender_conc');
    expect(finalSender.balance).toBe(1250000.0);
  });

  it('should reject transfer when PIN is invalid', async () => {
    const recipientAcc = await ledgerService.getOrCreateUserAccount('usr_recipient_pin');
    await expect(
      ledgerService.transfer('usr_test_1', recipientAcc.account_number, 50000, '999999')
    ).rejects.toThrow(UnauthorizedException);
  });

  it('should throw NotFoundException when recipient account does not exist', async () => {
    await expect(
      ledgerService.transfer('usr_test_1', '999999999999', 50000, '123456')
    ).rejects.toThrow(NotFoundException);
  });
});
