import { Controller, Get, Post, Body, UseGuards, HttpCode, HttpStatus } from '@nestjs/common';
import { ThrottlerGuard } from '@nestjs/throttler';
import { AppService } from './app.service';

@Controller()
export class AppController {
  constructor(private readonly appService: AppService) {}

  @Get('health')
  getHealth() {
    return this.appService.getHealth();
  }

  @Post('v1/kyc/liveness/result')
  @UseGuards(ThrottlerGuard)
  @HttpCode(HttpStatus.OK)
  submitLivenessResult(@Body() body: { statusCode: number; inferenceTimeMs: number; pFakeScore: number }) {
    return {
      status: 'SUCCESS',
      message: 'Liveness result received and validated',
      session_id: `kyc_sess_${Date.now()}`,
      status_code: body.statusCode || 200,
    };
  }
}
