// ABOUTME: Session entity for managing dare game sessions
// ABOUTME: Contains session metadata and friendly names for participants
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  CreateDateColumn,
  OneToMany,
} from 'typeorm';
import { ApiProperty } from '@nestjs/swagger';
import { Device } from './device.entity';

@Entity('sessions')
export class Session {
  @ApiProperty({
    description: 'Unique identifier for the session',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Timestamp when the session was created',
    example: '2023-12-25T10:30:00Z',
  })
  @CreateDateColumn()
  createdAt: Date;

  @ApiProperty({
    description: 'Friendly name for the DARER participant',
    example: 'Mom',
    required: false,
    maxLength: 255,
  })
  @Column({ nullable: true })
  darerFriendlyName: string;

  @ApiProperty({
    description: 'Friendly name for the DOER participant',
    example: 'John',
    required: false,
    maxLength: 255,
  })
  @Column({ nullable: true })
  dareDoerFriendlyName: string;

  @ApiProperty({
    description: 'Device ID that created this session',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column()
  createdByDeviceId: string;

  @ApiProperty({
    description: 'Devices connected to this session',
    type: () => [Device],
  })
  @OneToMany(() => Device, (device) => device.session)
  devices: Device[];
}
