// ABOUTME: Prize entity representing rewards that can be redeemed with points
// ABOUTME: Manages prize availability and redemption lifecycle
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

export enum PrizeState {
  AVAILABLE = 'AVAILABLE',
  REDEEMED = 'REDEEMED',
  PROPOSED = 'PROPOSED',
  REJECTED = 'REJECTED',
}

@Entity('prizes')
export class Prize {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Column()
  sessionId: string;

  @Column()
  name: string;

  @Column('int')
  cost: number;

  @Column({
    type: 'enum',
    enum: PrizeState,
    default: PrizeState.PROPOSED,
  })
  state: PrizeState;

  @Column({ nullable: true })
  proposerDeviceId: string;

  @Column('text', { nullable: true })
  comments: string;

  @CreateDateColumn()
  createdAt: Date;

  @UpdateDateColumn()
  updatedAt: Date;

  @ManyToOne(() => Session, (session) => session.devices)
  @JoinColumn({ name: 'sessionId' })
  session: Session;
}
