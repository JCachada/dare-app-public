// ABOUTME: DTO for updating prize state and content
// ABOUTME: Allows state transitions and content modifications with validation
import { IsEnum, IsOptional, IsString, IsInt, Min } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';
import { PrizeState } from '../../entities/prize.entity';

export class UpdatePrizeDto {
  @ApiProperty({
    description: 'Updated name of the prize',
    example: 'Extra 45 minutes of screen time',
    maxLength: 255,
    required: false,
  })
  @IsOptional()
  @IsString()
  name?: string;

  @ApiProperty({
    description: 'Updated description of the prize',
    example: 'Enjoy an extra 45 minutes of screen time on your favorite device',
    required: false,
  })
  @IsOptional()
  @IsString()
  description?: string;

  @ApiProperty({
    description: 'Updated points cost to redeem this prize',
    example: 150,
    minimum: 1,
    required: false,
  })
  @IsOptional()
  @IsInt()
  @Min(1)
  cost?: number;

  @ApiProperty({
    enum: PrizeState,
    description: 'New state for the prize',
    example: PrizeState.REDEEMED,
    required: false,
    enumName: 'PrizeState',
  })
  @IsOptional()
  @IsEnum(PrizeState)
  state?: PrizeState;

  @ApiProperty({
    description: 'Updated comments or notes about the prize',
    example: 'Now valid for weekdays as well',
    required: false,
  })
  @IsOptional()
  @IsString()
  comments?: string;
}
