// ABOUTME: DTO for updating dare state and content
// ABOUTME: Allows state transitions and content modifications with validation
import { IsEnum, IsOptional, IsString, IsInt, Min } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';
import { DareState } from '../../entities/dare.entity';

export class UpdateDareDto {
  @ApiProperty({
    description: 'Updated title of the dare',
    example: 'Do 15 push-ups',
    maxLength: 255,
    required: false,
  })
  @IsOptional()
  @IsString()
  title?: string;

  @ApiProperty({
    description: 'Updated conditions that must be met to complete the dare',
    example: 'Perform 15 consecutive push-ups with proper form',
    required: false,
  })
  @IsOptional()
  @IsString()
  conditions?: string;

  @ApiProperty({
    description: 'Updated points awarded for completing this dare',
    example: 75,
    minimum: 1,
    required: false,
  })
  @IsOptional()
  @IsInt()
  @Min(1)
  points?: number;

  @ApiProperty({
    enum: DareState,
    description: 'New state for the dare',
    example: DareState.ACTIVE,
    required: false,
    enumName: 'DareState',
  })
  @IsOptional()
  @IsEnum(DareState)
  state?: DareState;

  @ApiProperty({
    description: 'Updated comments or notes about the dare',
    example: 'Updated instructions for better form',
    required: false,
  })
  @IsOptional()
  @IsString()
  comments?: string;
}
