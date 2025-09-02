// ABOUTME: Service for managing prize lifecycle and redemption
// ABOUTME: Enforces business rules for prize creation, approval, and redemption
import {
  Injectable,
  NotFoundException,
  BadRequestException,
  ForbiddenException,
  Inject,
  forwardRef,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Prize, PrizeState } from '../entities/prize.entity';
import { Device, DeviceRole } from '../entities/device.entity';
import { CreatePrizeDto } from './dto/create-prize.dto';
import { UpdatePrizeDto } from './dto/update-prize.dto';
import { NotificationsService } from '../notifications/notifications.service';

@Injectable()
export class PrizesService {
  constructor(
    @InjectRepository(Prize)
    private prizesRepository: Repository<Prize>,
    @InjectRepository(Device)
    private devicesRepository: Repository<Device>,
    @Inject(forwardRef(() => NotificationsService))
    private notificationsService: NotificationsService,
  ) {}

  async create(
    createPrizeDto: CreatePrizeDto,
    deviceId: string,
  ): Promise<Prize> {
    // Get device to check role
    const device = await this.devicesRepository.findOne({
      where: { id: deviceId },
    });

    if (!device) {
      throw new NotFoundException('Device not found');
    }

    // Check session limits
    const availablePrizes = await this.prizesRepository.count({
      where: {
        sessionId: createPrizeDto.sessionId,
        state: PrizeState.AVAILABLE,
      },
    });

    if (availablePrizes >= 20) {
      throw new BadRequestException('Maximum 20 available prizes allowed');
    }

    const proposedPrizes = await this.prizesRepository.count({
      where: {
        sessionId: createPrizeDto.sessionId,
        state: PrizeState.PROPOSED,
      },
    });

    if (proposedPrizes >= 5) {
      throw new BadRequestException('Maximum 5 proposed prizes allowed');
    }

    // Set initial state based on role
    let initialState: PrizeState;
    let proposerDeviceId: string | undefined = undefined;

    if (device.role === DeviceRole.DOER) {
      initialState = PrizeState.PROPOSED;
      proposerDeviceId = deviceId;
    } else {
      initialState = PrizeState.AVAILABLE;
    }

    const prize = this.prizesRepository.create({
      ...createPrizeDto,
      state: initialState,
      proposerDeviceId,
    });

    const savedPrize = await this.prizesRepository.save(prize);

    // Create notifications for prize events
    if (device.role === DeviceRole.DOER && initialState === PrizeState.PROPOSED) {
      // Prize proposed (DOER → DARER)
      await this.notificationsService.createNotificationForCrossRoleAction(
        savedPrize.sessionId,
        deviceId,
        'prize.proposed',
        `New prize proposed: ${savedPrize.name}`,
      );
    } else if (device.role === DeviceRole.DARER && initialState === PrizeState.AVAILABLE) {
      // Prize created (DARER → DOER)
      await this.notificationsService.createNotificationForCrossRoleAction(
        savedPrize.sessionId,
        deviceId,
        'prize.created',
        `New prize available: ${savedPrize.name}`,
      );
    }

    return savedPrize;
  }

  async findBySession(sessionId: string, state?: PrizeState): Promise<Prize[]> {
    const where: any = { sessionId };
    if (state) {
      where.state = state;
    }

    return await this.prizesRepository.find({
      where,
      order: { createdAt: 'DESC' },
    });
  }

  async findOne(id: string): Promise<Prize> {
    const prize = await this.prizesRepository.findOne({ where: { id } });
    if (!prize) {
      throw new NotFoundException('Prize not found');
    }
    return prize;
  }

  async update(
    id: string,
    updatePrizeDto: UpdatePrizeDto,
    deviceId: string,
  ): Promise<Prize> {
    const prize = await this.findOne(id);
    const device = await this.devicesRepository.findOne({
      where: { id: deviceId },
    });

    if (!device) {
      throw new NotFoundException('Device not found');
    }

    // Validate state transitions
    if (updatePrizeDto.state) {
      this.validateStateTransition(
        prize.state,
        updatePrizeDto.state,
        device.role,
      );
    }

    // Only allow certain roles to edit certain fields
    if (device.role === DeviceRole.DOER) {
      // Doers can only redeem available prizes or edit their proposed prizes
      if (
        updatePrizeDto.state &&
        updatePrizeDto.state !== PrizeState.REDEEMED
      ) {
        if (
          prize.state !== PrizeState.PROPOSED ||
          prize.proposerDeviceId !== deviceId
        ) {
          throw new ForbiddenException('Cannot modify this prize');
        }
      }
    }

    const previousState = prize.state;
    Object.assign(prize, updatePrizeDto);

    // If prize is being redeemed, set awardedToDeviceId
    if (updatePrizeDto.state === PrizeState.REDEEMED) {
      prize.awardedToDeviceId = deviceId;
    }

    const updatedPrize = await this.prizesRepository.save(prize);

    // Create notifications for state changes
    if (updatePrizeDto.state && updatePrizeDto.state !== previousState) {
      let message = '';
      let eventType = '';

      switch (updatePrizeDto.state) {
        case PrizeState.AVAILABLE:
          // Prize approved (DARER → DOER)
          message = `Prize approved: ${updatedPrize.name}`;
          eventType = 'prize.approved';
          break;
        case PrizeState.REJECTED:
          // Prize rejected (DARER → DOER)
          message = `Prize rejected: ${updatedPrize.name}`;
          eventType = 'prize.rejected';
          break;
        case PrizeState.REDEEMED:
          // Doer attempts to redeem prize (DOER → DARER)
          message = `Prize redeemed: ${updatedPrize.name}`;
          eventType = 'prize.redeemed';
          break;
      }

      if (message) {
        await this.notificationsService.createNotificationForCrossRoleAction(
          updatedPrize.sessionId,
          deviceId,
          eventType,
          message,
        );
      }
    }

    return updatedPrize;
  }

  async remove(id: string, deviceId: string): Promise<void> {
    const prize = await this.findOne(id);
    const device = await this.devicesRepository.findOne({
      where: { id: deviceId },
    });

    if (!device) {
      throw new NotFoundException('Device not found');
    }

    // Only allow deletion of proposed prizes by their proposer or any prize by darer
    if (device.role === DeviceRole.DOER) {
      if (
        prize.state !== PrizeState.PROPOSED ||
        prize.proposerDeviceId !== deviceId
      ) {
        throw new ForbiddenException('Cannot delete this prize');
      }
    }

    await this.prizesRepository.remove(prize);
  }

  private validateStateTransition(
    currentState: PrizeState,
    newState: PrizeState,
    deviceRole: DeviceRole,
  ) {
    const validTransitions: Record<PrizeState, PrizeState[]> = {
      [PrizeState.PROPOSED]: [PrizeState.AVAILABLE, PrizeState.REJECTED],
      [PrizeState.AVAILABLE]: [PrizeState.REDEEMED, PrizeState.REJECTED],
      [PrizeState.REDEEMED]: [],
      [PrizeState.REJECTED]: [],
    };

    if (!validTransitions[currentState]?.includes(newState)) {
      throw new BadRequestException(
        `Invalid state transition from ${currentState} to ${newState}`,
      );
    }

    // Role-based transition restrictions
    if (deviceRole === DeviceRole.DOER) {
      if (
        newState === PrizeState.AVAILABLE ||
        newState === PrizeState.REJECTED
      ) {
        throw new ForbiddenException('Only Darer can approve/reject prizes');
      }
    }
  }
}
