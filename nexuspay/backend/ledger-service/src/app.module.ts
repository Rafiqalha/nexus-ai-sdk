import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { JwtModule } from '@nestjs/jwt';
import { AppController } from './app.controller';
import { AppService } from './app.service';
import { LedgerController } from './ledger.controller';
import { LedgerService } from './ledger.service';
import { JwtAuthGuard } from './jwt.guard';
import { UserEntity } from './entities/user.entity';
import { AccountEntity } from './entities/account.entity';
import { JournalEntryEntity } from './entities/journal-entry.entity';
import { LedgerEntryEntity } from './entities/ledger-entry.entity';
import { AuditLogEntity } from './entities/audit-log.entity';

@Module({
  imports: [
    JwtModule.register({
      secret: process.env.JWT_SECRET || 'nexuspay_secret',
      signOptions: { expiresIn: '1d' },
    }),
    TypeOrmModule.forRoot({
      type: 'postgres',
      host: process.env.POSTGRES_HOST || 'localhost',
      port: 5432,
      username: process.env.POSTGRES_USER || 'nexus',
      password: process.env.POSTGRES_PASSWORD || 'nexuspassword',
      database: process.env.POSTGRES_DB || 'nexuspay',
      entities: [UserEntity, AccountEntity, JournalEntryEntity, LedgerEntryEntity, AuditLogEntity],
      synchronize: true,
    }),
    TypeOrmModule.forFeature([UserEntity, AccountEntity, JournalEntryEntity, LedgerEntryEntity, AuditLogEntity]),
  ],
  controllers: [AppController, LedgerController],
  providers: [AppService, LedgerService, JwtAuthGuard],
})
export class AppModule {}
