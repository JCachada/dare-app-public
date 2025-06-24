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
} from '@nestjs/common';
import { DaresService } from './dares.service';
import { CreateDareDto } from './dto/create-dare.dto';
import { UpdateDareDto } from './dto/update-dare.dto';
import { DareState } from '../entities/dare.entity';

@Controller('dares')
export class DaresController {
  constructor(private readonly daresService: DaresService) {}

  @Post()
  create(
    @Body() createDareDto: CreateDareDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    return this.daresService.create(createDareDto, deviceId);
  }

  @Get('session/:sessionId')
  findBySession(
    @Param('sessionId') sessionId: string,
    @Query('state') state?: DareState,
  ) {
    return this.daresService.findBySession(sessionId, state);
  }

  @Get(':id')
  findOne(@Param('id') id: string) {
    return this.daresService.findOne(id);
  }

  @Patch(':id')
  update(
    @Param('id') id: string,
    @Body() updateDareDto: UpdateDareDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    return this.daresService.update(id, updateDareDto, deviceId);
  }

  @Delete(':id')
  remove(@Param('id') id: string, @Headers('x-device-id') deviceId: string) {
    return this.daresService.remove(id, deviceId);
  }
}
