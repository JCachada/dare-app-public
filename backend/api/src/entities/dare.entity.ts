// ABOUTME: Dare entity representing dare challenges in the system
// ABOUTME: Tracks dare lifecycle from proposal to completion with state management
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  ManyToOne,
  JoinColumn,
  CreateDateColumn,
  UpdateDateColumn,
} from 'typeorm';
import { Session } from './session.entity';

export enum DareState {
  PROPOSED = 'PROPOSED',
  ACTIVE = 'ACTIVE',
  COMPLETED = 'COMPLETED',
  REJECTED = 'REJECTED',
}

@Entity('dares')
export class Dare {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Column()
  sessionId: string;

  @Column()
  title: string;

  @Column('text')
  conditions: string;

  @Column('int')
  points: number;

  @Column({
    type: 'enum',
    enum: DareState,
    default: DareState.PROPOSED,
  })
  state: DareState;

  @Column({ nullable: true })
  proposerDeviceId: string;

  @Column('text', { nullable: true })
  comments: string;

  @Column({ type: 'boolean', default: false })
  pointsAwarded: boolean;

  @CreateDateColumn()
  createdAt: Date;

  @UpdateDateColumn()
  updatedAt: Date;

  @ManyToOne(() => Session, (session) => session.devices)
  @JoinColumn({ name: 'sessionId' })
  session: Session;
}
