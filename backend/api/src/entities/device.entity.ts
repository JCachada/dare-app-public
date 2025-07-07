// ABOUTME: Device entity representing connected devices in a session
// ABOUTME: Tracks role (DARER/DOER), friendly name and last activity
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  ManyToOne,
  JoinColumn,
  UpdateDateColumn,
} from 'typeorm';
import { ApiProperty } from '@nestjs/swagger';
import { Session } from './session.entity';

export enum DeviceRole {
  DARER = 'DARER',
  DOER = 'DOER',
}

@Entity('devices')
export class Device {
  @ApiProperty({
    description: 'Unique identifier for the device',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Session this device is connected to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column('uuid')
  sessionId: string;

  @ApiProperty({
    description: 'Role of the device in the session',
    enum: DeviceRole,
    example: DeviceRole.DOER,
    enumName: 'DeviceRole',
  })
  @Column({
    type: 'enum',
    enum: DeviceRole,
  })
  role: DeviceRole;

  @ApiProperty({
    description: 'Human-readable name for the device',
    example: 'Johns iPhone',
    maxLength: 255,
  })
  @Column()
  friendlyName: string;

  @ApiProperty({
    description: 'Timestamp when the device was last seen active',
    example: '2023-12-25T11:45:00Z',
  })
  @UpdateDateColumn()
  lastSeenAt: Date;

  @ManyToOne(() => Session, (session) => session.devices)
  @JoinColumn({ name: 'sessionId' })
  session: Session;
}
