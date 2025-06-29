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
import { Session } from './session.entity';

export enum DeviceRole {
  DARER = 'DARER',
  DOER = 'DOER',
}

@Entity('devices')
export class Device {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Column('uuid')
  sessionId: string;

  @Column({
    type: 'enum',
    enum: DeviceRole,
  })
  role: DeviceRole;

  @Column()
  friendlyName: string;

  @UpdateDateColumn()
  lastSeenAt: Date;

  @ManyToOne(() => Session, (session) => session.devices)
  @JoinColumn({ name: 'sessionId' })
  session: Session;
}
