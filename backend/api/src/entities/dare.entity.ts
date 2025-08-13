// ABOUTME: Dare entity representing dare challenges in the system
// ABOUTME: Tracks dare lifecycle from proposal to completion with state management
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  ManyToOne,
  JoinColumn,
  OneToMany,
  CreateDateColumn,
  UpdateDateColumn,
} from 'typeorm';
import { ApiProperty } from '@nestjs/swagger';
import { Session } from './session.entity';
import { DareAttempt } from './dare-attempt.entity';

export enum DareState {
  PROPOSED = 'PROPOSED',
  ACTIVE = 'ACTIVE',
  IN_REVIEW = 'IN_REVIEW',
  COMPLETED = 'COMPLETED',
  REJECTED = 'REJECTED',
}

@Entity('dares')
export class Dare {
  @ApiProperty({
    description: 'Unique identifier for the dare',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Session this dare belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  sessionId: string;

  @ApiProperty({
    description: 'Title of the dare',
    example: 'Do 10 push-ups',
    maxLength: 255,
  })
  @Column()
  title: string;

  @ApiProperty({
    description: 'Detailed conditions that must be met to complete the dare',
    example: 'Perform 10 consecutive push-ups with proper form',
  })
  @Column('text')
  conditions: string;

  @ApiProperty({
    description: 'Points awarded for completing this dare',
    example: 50,
    minimum: 1,
  })
  @Column('int')
  points: number;

  @ApiProperty({
    description: 'Current state of the dare',
    enum: DareState,
    example: DareState.PROPOSED,
    enumName: 'DareState',
  })
  @Column({
    type: 'enum',
    enum: DareState,
    default: DareState.PROPOSED,
  })
  state: DareState;

  @ApiProperty({
    description: 'Device ID of the device that proposed this dare',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
    required: false,
  })
  @Column('uuid', { nullable: true })
  proposerDeviceId: string;

  @ApiProperty({
    description: 'Additional comments or notes about the dare',
    example: 'Make sure to maintain proper form throughout',
    required: false,
  })
  @Column('text', { nullable: true })
  comments: string;

  @ApiProperty({
    description: 'Whether points have been awarded for this dare',
    example: false,
    default: false,
  })
  @Column({ type: 'boolean', default: false })
  pointsAwarded: boolean;

  @ApiProperty({
    description: 'Whether this dare can be completed multiple times',
    example: false,
    default: false,
  })
  @Column({ type: 'boolean', default: false })
  isRepeatable: boolean;

  @ApiProperty({
    description: 'Timestamp when the dare was created',
    example: '2023-12-25T10:30:00Z',
  })
  @CreateDateColumn()
  createdAt: Date;

  @ApiProperty({
    description: 'Timestamp when the dare was last updated',
    example: '2023-12-25T11:45:00Z',
  })
  @UpdateDateColumn()
  updatedAt: Date;

  @ManyToOne(() => Session)
  @JoinColumn({ name: 'sessionId' })
  session: Session;

  @OneToMany(() => DareAttempt, (attempt) => attempt.dare)
  attempts: DareAttempt[];
}
