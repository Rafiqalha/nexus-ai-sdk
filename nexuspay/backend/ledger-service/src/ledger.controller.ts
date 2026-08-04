import { Controller, Get, Post, Body, Query, UseGuards, Req, HttpCode, HttpStatus } from '@nestjs/common';
import { LedgerService } from './ledger.service';
import { JwtAuthGuard } from './jwt.guard';

@Controller('v1')
export class LedgerController {
  constructor(private readonly ledgerService: LedgerService) {}

  @Get('accounts/me')
  @UseGuards(JwtAuthGuard)
  async getAccountMe(@Req() req: any) {
    const userId = req.user.sub;
    return this.ledgerService.getAccountMe(userId);
  }

  @Get('transactions')
  @UseGuards(JwtAuthGuard)
  async getTransactions(
    @Req() req: any,
    @Query('type') type?: string,
    @Query('status') status?: string,
    @Query('startDate') startDate?: string,
    @Query('endDate') endDate?: string,
    @Query('limit') limit?: string,
    @Query('offset') offset?: string
  ) {
    const userId = req.user.sub;
    const limitNum = limit ? parseInt(limit, 10) : 50;
    const offsetNum = offset ? parseInt(offset, 10) : 0;
    return this.ledgerService.getTransactions(userId, type, status, startDate, endDate, limitNum, offsetNum);
  }

  @Post('topup/virtual-account')
  @UseGuards(JwtAuthGuard)
  async requestTopUp(@Req() req: any, @Body() body: { amount: number; bank_code?: string }) {
    const userId = req.user.sub;
    return this.ledgerService.requestTopUpVirtualAccount(userId, body.amount, body.bank_code);
  }

  @Post('topup/webhook')
  @HttpCode(HttpStatus.OK)
  async handleTopUpWebhook(
    @Body() body: { reference_id: string; account_number: string; amount: number; status?: string }
  ) {
    return this.ledgerService.handleTopUpWebhook(
      body.reference_id,
      body.account_number,
      body.amount,
      body.status || 'PAID'
    );
  }

  @Post('transfer')
  @UseGuards(JwtAuthGuard)
  async transfer(
    @Req() req: any,
    @Body() body: { recipient_account_number: string; amount: number; pin: string; note?: string }
  ) {
    const userId = req.user.sub;
    return this.ledgerService.transfer(
      userId,
      body.recipient_account_number,
      body.amount,
      body.pin,
      body.note
    );
  }
}
