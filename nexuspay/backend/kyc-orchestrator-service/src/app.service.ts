import { Injectable } from '@nestjs/common';

@Injectable()
export class AppService {
  getHealth() {
    return {
      status: 'ok',
      service: 'kyc-orchestrator-service',
      timestamp: new Date().toISOString(),
    };
  }
}
