import { Test, TestingModule } from '@nestjs/testing';
import {
  ArgumentsHost,
  BadRequestException,
  HttpException,
  HttpStatus,
  InternalServerErrorException,
  NotFoundException,
  Logger,
} from '@nestjs/common';
import { GlobalExceptionFilter } from '../../../../src/common/filters/global-exception.filter';

describe('GlobalExceptionFilter', () => {
  let filter: GlobalExceptionFilter;
  let mockResponse: any;
  let mockRequest: any;
  let mockArgumentsHost: ArgumentsHost;

  beforeEach(async () => {
    // Mock the Logger to prevent actual logging during tests
    jest.spyOn(Logger.prototype, 'error').mockImplementation(() => {});

    const module: TestingModule = await Test.createTestingModule({
      providers: [GlobalExceptionFilter],
    }).compile();

    filter = module.get<GlobalExceptionFilter>(GlobalExceptionFilter);

    mockResponse = {
      status: jest.fn().mockReturnThis(),
      json: jest.fn().mockReturnThis(),
    };

    mockRequest = {
      url: '/api/test',
    };

    mockArgumentsHost = {
      switchToHttp: () => ({
        getResponse: () => mockResponse,
        getRequest: () => mockRequest,
      }),
    } as ArgumentsHost;
  });

  afterEach(() => {
    jest.clearAllMocks();
    jest.restoreAllMocks();
  });

  describe('catch', () => {
    it('should handle BadRequestException with entity limits error', () => {
      const exception = new BadRequestException(
        'Maximum 5 active dares allowed',
      );

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(400);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 400,
        error: 'Bad Request',
        message: 'Maximum 5 active dares allowed',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'DARE_LIMIT_EXCEEDED',
      });
    });

    it('should handle BadRequestException with proposed dare limits error', () => {
      const exception = new BadRequestException(
        'Maximum 3 proposed dares allowed',
      );

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(400);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 400,
        error: 'Bad Request',
        message: 'Maximum 3 proposed dares allowed',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'PROPOSED_DARE_LIMIT_EXCEEDED',
      });
    });

    it('should handle BadRequestException with prize limits error', () => {
      const exception = new BadRequestException(
        'Maximum 10 available prizes allowed',
      );

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(400);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 400,
        error: 'Bad Request',
        message: 'Maximum 10 available prizes allowed',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'PRIZE_LIMIT_EXCEEDED',
      });
    });

    it('should handle BadRequestException with proposed prize limits error', () => {
      const exception = new BadRequestException(
        'Maximum 2 proposed prizes allowed',
      );

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(400);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 400,
        error: 'Bad Request',
        message: 'Maximum 2 proposed prizes allowed',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'PROPOSED_PRIZE_LIMIT_EXCEEDED',
      });
    });

    it('should handle NotFoundException', () => {
      const exception = new NotFoundException('Session not found');

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(404);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 404,
        error: 'Not Found',
        message: 'Session not found',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'SESSION_NOT_FOUND',
      });
    });

    it('should handle NotFoundException with device error', () => {
      const exception = new NotFoundException('Device not found');

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(404);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 404,
        error: 'Not Found',
        message: 'Device not found',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'DEVICE_NOT_FOUND',
      });
    });

    it('should handle NotFoundException with dare error', () => {
      const exception = new NotFoundException('Dare not found');

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(404);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 404,
        error: 'Not Found',
        message: 'Dare not found',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'DARE_NOT_FOUND',
      });
    });

    it('should handle NotFoundException with prize error', () => {
      const exception = new NotFoundException('Prize not found');

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(404);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 404,
        error: 'Not Found',
        message: 'Prize not found',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'PRIZE_NOT_FOUND',
      });
    });

    it('should handle generic HttpException', () => {
      const exception = new HttpException('Some error', HttpStatus.FORBIDDEN);

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(403);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 403,
        error: 'FORBIDDEN',
        message: 'Some error',
        timestamp: expect.any(String),
        path: '/api/test',
      });
    });

    it('should handle HttpException with array message', () => {
      const exception = new BadRequestException([
        'Field 1 is required',
        'Field 2 is invalid',
      ]);

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(400);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 400,
        error: 'Bad Request',
        message: ['Field 1 is required', 'Field 2 is invalid'],
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'VALIDATION_ERROR',
      });
    });

    it('should handle unknown exceptions', () => {
      const exception = new Error('Unknown error');

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(500);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 500,
        error: 'Internal Server Error',
        message: 'Internal server error',
        timestamp: expect.any(String),
        path: '/api/test',
      });
    });

    it('should handle InternalServerErrorException', () => {
      const exception = new InternalServerErrorException(
        'Database connection failed',
      );

      filter.catch(exception, mockArgumentsHost);

      expect(mockResponse.status).toHaveBeenCalledWith(500);
      expect(mockResponse.json).toHaveBeenCalledWith({
        statusCode: 500,
        error: 'Internal Server Error',
        message: 'Database connection failed',
        timestamp: expect.any(String),
        path: '/api/test',
        errorCode: 'INTERNAL_ERROR',
      });
    });

    it('should generate proper timestamp format', () => {
      const exception = new BadRequestException('Test error');
      const beforeTime = new Date().toISOString();

      filter.catch(exception, mockArgumentsHost);

      const afterTime = new Date().toISOString();
      const response = mockResponse.json.mock.calls[0][0];

      expect(response.timestamp).toMatch(
        /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z$/,
      );
      expect(response.timestamp >= beforeTime).toBe(true);
      expect(response.timestamp <= afterTime).toBe(true);
    });

    it('should add VALIDATION_ERROR code for generic BadRequestException', () => {
      const exception = new BadRequestException('Generic validation error');

      filter.catch(exception, mockArgumentsHost);

      const response = mockResponse.json.mock.calls[0][0];
      expect(response.errorCode).toBe('VALIDATION_ERROR');
    });
  });
});
