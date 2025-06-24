import { IsUUID, IsString, IsNotEmpty, IsOptional } from 'class-validator';

export class CreateNotificationDto {
  @IsUUID()
  @IsNotEmpty()
  sessionId: string;

  @IsString()
  @IsNotEmpty()
  message: string;

  @IsString()
  @IsNotEmpty()
  eventType: string;

  @IsUUID()
  @IsNotEmpty()
  targetDeviceId: string;

  @IsUUID()
  @IsOptional()
  readByDeviceId?: string;
}
