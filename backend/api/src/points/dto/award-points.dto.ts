// ABOUTME: DTO for awarding points to a session for completing a dare
// ABOUTME: Validates that points are positive and within reasonable bounds
import { IsUUID, IsInt, Min, Max, IsOptional, IsString } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class AwardPointsDto {
  @ApiProperty({
    description: 'Session to award points to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  sessionId: string;

  @ApiProperty({
    description: 'Dare that was completed to earn these points',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  dareId: string;

  @ApiProperty({
    description: 'Number of points to award',
    example: 50,
    minimum: 1,
    maximum: 1000,
  })
  @IsInt()
  @Min(1)
  @Max(1000)
  points: number;

  @ApiProperty({
    description: 'Optional description of why the points were awarded',
    example: 'Completed push-ups dare with excellent form',
    required: false,
  })
  @IsOptional()
  @IsString()
  description?: string;
}
