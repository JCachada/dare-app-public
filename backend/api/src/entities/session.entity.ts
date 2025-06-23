// ABOUTME: Session entity for managing dare game sessions
// ABOUTME: Contains session metadata and friendly names for participants
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  CreateDateColumn,
  OneToMany,
} from 'typeorm';
import { Device } from './device.entity';

@Entity('sessions')
export class Session {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @CreateDateColumn()
  createdAt: Date;

  @Column({ nullable: true })
  darerFriendlyName: string;

  @Column({ nullable: true })
  dareDoerFriendlyName: string;

  @Column()
  createdByDeviceId: string;

  @OneToMany(() => Device, (device) => device.session)
  devices: Device[];
}
