// ABOUTME: Decorator for automatic audit logging of controller method calls
// ABOUTME: Captures method parameters and results for comprehensive audit trail
import { SetMetadata } from '@nestjs/common';

export const AUDIT_LOG_KEY = 'audit_log';

export interface AuditLogOptions {
  entityType: string;
  action?: string;
  description?: string;
}

export const AuditLog = (options: AuditLogOptions) =>
  SetMetadata(AUDIT_LOG_KEY, options);
