// ABOUTME: REST controller for notification management endpoints
// ABOUTME: Handles notification creation, retrieval, and preference management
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
import {
  ApiTags,
  ApiOperation,
  ApiResponse,
  ApiParam,
  ApiQuery,
  ApiBody,
} from '@nestjs/swagger';
import { NotificationsService } from './notifications.service';
import { CreateNotificationDto } from './dto/create-notification.dto';
import { MarkReadDto } from './dto/mark-read.dto';
import { Notification } from '../entities/notification.entity';
import { NotificationPreference } from '../entities/notification-preference.entity';

@ApiTags('notifications')
@Controller('notifications')
export class NotificationsController {
  constructor(private readonly notificationsService: NotificationsService) {}

  @Post()
  @ApiOperation({
    summary: 'Create a notification',
    description: 'Creates a new notification for a specific device',
  })
  @ApiResponse({
    status: 201,
    description: 'Notification created successfully',
    type: Notification,
  })
  @ApiResponse({ status: 400, description: 'Invalid input data' })
  @ApiResponse({ status: 404, description: 'Session or device not found' })
  async create(@Body() createNotificationDto: CreateNotificationDto) {
    return this.notificationsService.createNotification(createNotificationDto);
  }

  @Get()
  @ApiOperation({
    summary: 'Get notifications for a device',
    description:
      'Retrieves all notifications for a specific device in a session',
  })
  @ApiQuery({
    name: 'sessionId',
    description: 'Session ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiQuery({
    name: 'deviceId',
    description: 'Device ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiResponse({
    status: 200,
    description: 'Notifications retrieved successfully',
    type: [Notification],
  })
  @ApiResponse({ status: 404, description: 'Session or device not found' })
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
  @ApiOperation({
    summary: 'Mark notification as read',
    description: 'Marks a specific notification as read by a device',
  })
  @ApiParam({
    name: 'id',
    description: 'Notification ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiResponse({
    status: 200,
    description: 'Notification marked as read successfully',
    type: Notification,
  })
  @ApiResponse({ status: 404, description: 'Notification not found' })
  async markAsRead(@Param('id') id: string, @Body() markReadDto: MarkReadDto) {
    return this.notificationsService.markAsRead(id, markReadDto.deviceId);
  }

  @Post('mark-all-read')
  @ApiOperation({
    summary: 'Mark all notifications as read',
    description: 'Marks all notifications as read for a device in a session',
  })
  @ApiBody({
    schema: {
      type: 'object',
      properties: {
        sessionId: { type: 'string', format: 'uuid' },
        deviceId: { type: 'string', format: 'uuid' },
      },
      required: ['sessionId', 'deviceId'],
    },
  })
  @ApiResponse({
    status: 200,
    description: 'All notifications marked as read successfully',
    schema: { type: 'object', properties: { success: { type: 'boolean' } } },
  })
  @ApiResponse({ status: 404, description: 'Session or device not found' })
  async markAllAsRead(@Body() body: { sessionId: string; deviceId: string }) {
    await this.notificationsService.markAllAsRead(
      body.sessionId,
      body.deviceId,
    );
    return { success: true };
  }

  @Get('preferences')
  @ApiOperation({
    summary: 'Get notification preferences',
    description: 'Retrieves notification preferences for a device',
  })
  @ApiQuery({
    name: 'deviceId',
    description: 'Device ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiResponse({
    status: 200,
    description: 'Preferences retrieved successfully',
    type: [NotificationPreference],
  })
  @ApiResponse({ status: 404, description: 'Device not found' })
  async getPreferences(@Query('deviceId') deviceId: string) {
    return this.notificationsService.getNotificationPreferences(deviceId);
  }

  @Post('preferences')
  @ApiOperation({
    summary: 'Update notification preference',
    description:
      'Updates a notification preference for a device and event type',
  })
  @ApiBody({
    schema: {
      type: 'object',
      properties: {
        deviceId: { type: 'string', format: 'uuid' },
        eventType: { type: 'string', maxLength: 50 },
        pushEnabled: { type: 'boolean' },
      },
      required: ['deviceId', 'eventType', 'pushEnabled'],
    },
  })
  @ApiResponse({
    status: 200,
    description: 'Preference updated successfully',
    type: NotificationPreference,
  })
  @ApiResponse({ status: 404, description: 'Device not found' })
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
