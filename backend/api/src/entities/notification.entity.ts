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
  @JoinColumn({ name: 'sessionId' })
  session: Session;

  @Column()
  message: string;

  @Column({ type: 'varchar', length: 50 })
  eventType: string;

  @Column('uuid', { nullable: true })
  readByDeviceId: string | null;

  @ManyToOne(() => Device, { nullable: true })
  @JoinColumn({ name: 'readByDeviceId' })
  readByDevice: Device | null;

  @CreateDateColumn()
  createdAt: Date;

  @Column('uuid')
  targetDeviceId: string;

  @ManyToOne(() => Device)
  @JoinColumn({ name: 'targetDeviceId' })
  targetDevice: Device;
}
