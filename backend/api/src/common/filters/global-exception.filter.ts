import {
  ExceptionFilter,
  Catch,
  ArgumentsHost,
  HttpException,
  HttpStatus,
  Logger,
} from '@nestjs/common';
import { Request, Response } from 'express';

export interface ErrorResponse {
  statusCode: number;
  error: string;
  message: string | string[];
  timestamp: string;
  path: string;
  errorCode?: string;
}

@Catch()
export class GlobalExceptionFilter implements ExceptionFilter {
  private readonly logger = new Logger(GlobalExceptionFilter.name);

  catch(exception: unknown, host: ArgumentsHost): void {
    const ctx = host.switchToHttp();
    const response = ctx.getResponse<Response>();
    const request = ctx.getRequest<Request>();

    let status: number;
    let message: string | string[];
    let error: string;
    let errorCode: string | undefined;

    if (exception instanceof HttpException) {
      status = exception.getStatus();
      const exceptionResponse = exception.getResponse();

      if (typeof exceptionResponse === 'string') {
        message = exceptionResponse;
        error = HttpStatus[status] || 'Unknown Error';
      } else if (typeof exceptionResponse === 'object') {
        const responseObj = exceptionResponse as any;
        message = responseObj.message || exception.message;
        error = responseObj.error || HttpStatus[status] || 'Unknown Error';
        errorCode = this.getErrorCode(status, message);
      } else {
        message = exception.message;
        error = HttpStatus[status] || 'Unknown Error';
      }
    } else {
      // Unknown error
      status = HttpStatus.INTERNAL_SERVER_ERROR;
      message = 'Internal server error';
      error = 'Internal Server Error';

      // Log unknown errors for debugging
      this.logger.error('Unknown error occurred:', exception);
    }

    const errorResponse: ErrorResponse = {
      statusCode: status,
      error,
      message,
      timestamp: new Date().toISOString(),
      path: request.url,
      ...(errorCode && { errorCode }),
    };

    // Log errors for monitoring (but not client errors like 400, 401, 403)
    if (status >= 500) {
      this.logger.error(
        `${request.method} ${request.url} - ${status} - ${message}`,
        exception instanceof Error ? exception.stack : exception,
      );
    }

    response.status(status).json(errorResponse);
  }

  private getErrorCode(
    status: number,
    message: string | string[],
  ): string | undefined {
    const messageStr = Array.isArray(message) ? message.join(' ') : message;

    // Map specific error messages to codes that mobile can handle
    if (status === 400) {
      if (messageStr.includes('active dares')) return 'DARE_LIMIT_EXCEEDED';
      if (messageStr.includes('proposed dares'))
        return 'PROPOSED_DARE_LIMIT_EXCEEDED';
      if (messageStr.includes('available prizes'))
        return 'PRIZE_LIMIT_EXCEEDED';
      if (messageStr.includes('proposed prizes'))
        return 'PROPOSED_PRIZE_LIMIT_EXCEEDED';
      if (messageStr.includes('Duplicate')) return 'DUPLICATE_ENTRY';
      return 'VALIDATION_ERROR';
    }

    if (status === 401) return 'UNAUTHORIZED';
    if (status === 403) return 'FORBIDDEN';
    if (status === 404) {
      if (messageStr.includes('Session')) return 'SESSION_NOT_FOUND';
      if (messageStr.includes('Device')) return 'DEVICE_NOT_FOUND';
      if (messageStr.includes('Dare')) return 'DARE_NOT_FOUND';
      if (messageStr.includes('Prize')) return 'PRIZE_NOT_FOUND';
      return 'NOT_FOUND';
    }

    if (status === 409) return 'CONFLICT';
    if (status >= 500) return 'INTERNAL_ERROR';

    return undefined;
  }
}
