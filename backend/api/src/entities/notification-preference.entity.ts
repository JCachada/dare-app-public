// ABOUTME: NotificationPreference entity for storing device-specific notification settings
// ABOUTME: Controls which event types trigger push notifications for each device
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  ManyToOne,
  JoinColumn,
} from 'typeorm';
import { ApiProperty } from '@nestjs/swagger';
import { Device } from './device.entity';

@Entity('notification_preferences')
export class NotificationPreference {
  @ApiProperty({
    description: 'Unique identifier for the notification preference',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Device this preference belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  deviceId: string;

  @ApiProperty({
    description: 'Device this preference belongs to',
    type: () => Device,
  })
  @ManyToOne(() => Device)
  @JoinColumn({ name: 'deviceId' })
  device: Device;

  @ApiProperty({
    description: 'Type of event this preference applies to',
    example: 'DARE_PROPOSED',
    maxLength: 50,
  })
  @Column({ type: 'varchar', length: 50 })
  eventType: string;

  @ApiProperty({
    description: 'Whether push notifications are enabled for this event type',
    example: true,
    default: true,
  })
  @Column({ type: 'boolean', default: true })
  pushEnabled: boolean;
}
