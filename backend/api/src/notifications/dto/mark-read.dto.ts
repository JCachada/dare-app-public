// ABOUTME: DTO for marking notifications as read
// ABOUTME: Validates device ID for notification read status updates
import { IsUUID, IsNotEmpty } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class MarkReadDto {
  @ApiProperty({
    description: 'Device ID marking the notification as read',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  @IsNotEmpty()
  deviceId: string;
}
