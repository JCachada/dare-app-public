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
} from '@nestjs/common';
import { PrizesService } from './prizes.service';
import { CreatePrizeDto } from './dto/create-prize.dto';
import { UpdatePrizeDto } from './dto/update-prize.dto';
import { PrizeState } from '../entities/prize.entity';

@Controller('prizes')
export class PrizesController {
  constructor(private readonly prizesService: PrizesService) {}

  @Post()
  create(
    @Body() createPrizeDto: CreatePrizeDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    return this.prizesService.create(createPrizeDto, deviceId);
  }

  @Get('session/:sessionId')
  findBySession(
    @Param('sessionId') sessionId: string,
    @Query('state') state?: PrizeState,
  ) {
    return this.prizesService.findBySession(sessionId, state);
  }

  @Get(':id')
  findOne(@Param('id') id: string) {
    return this.prizesService.findOne(id);
  }

  @Patch(':id')
  update(
    @Param('id') id: string,
    @Body() updatePrizeDto: UpdatePrizeDto,
    @Headers('x-device-id') deviceId: string,
  ) {
    return this.prizesService.update(id, updatePrizeDto, deviceId);
  }

  @Delete(':id')
  remove(@Param('id') id: string, @Headers('x-device-id') deviceId: string) {
    return this.prizesService.remove(id, deviceId);
  }
}
