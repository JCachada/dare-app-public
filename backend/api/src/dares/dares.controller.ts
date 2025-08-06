// ABOUTME: REST controller for dare management endpoints
// ABOUTME: Handles CRUD operations and state transitions for dares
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
  ApiBearerAuth,
} from '@nestjs/swagger';
import { DaresService } from './dares.service';
import { CreateDareDto } from './dto/create-dare.dto';
import { UpdateDareDto } from './dto/update-dare.dto';
import { DareState, Dare } from '../entities/dare.entity';
import {
  EntityLimitsGuard,
  EntityLimits,
} from '../common/guards/entity-limits.guard';

@ApiTags('dares')
@Controller('dares')
export class DaresController {
  constructor(private readonly daresService: DaresService) {}

  @Post()
  @UseGuards(EntityLimitsGuard)
  @EntityLimits({ activeDares: 20, proposedDares: 5 })
  @ApiOperation({
    summary: 'Create a new dare',
    description: 'Creates a new dare with specified conditions and points',
  })
  @ApiHeader({
    name: 'x-device-id',
    description: 'Device ID of the requesting device',
    required: true,
  })
  @ApiResponse({
    status: 201,
    description: 'Dare created successfully',
    type: Dare,
  })
  @ApiResponse({ status: 400, description: 'Invalid input data' })
  @ApiResponse({ status: 404, description: 'Device not found' })
  @ApiResponse({
    status: 429,
    description: 'Rate limit exceeded for dare creation',
  })
  create(
    @Body() createDareDto: CreateDareDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    return this.daresService.create(createDareDto, deviceId);
  }

  @Get('session/:sessionId')
  @ApiOperation({
    summary: 'Get dares for a session',
    description:
      'Retrieves all dares for a specific session, optionally filtered by state',
  })
  @ApiParam({
    name: 'sessionId',
    description: 'Session ID to retrieve dares for',
    type: 'string',
    format: 'uuid',
  })
  @ApiQuery({
    name: 'state',
    description: 'Filter dares by state',
    enum: DareState,
    required: false,
  })
  @ApiResponse({
    status: 200,
    description: 'Dares retrieved successfully',
    type: [Dare],
  })
  @ApiResponse({ status: 404, description: 'Session not found' })
  findBySession(
    @Param('sessionId') sessionId: string,
    @Query('state') state?: DareState,
  ) {
    return this.daresService.findBySession(sessionId, state);
  }

  @Get(':id')
  @ApiOperation({
    summary: 'Get a specific dare',
    description: 'Retrieves a single dare by its ID',
  })
  @ApiParam({
    name: 'id',
    description: 'Dare ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiResponse({
    status: 200,
    description: 'Dare retrieved successfully',
    type: Dare,
  })
  @ApiResponse({ status: 404, description: 'Dare not found' })
  findOne(@Param('id') id: string) {
    return this.daresService.findOne(id);
  }

  @Patch(':id')
  @ApiOperation({
    summary: 'Update a dare',
    description: 'Updates dare properties including state transitions',
  })
  @ApiParam({
    name: 'id',
    description: 'Dare ID',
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
    description: 'Dare updated successfully',
    type: Dare,
  })
  @ApiResponse({ status: 400, description: 'Invalid input data' })
  @ApiResponse({ status: 404, description: 'Dare not found' })
  @ApiResponse({ status: 403, description: 'Unauthorized to update this dare' })
  update(
    @Param('id') id: string,
    @Body() updateDareDto: UpdateDareDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    return this.daresService.update(id, updateDareDto, deviceId);
  }

  @Delete(':id')
  @ApiOperation({
    summary: 'Delete a dare',
    description: 'Deletes a dare (only allowed for proposer)',
  })
  @ApiParam({
    name: 'id',
    description: 'Dare ID',
    type: 'string',
    format: 'uuid',
  })
  @ApiHeader({
    name: 'x-device-id',
    description: 'Device ID of the requesting device',
    required: true,
  })
  @ApiResponse({ status: 200, description: 'Dare deleted successfully' })
  @ApiResponse({ status: 404, description: 'Dare not found' })
  @ApiResponse({ status: 403, description: 'Unauthorized to delete this dare' })
  remove(@Param('id') id: string, @Headers('x-device-id') deviceId: string) {
    return this.daresService.remove(id, deviceId);
  }
}
