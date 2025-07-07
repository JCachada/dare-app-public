// ABOUTME: Points entity tracking current point total per session
// ABOUTME: Used to maintain cumulative points earned by DOER through completed dares
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  CreateDateColumn,
  UpdateDateColumn,
  OneToOne,
  JoinColumn,
} from 'typeorm';
import { ApiProperty } from '@nestjs/swagger';
import { Session } from './session.entity';

@Entity('points')
export class Points {
  @ApiProperty({
    description: 'Unique identifier for the points record',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Session this points record belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column({ type: 'uuid', unique: true })
  sessionId: string;

  @ApiProperty({
    description: 'Current total points earned in this session',
    example: 250,
    minimum: 0,
    default: 0,
  })
  @Column({ type: 'int', default: 0 })
  currentTotal: number;

  @ApiProperty({
    description: 'Timestamp when the points record was created',
    example: '2023-12-25T10:30:00Z',
  })
  @CreateDateColumn()
  createdAt: Date;

  @ApiProperty({
    description: 'Timestamp when the points record was last updated',
    example: '2023-12-25T11:45:00Z',
  })
  @UpdateDateColumn()
  updatedAt: Date;

  @ApiProperty({
    description: 'Session this points record belongs to',
    type: () => Session,
  })
  @OneToOne(() => Session, { onDelete: 'CASCADE' })
  @JoinColumn({ name: 'sessionId' })
  session: Session;
}
