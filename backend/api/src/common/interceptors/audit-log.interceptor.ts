// ABOUTME: Interceptor that automatically logs method calls marked with @AuditLog decorator
// ABOUTME: Creates audit log entries for all state-changing operations
import {
  Injectable,
  NestInterceptor,
  ExecutionContext,
  CallHandler,
} from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { AuditLog, AuditAction } from '../../entities/audit-log.entity';
import {
  AUDIT_LOG_KEY,
  AuditLogOptions,
} from '../decorators/audit-log.decorator';

@Injectable()
export class AuditLogInterceptor implements NestInterceptor {
  constructor(
    private reflector: Reflector,
    @InjectRepository(AuditLog)
    private auditLogRepository: Repository<AuditLog>,
  ) {}

  intercept(context: ExecutionContext, next: CallHandler): Observable<any> {
    const auditOptions = this.reflector.get<AuditLogOptions>(
      AUDIT_LOG_KEY,
      context.getHandler(),
    );

    if (!auditOptions) {
      return next.handle();
    }

    const request = context.switchToHttp().getRequest();
    const { sessionId } = request.params;
    const deviceId = request.headers['x-device-id'];
    const userAgent = request.headers['user-agent'];
    const ipAddress = request.ip;

    return next.handle().pipe(
      tap(async (result) => {
        try {
          const auditLog = this.auditLogRepository.create({
            sessionId: sessionId || request.body?.sessionId,
            deviceId,
            entityType: auditOptions.entityType,
            entityId: result?.id,
            action: (auditOptions.action as AuditAction) || AuditAction.CREATE,
            newValues: result,
            description: auditOptions.description,
            userAgent,
            ipAddress,
          });

          await this.auditLogRepository.save(auditLog);
        } catch (error) {
          // Log error but don't fail the main operation
          console.error('Audit logging failed:', error);
        }
      }),
    );
  }
}
