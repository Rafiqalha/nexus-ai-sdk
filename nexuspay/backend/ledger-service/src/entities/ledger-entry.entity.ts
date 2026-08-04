import { Entity, PrimaryGeneratedColumn, Column, CreateDateColumn, Index } from 'typeorm';

@Entity('ledger_entries')
export class LedgerEntryEntity {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Index()
  @Column({ type: 'uuid' })
  journal_entry_id: string;

  @Index()
  @Column({ type: 'uuid' })
  account_id: string;

  @Column({ type: 'varchar', length: 10 })
  entry_type: string; // 'DEBIT' | 'CREDIT'

  @Column({ type: 'numeric', precision: 15, scale: 2, transformer: { to: (val: number) => val, from: (val: string) => parseFloat(val) } })
  amount: number;

  @Column({ type: 'numeric', precision: 15, scale: 2, transformer: { to: (val: number) => val, from: (val: string) => parseFloat(val) } })
  balance_after: number;

  @CreateDateColumn()
  created_at: Date;
}
