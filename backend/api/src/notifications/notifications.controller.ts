import {
  Controller,
  Get,
  Post,
  Patch,
  Param,
  Body,
  Query,
  UseGuards,
} from '@nestjs/common';
import { NotificationsService } from './notifications.service';
import { CreateNotificationDto } from './dto/create-notification.dto';
import { MarkReadDto } from './dto/mark-read.dto';

@Controller('notifications')
export class NotificationsController {
  constructor(private readonly notificationsService: NotificationsService) {}

  @Post()
  async create(@Body() createNotificationDto: CreateNotificationDto) {
    return this.notificationsService.createNotification(createNotificationDto);
  }

  @Get()
  async findBySessionAndDevice(
    @Query('sessionId') sessionId: string,
    @Query('deviceId') deviceId: string,
  ) {
    return this.notificationsService.findBySessionAndDevice(
      sessionId,
      deviceId,
    );
  }

  @Patch(':id/read')
  async markAsRead(@Param('id') id: string, @Body() markReadDto: MarkReadDto) {
    return this.notificationsService.markAsRead(id, markReadDto.deviceId);
  }

  @Post('mark-all-read')
  async markAllAsRead(@Body() body: { sessionId: string; deviceId: string }) {
    await this.notificationsService.markAllAsRead(
      body.sessionId,
      body.deviceId,
    );
    return { success: true };
  }

  @Get('preferences')
  async getPreferences(@Query('deviceId') deviceId: string) {
    return this.notificationsService.getNotificationPreferences(deviceId);
  }

  @Post('preferences')
  async updatePreference(
    @Body() body: { deviceId: string; eventType: string; pushEnabled: boolean },
  ) {
    return this.notificationsService.updateNotificationPreference(
      body.deviceId,
      body.eventType,
      body.pushEnabled,
    );
  }
}
