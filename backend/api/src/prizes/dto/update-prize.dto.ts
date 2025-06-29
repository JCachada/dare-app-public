// ABOUTME: DTO for updating prize state and content
// ABOUTME: Allows state transitions and content modifications with validation
import { IsEnum, IsOptional, IsString, IsInt, Min } from 'class-validator';
import { PrizeState } from '../../entities/prize.entity';

export class UpdatePrizeDto {
  @IsOptional()
  @IsString()
  name?: string;

  @IsOptional()
  @IsString()
  description?: string;

  @IsOptional()
  @IsInt()
  @Min(1)
  cost?: number;

  @IsOptional()
  @IsEnum(PrizeState)
  state?: PrizeState;

  @IsOptional()
  @IsString()
  comments?: string;
}
