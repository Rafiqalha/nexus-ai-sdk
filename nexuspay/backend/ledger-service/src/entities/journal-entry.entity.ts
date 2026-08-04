import { Entity, PrimaryGeneratedColumn, Column, CreateDateColumn, Index } from 'typeorm';

@Entity('journal_entries')
export class JournalEntryEntity {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Index({ unique: true })
  @Column({ type: 'varchar', length: 100 })
  reference_id: string;

  @Column({ type: 'varchar', length: 30 })
  type: string; // 'TOPUP' | 'TRANSFER'

  @Column({ type: 'varchar', length: 255, nullable: true })
  description: string;

  @Column({ type: 'varchar', length: 20, default: 'SUCCESS' })
  status: string;

  @CreateDateColumn()
  created_at: Date;
}
