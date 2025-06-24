import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  ManyToOne,
  JoinColumn,
  CreateDateColumn,
} from 'typeorm';
import { Session } from './session.entity';
import { Device } from './device.entity';

@Entity('notifications')
export class Notification {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Column('uuid')
  sessionId: string;

  @ManyToOne(() => Session)
  @JoinColumn({ name: 'session_id' })
  session: Session;

  @Column()
  message: string;

  @Column({ type: 'varchar', length: 50 })
  eventType: string;

  @Column('uuid', { nullable: true })
  readByDeviceId: string | null;

  @ManyToOne(() => Device, { nullable: true })
  @JoinColumn({ name: 'read_by_device_id' })
  readByDevice: Device | null;

  @CreateDateColumn()
  createdAt: Date;

  @Column('uuid')
  targetDeviceId: string;

  @ManyToOne(() => Device)
  @JoinColumn({ name: 'target_device_id' })
  targetDevice: Device;
}
