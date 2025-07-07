// ABOUTME: AuditLog entity for tracking all state mutations across the application
// ABOUTME: Provides comprehensive audit trail for debugging and analytics
import {
  Entity,
  PrimaryGeneratedColumn,
  Column,
  CreateDateColumn,
} from 'typeorm';
import { ApiProperty } from '@nestjs/swagger';

export enum AuditAction {
  CREATE = 'CREATE',
  UPDATE = 'UPDATE',
  DELETE = 'DELETE',
  AWARD_POINTS = 'AWARD_POINTS',
  STATE_CHANGE = 'STATE_CHANGE',
}

@Entity('audit_log')
export class AuditLog {
  @ApiProperty({
    description: 'Unique identifier for the audit log entry',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @ApiProperty({
    description: 'Session this audit log entry belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @Column({ type: 'uuid' })
  sessionId: string;

  @ApiProperty({
    description: 'Device that performed this action',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
    required: false,
  })
  @Column({ type: 'uuid', nullable: true })
  deviceId?: string;

  @ApiProperty({
    description: 'Type of entity that was modified',
    example: 'Dare',
    maxLength: 50,
  })
  @Column({ type: 'varchar', length: 50 })
  entityType: string;

  @ApiProperty({
    description: 'ID of the entity that was modified',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
    required: false,
  })
  @Column({ type: 'uuid', nullable: true })
  entityId?: string;

  @ApiProperty({
    description: 'Action that was performed',
    enum: AuditAction,
    example: AuditAction.UPDATE,
    enumName: 'AuditAction',
  })
  @Column({ type: 'enum', enum: AuditAction })
  action: AuditAction;

  @ApiProperty({
    description: 'Values before the change',
    example: { state: 'PROPOSED', points: 50 },
    required: false,
  })
  @Column({ type: 'jsonb', nullable: true })
  oldValues?: Record<string, any>;

  @ApiProperty({
    description: 'Values after the change',
    example: { state: 'ACTIVE', points: 100 },
    required: false,
  })
  @Column({ type: 'jsonb', nullable: true })
  newValues?: Record<string, any>;

  @ApiProperty({
    description: 'Human-readable description of the change',
    example: 'Dare state changed from PROPOSED to ACTIVE',
    required: false,
  })
  @Column({ type: 'text', nullable: true })
  description?: string;

  @ApiProperty({
    description: 'User agent string from the request',
    example: 'Mozilla/5.0 (iPhone; CPU iPhone OS 14_0 like Mac OS X)',
    maxLength: 255,
    required: false,
  })
  @Column({ type: 'varchar', length: 255, nullable: true })
  userAgent?: string;

  @ApiProperty({
    description: 'IP address from the request',
    example: '192.168.1.100',
    required: false,
  })
  @Column({ type: 'inet', nullable: true })
  ipAddress?: string;

  @ApiProperty({
    description: 'Timestamp when the audit log entry was created',
    example: '2023-12-25T10:30:00Z',
  })
  @CreateDateColumn()
  createdAt: Date;
}
