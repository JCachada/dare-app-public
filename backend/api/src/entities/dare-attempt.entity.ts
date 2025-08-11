// ABOUTME: DareAttempt entity representing individual completion attempts for repeatable dares
// ABOUTME: Tracks attempt lifecycle from submission to darer approval/rejection
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  ManyToOne,
  JoinColumn,
  CreateDateColumn,
  UpdateDateColumn,
} from 'typeorm';
import { ApiProperty } from '@nestjs/swagger';
import { Dare } from './dare.entity';
import { Session } from './session.entity';

export enum DareAttemptState {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
}

@Entity('dare_attempts')
export class DareAttempt {
  @ApiProperty({
    description: 'Unique identifier for the dare attempt',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Dare this attempt belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  dareId: string;

  @ApiProperty({
    description: 'Session this attempt belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  sessionId: string;

  @ApiProperty({
    description: 'Device ID of the device that submitted this attempt',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  deviceId: string;

  @ApiProperty({
    description: 'Current state of the dare attempt',
    enum: DareAttemptState,
    example: DareAttemptState.PENDING,
    enumName: 'DareAttemptState',
  })
  @Column({
    type: 'enum',
    enum: DareAttemptState,
    default: DareAttemptState.PENDING,
  })
  state: DareAttemptState;

  @ApiProperty({
    description: 'Notes provided by the dare doer when submitting the attempt',
    example: 'I completed all 10 push-ups with proper form',
    required: false,
  })
  @Column('text', { nullable: true })
  submissionNotes: string | null;

  @ApiProperty({
    description: 'Review notes provided by the darer when approving/rejecting',
    example: 'Great job! Form looked perfect.',
    required: false,
  })
  @Column('text', { nullable: true })
  reviewNotes: string | null;

  @ApiProperty({
    description: 'Timestamp when the attempt was created',
    example: '2023-12-25T10:30:00Z',
  })
  @CreateDateColumn()
  createdAt: Date;

  @ApiProperty({
    description: 'Timestamp when the attempt was last updated',
    example: '2023-12-25T11:45:00Z',
  })
  @UpdateDateColumn()
  updatedAt: Date;

  @ManyToOne(() => Dare, (dare) => dare.attempts)
  @JoinColumn({ name: 'dareId' })
  dare: Dare;

  @ManyToOne(() => Session)
  @JoinColumn({ name: 'sessionId' })
  session: Session;
}
