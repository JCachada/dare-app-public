// ABOUTME: REST controller for prize management endpoints
// ABOUTME: Handles CRUD operations and state transitions for prizes
import {
  Controller,
  Get,
  Post,
  Body,
  Patch,
  Param,
  Delete,
  Query,
  Headers,
  UseGuards,
} from '@nestjs/common';
import {
  ApiTags,
  ApiOperation,
  ApiResponse,
  ApiParam,
  ApiQuery,
  ApiHeader,
} from '@nestjs/swagger';
import { PrizesService } from './prizes.service';
import { CreatePrizeDto } from './dto/create-prize.dto';
import { UpdatePrizeDto } from './dto/update-prize.dto';
import { PrizeState, Prize } from '../entities/prize.entity';
import {
  EntityLimitsGuard,
  EntityLimits,
} from '../common/guards/entity-limits.guard';

@ApiTags('prizes')
@Controller('prizes')
export class PrizesController {
  constructor(private readonly prizesService: PrizesService) {}

  @Post()
  @UseGuards(EntityLimitsGuard)
  @EntityLimits({ availablePrizes: 20, proposedPrizes: 5 })
  @ApiOperation({
    summary: 'Create a new prize',
    description: 'Creates a new prize that can be redeemed with points',
  })
  @ApiHeader({
    name: 'x-device-id',
    description: 'Device ID of the requesting device',
    required: true,
  })
  @ApiResponse({
    status: 201,
    description: 'Prize created successfully',
    type: Prize,
  })
  @ApiResponse({ status: 400, description: 'Invalid input data' })
  @ApiResponse({ status: 404, description: 'Device not found' })
  @ApiResponse({
    status: 429,
    description: 'Rate limit exceeded for prize creation',
  })
  create(
    @Body() createPrizeDto: CreatePrizeDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    return this.prizesService.create(createPrizeDto, deviceId);
  }

  @Get('session/:sessionId')
  @ApiOperation({
    summary: 'Get prizes for a session',
    description:
      'Retrieves all prizes for a specific session, optionally filtered by state',
  })
  @ApiParam({
    name: 'sessionId',
    description: 'Session ID to retrieve prizes for',
    type: 'string',
    format: 'uuid',
  })
  @ApiQuery({
    name: 'state',
    description: 'Filter prizes by state',
    enum: PrizeState,
    required: false,
  })
  @ApiResponse({
    status: 200,
    description: 'Prizes retrieved successfully',
    type: [Prize],
  })
  @ApiResponse({ status: 404, description: 'Session not found' })
  findBySession(
    @Param('sessionId') sessionId: string,
    @Query('state') state?: PrizeState,
  ) {
    return this.prizesService.findBySession(sessionId, state);
  }

  @Get(':id')
  @ApiOperation({
    summary: 'Get a specific prize',
    description: 'Retrieves a single prize by its ID',
  })
  @ApiParam({
    name: 'id',
    description: 'Prize ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiResponse({
    status: 200,
    description: 'Prize retrieved successfully',
    type: Prize,
  })
  @ApiResponse({ status: 404, description: 'Prize not found' })
  findOne(@Param('id') id: string) {
    return this.prizesService.findOne(id);
  }

  @Patch(':id')
  @ApiOperation({
    summary: 'Update a prize',
    description: 'Updates prize properties including state transitions',
  })
  @ApiParam({
    name: 'id',
    description: 'Prize ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiHeader({
    name: 'x-device-id',
    description: 'Device ID of the requesting device',
    required: true,
  })
  @ApiResponse({
    status: 200,
    description: 'Prize updated successfully',
    type: Prize,
  })
  @ApiResponse({ status: 400, description: 'Invalid input data' })
  @ApiResponse({ status: 404, description: 'Prize not found' })
  @ApiResponse({
    status: 403,
    description: 'Unauthorized to update this prize',
  })
  update(
    @Param('id') id: string,
    @Body() updatePrizeDto: UpdatePrizeDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    return this.prizesService.update(id, updatePrizeDto, deviceId);
  }

  @Delete(':id')
  @ApiOperation({
    summary: 'Delete a prize',
    description: 'Deletes a prize (only allowed for proposer)',
  })
  @ApiParam({
    name: 'id',
    description: 'Prize ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiHeader({
    name: 'x-device-id',
    description: 'Device ID of the requesting device',
    required: true,
  })
  @ApiResponse({ status: 200, description: 'Prize deleted successfully' })
  @ApiResponse({ status: 404, description: 'Prize not found' })
  @ApiResponse({
    status: 403,
    description: 'Unauthorized to delete this prize',
  })
  remove(@Param('id') id: string, @Headers('x-device-id') deviceId: string) {
    return this.prizesService.remove(id, deviceId);
  }
}
