import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication, BadRequestException, UnauthorizedException } from '@nestjs/common';
import { AppModule } from '../src/app.module';
import { LedgerService, hashPin } from '../src/ledger.service';

describe('LedgerService Concurrency & Security Tests (E2E / Integration)', () => {
  let app: INestApplication;
  let ledgerService: LedgerService;

  beforeAll(async () => {
    const moduleFixture: TestingModule = await Test.createTestingModule({
      imports: [AppModule],
    }).compile();

    app = moduleFixture.createNestApplication();
    await app.init();

    ledgerService = app.get<LedgerService>(LedgerService);
  });

  afterAll(async () => {
    if (app) {
      await app.close();
    }
  });

  it('should initialize user accounts cleanly', async () => {
    const userA = await ledgerService.getAccountMe('usr_test_user_a');
    const userB = await ledgerService.getAccountMe('usr_test_user_b');

    expect(userA.status).toBe('SUCCESS');
    expect(userB.status).toBe('SUCCESS');
    expect(userA.account.account_number).toBeDefined();
    expect(userB.account.account_number).toBeDefined();
  });

  it('should execute concurrent transfers without negative balance or inconsistency', async () => {
    const userAId = `concurrency_sender_${Date.now()}`;
    const userBId = `concurrency_recipient_${Date.now()}`;

    // Ensure sender and recipient accounts exist
    const senderAccountInfo = await ledgerService.getAccountMe(userAId);
    const recipientAccountInfo = await ledgerService.getAccountMe(userBId);

    const recipientAccNo = recipientAccountInfo.account.account_number;

    // Sender initial balance is Rp 1,000,000. Let's do 2 concurrent transfers of Rp 600,000 each.
    // Total requested: 1,200,000 > 1,000,000.
    // Result MUST be: 1 transfer succeeds, 1 transfer fails with Insufficient balance.
    // Final balance MUST be 400,000 (never negative!).

    const transferAmount = 600000;
    const pin = '123456';

    const [result1, result2] = await Promise.allSettled([
      ledgerService.transfer(userAId, recipientAccNo, transferAmount, pin, 'Concurrent Transfer 1'),
      ledgerService.transfer(userAId, recipientAccNo, transferAmount, pin, 'Concurrent Transfer 2'),
    ]);

    const fulfilledCount = [result1, result2].filter((r) => r.status === 'fulfilled').length;
    const rejectedCount = [result1, result2].filter((r) => r.status === 'rejected').length;

    expect(fulfilledCount).toBe(1);
    expect(rejectedCount).toBe(1);

    // Verify rejection reason
    const rejectedResult = [result1, result2].find((r) => r.status === 'rejected') as PromiseRejectedResult;
    expect(rejectedResult.reason).toBeInstanceOf(BadRequestException);
    expect(rejectedResult.reason.message).toContain('Insufficient balance');

    // Verify final balance consistency
    const finalSenderAccount = await ledgerService.getAccountMe(userAId);
    expect(Number(finalSenderAccount.account.balance)).toBe(400000);

    const finalRecipientAccount = await ledgerService.getAccountMe(userBId);
    expect(Number(finalRecipientAccount.account.balance)).toBe(1600000); // 1,000,000 + 600,000
  });

  it('should reject transfer with invalid PIN', async () => {
    const userAId = `pin_test_sender_${Date.now()}`;
    const userBId = `pin_test_recipient_${Date.now()}`;

    const recipientAccountInfo = await ledgerService.getAccountMe(userBId);
    const recipientAccNo = recipientAccountInfo.account.account_number;

    await expect(
      ledgerService.transfer(userAId, recipientAccNo, 50000, '000000', 'Wrong PIN Transfer')
    ).rejects.toThrow(UnauthorizedException);
  });
});
