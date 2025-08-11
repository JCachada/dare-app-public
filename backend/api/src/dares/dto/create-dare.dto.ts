// ABOUTME: DTO for creating new dares with validation
// ABOUTME: Validates dare creation input including title, conditions and points
import {
  IsString,
  IsNotEmpty,
  IsInt,
  Min,
  IsOptional,
  IsUUID,
  IsBoolean,
} from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class CreateDareDto {
  @ApiProperty({
    description: 'Session this dare belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  sessionId: string;

  @ApiProperty({
    description: 'Title of the dare',
    example: 'Do 10 push-ups',
    maxLength: 255,
  })
  @IsString()
  @IsNotEmpty()
  title: string;

  @ApiProperty({
    description: 'Detailed conditions that must be met to complete the dare',
    example: 'Perform 10 consecutive push-ups with proper form',
  })
  @IsString()
  @IsNotEmpty()
  conditions: string;

  @ApiProperty({
    description: 'Points awarded for completing this dare',
    example: 50,
    minimum: 1,
  })
  @IsInt()
  @Min(1)
  points: number;

  @ApiProperty({
    description: 'Additional comments or notes about the dare',
    example: 'Make sure to maintain proper form throughout',
    required: false,
  })
  @IsString()
  @IsOptional()
  comments?: string;

  @ApiProperty({
    description: 'Whether this dare can be completed multiple times',
    example: false,
    required: false,
    default: false,
  })
  @IsBoolean()
  @IsOptional()
  isRepeatable?: boolean = false;
}
