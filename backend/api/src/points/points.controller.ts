// ABOUTME: REST controller for points operations including awarding points
// ABOUTME: Handles GET for current points and POST for awarding points with validation
import {
  Controller,
  Get,
  Post,
  Body,
  Param,
  Headers,
  ValidationPipe,
} from '@nestjs/common';
import {
  ApiTags,
  ApiOperation,
  ApiResponse,
  ApiParam,
  ApiHeader,
} from '@nestjs/swagger';
import { PointsService } from './points.service';
import { AwardPointsDto } from './dto/award-points.dto';
import { Points } from '../entities/points.entity';
import { AuditLog } from '../entities/audit-log.entity';

@ApiTags('points')
@Controller('api/v1/points')
export class PointsController {
  constructor(private readonly pointsService: PointsService) {}

  @Get(':sessionId')
  @ApiOperation({
    summary: 'Get points for a session',
    description: 'Retrieves the current point total for a specific session',
  })
  @ApiParam({
    name: 'sessionId',
    description: 'Session ID to retrieve points for',
    type: 'string',
    format: 'uuid',
  })
  @ApiResponse({
    status: 200,
    description: 'Points retrieved successfully',
    type: Points,
  })
  @ApiResponse({ status: 404, description: 'Session not found' })
  async getPoints(@Param('sessionId') sessionId: string) {
    return this.pointsService.getPointsBySession(sessionId);
  }

  @Post('award')
  @ApiOperation({
    summary: 'Award points',
    description: 'Awards points to a session for completing a dare',
  })
  @ApiHeader({
    name: 'x-device-id',
    description: 'Device ID of the requesting device',
    required: true,
  })
  @ApiResponse({
    status: 201,
    description: 'Points awarded successfully',
    type: Points,
  })
  @ApiResponse({
    status: 400,
    description: 'Invalid input data or points already awarded',
  })
  @ApiResponse({ status: 404, description: 'Session or dare not found' })
  @ApiResponse({ status: 403, description: 'Unauthorized to award points' })
  async awardPoints(
    @Body(ValidationPipe) awardPointsDto: AwardPointsDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    if (!deviceId) {
      throw new Error('x-device-id header is required');
    }
    return this.pointsService.awardPoints(awardPointsDto, deviceId);
  }

  @Get(':sessionId/audit')
  @ApiOperation({
    summary: 'Get audit log for a session',
    description:
      'Retrieves the audit log of point awards for a specific session',
  })
  @ApiParam({
    name: 'sessionId',
    description: 'Session ID to retrieve audit log for',
    type: 'string',
    format: 'uuid',
  })
  @ApiResponse({
    status: 200,
    description: 'Audit log retrieved successfully',
    type: [AuditLog],
  })
  @ApiResponse({ status: 404, description: 'Session not found' })
  async getAuditLog(@Param('sessionId') sessionId: string) {
    return this.pointsService.getAuditLog(sessionId);
  }
}
