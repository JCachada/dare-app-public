// ABOUTME: Notification entity for storing system notifications
// ABOUTME: Links notifications to sessions and devices for targeted messaging
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  ManyToOne,
  JoinColumn,
  CreateDateColumn,
} from 'typeorm';
import { ApiProperty } from '@nestjs/swagger';
import { Session } from './session.entity';
import { Device } from './device.entity';

@Entity('notifications')
export class Notification {
  @ApiProperty({
    description: 'Unique identifier for the notification',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Session this notification belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  sessionId: string;

  @ApiProperty({
    description: 'Session this notification belongs to',
    type: () => Session,
  })
  @ManyToOne(() => Session)
  @JoinColumn({ name: 'sessionId' })
  session: Session;

  @ApiProperty({
    description: 'Notification message content',
    example: 'A new dare has been proposed: Do 10 push-ups',
    maxLength: 500,
  })
  @Column()
  message: string;

  @ApiProperty({
    description: 'Type of event that triggered this notification',
    example: 'DARE_PROPOSED',
    maxLength: 50,
  })
  @Column({ type: 'varchar', length: 50 })
  eventType: string;

  @ApiProperty({
    description: 'Device ID that marked this notification as read',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
    required: false,
  })
  @Column('uuid', { nullable: true })
  readByDeviceId: string | null;

  @ApiProperty({
    description: 'Device that marked this notification as read',
    type: () => Device,
    required: false,
  })
  @ManyToOne(() => Device, { nullable: true })
  @JoinColumn({ name: 'readByDeviceId' })
  readByDevice: Device | null;

  @ApiProperty({
    description: 'Timestamp when the notification was created',
    example: '2023-12-25T10:30:00Z',
  })
  @CreateDateColumn()
  createdAt: Date;

  @ApiProperty({
    description: 'Device ID this notification is targeted to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  targetDeviceId: string;

  @ApiProperty({
    description: 'Device this notification is targeted to',
    type: () => Device,
  })
  @ManyToOne(() => Device)
  @JoinColumn({ name: 'targetDeviceId' })
  targetDevice: Device;
}
