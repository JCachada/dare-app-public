// ABOUTME: DTO for creating new notifications with validation
// ABOUTME: Validates notification creation input including session, message and targeting
import { IsUUID, IsString, IsNotEmpty, IsOptional } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class CreateNotificationDto {
  @ApiProperty({
    description: 'Session this notification belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  @IsNotEmpty()
  sessionId: string;

  @ApiProperty({
    description: 'Notification message content',
    example: 'A new dare has been proposed: Do 10 push-ups',
    maxLength: 500,
  })
  @IsString()
  @IsNotEmpty()
  message: string;

  @ApiProperty({
    description: 'Type of event that triggered this notification',
    example: 'DARE_PROPOSED',
    maxLength: 50,
  })
  @IsString()
  @IsNotEmpty()
  eventType: string;

  @ApiProperty({
    description: 'Device ID this notification is targeted to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  @IsNotEmpty()
  targetDeviceId: string;

  @ApiProperty({
    description: 'Device ID that marked this notification as read',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
    required: false,
  })
  @IsUUID()
  @IsOptional()
  readByDeviceId?: string;
}
