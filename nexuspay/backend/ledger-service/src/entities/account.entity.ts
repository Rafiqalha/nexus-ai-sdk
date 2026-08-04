import { Entity, PrimaryGeneratedColumn, Column, CreateDateColumn, UpdateDateColumn, Index } from 'typeorm';

@Entity('accounts')
export class AccountEntity {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Index()
  @Column({ type: 'varchar', length: 100 })
  user_id: string;

  @Index({ unique: true })
  @Column({ type: 'varchar', length: 30 })
  account_number: string;

  @Column({ type: 'varchar', length: 30, default: 'USER' })
  account_type: string; // 'USER' | 'SYSTEM_VA_CLEARING'

  @Column({ type: 'numeric', precision: 15, scale: 2, default: 0, transformer: { to: (val: number) => val, from: (val: string) => parseFloat(val) } })
  balance: number;

  @Column({ type: 'varchar', length: 10, default: 'IDR' })
  currency: string;

  @Column({ type: 'varchar', length: 20, default: 'ACTIVE' })
  status: string;

  @CreateDateColumn()
  created_at: Date;

  @UpdateDateColumn()
  updated_at: Date;
}
