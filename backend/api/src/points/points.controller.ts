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
import { PointsService } from './points.service';
import { AwardPointsDto } from './dto/award-points.dto';

@Controller('api/v1/points')
export class PointsController {
  constructor(private readonly pointsService: PointsService) {}

  @Get(':sessionId')
  async getPoints(@Param('sessionId') sessionId: string) {
    return this.pointsService.getPointsBySession(sessionId);
  }

  @Post('award')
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
  async getAuditLog(@Param('sessionId') sessionId: string) {
    return this.pointsService.getAuditLog(sessionId);
  }
}
