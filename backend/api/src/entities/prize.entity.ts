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
import { ApiProperty } from '@nestjs/swagger';
import { Session } from './session.entity';

export enum PrizeState {
  AVAILABLE = 'AVAILABLE',
  REDEEMED = 'REDEEMED',
  PROPOSED = 'PROPOSED',
  REJECTED = 'REJECTED',
}

@Entity('prizes')
export class Prize {
  @ApiProperty({
    description: 'Unique identifier for the prize',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Session this prize belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  sessionId: string;

  @ApiProperty({
    description: 'Name of the prize',
    example: 'Extra 30 minutes of screen time',
    maxLength: 255,
  })
  @Column()
  name: string;

  @ApiProperty({
    description: 'Detailed description of the prize',
    example: 'Enjoy an extra 30 minutes of screen time on your favorite device',
  })
  @Column('text')
  description: string;

  @ApiProperty({
    description: 'Points cost to redeem this prize',
    example: 100,
    minimum: 1,
  })
  @Column('int')
  cost: number;

  @ApiProperty({
    description: 'Current state of the prize',
    enum: PrizeState,
    example: PrizeState.AVAILABLE,
    enumName: 'PrizeState',
  })
  @Column({
    type: 'enum',
    enum: PrizeState,
    default: PrizeState.PROPOSED,
  })
  state: PrizeState;

  @ApiProperty({
    description: 'Device ID of the device that proposed this prize',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
    required: false,
  })
  @Column('uuid', { nullable: true })
  proposerDeviceId: string;

  @ApiProperty({
    description: 'Device ID of the device that redeemed this prize',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
    required: false,
  })
  @Column('uuid', { nullable: true })
  awardedToDeviceId: string;

  @ApiProperty({
    description: 'Additional comments or notes about the prize',
    example: 'Valid for weekends only',
    required: false,
  })
  @Column('text', { nullable: true })
  comments: string;

  @ApiProperty({
    description: 'Timestamp when the prize was created',
    example: '2023-12-25T10:30:00Z',
  })
  @CreateDateColumn()
  createdAt: Date;

  @ApiProperty({
    description: 'Timestamp when the prize was last updated',
    example: '2023-12-25T11:45:00Z',
  })
  @UpdateDateColumn()
  updatedAt: Date;

  @ManyToOne(() => Session)
  @JoinColumn({ name: 'sessionId' })
  session: Session;
}
