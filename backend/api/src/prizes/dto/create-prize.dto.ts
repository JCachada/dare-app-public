// ABOUTME: DTO for creating new prizes with validation
// ABOUTME: Validates prize creation input including name, cost and optional comments
import {
  IsString,
  IsNotEmpty,
  IsInt,
  Min,
  IsOptional,
  IsUUID,
} from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class CreatePrizeDto {
  @ApiProperty({
    description: 'Session this prize belongs to',
    example: 'f47ac10b-58cc-4372-a567-0e02b2c3d479',
    format: 'uuid',
  })
  @IsUUID()
  sessionId: string;

  @ApiProperty({
    description: 'Name of the prize',
    example: 'Extra 30 minutes of screen time',
    maxLength: 255,
  })
  @IsString()
  @IsNotEmpty()
  name: string;

  @ApiProperty({
    description: 'Detailed description of the prize',
    example: 'Enjoy an extra 30 minutes of screen time on your favorite device',
  })
  @IsString()
  @IsNotEmpty()
  description: string;

  @ApiProperty({
    description: 'Points cost to redeem this prize',
    example: 100,
    minimum: 1,
  })
  @IsInt()
  @Min(1)
  cost: number;

  @ApiProperty({
    description: 'Additional comments or notes about the prize',
    example: 'Valid for weekends only',
    required: false,
  })
  @IsString()
  @IsOptional()
  comments?: string;
}
