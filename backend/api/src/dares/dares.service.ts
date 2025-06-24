// ABOUTME: Service for managing dare lifecycle and state transitions
// ABOUTME: Enforces business rules for dare creation, approval, and completion
import {
  Injectable,
  NotFoundException,
  BadRequestException,
  ForbiddenException,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Dare, DareState } from '../entities/dare.entity';
import { Device, DeviceRole } from '../entities/device.entity';
import { CreateDareDto } from './dto/create-dare.dto';
import { UpdateDareDto } from './dto/update-dare.dto';

@Injectable()
export class DaresService {
  constructor(
    @InjectRepository(Dare)
    private daresRepository: Repository<Dare>,
    @InjectRepository(Device)
    private devicesRepository: Repository<Device>,
  ) {}

  async create(createDareDto: CreateDareDto, deviceId: string): Promise<Dare> {
    // Get device to check role
    const device = await this.devicesRepository.findOne({
      where: { id: deviceId },
    });

    if (!device) {
      throw new NotFoundException('Device not found');
    }

    // Check session limits
    const activeDares = await this.daresRepository.count({
      where: {
        sessionId: createDareDto.sessionId,
        state: DareState.ACTIVE,
      },
    });

    if (activeDares >= 20) {
      throw new BadRequestException('Maximum 20 active dares allowed');
    }

    const proposedDares = await this.daresRepository.count({
      where: {
        sessionId: createDareDto.sessionId,
        state: DareState.PROPOSED,
      },
    });

    if (proposedDares >= 5) {
      throw new BadRequestException('Maximum 5 proposed dares allowed');
    }

    // Set initial state based on role
    let initialState: DareState;
    let proposerDeviceId: string | undefined = undefined;

    if (device.role === DeviceRole.DOER) {
      initialState = DareState.PROPOSED;
      proposerDeviceId = deviceId;
    } else {
      initialState = DareState.ACTIVE;
    }

    const dare = this.daresRepository.create({
      ...createDareDto,
      state: initialState,
      proposerDeviceId,
    });

    return await this.daresRepository.save(dare);
  }

  async findBySession(sessionId: string, state?: DareState): Promise<Dare[]> {
    const where: any = { sessionId };
    if (state) {
      where.state = state;
    }

    return await this.daresRepository.find({
      where,
      order: { createdAt: 'DESC' },
    });
  }

  async findOne(id: string): Promise<Dare> {
    const dare = await this.daresRepository.findOne({ where: { id } });
    if (!dare) {
      throw new NotFoundException('Dare not found');
    }
    return dare;
  }

  async update(
    id: string,
    updateDareDto: UpdateDareDto,
    deviceId: string,
  ): Promise<Dare> {
    const dare = await this.findOne(id);
    const device = await this.devicesRepository.findOne({
      where: { id: deviceId },
    });

    if (!device) {
      throw new NotFoundException('Device not found');
    }

    // Validate state transitions
    if (updateDareDto.state) {
      this.validateStateTransition(
        dare.state,
        updateDareDto.state,
        device.role,
      );
    }

    // Only allow certain roles to edit certain fields
    if (device.role === DeviceRole.DOER) {
      // Doers can only mark as completed or edit their proposed dares
      if (updateDareDto.state && updateDareDto.state !== DareState.COMPLETED) {
        if (
          dare.state !== DareState.PROPOSED ||
          dare.proposerDeviceId !== deviceId
        ) {
          throw new ForbiddenException('Cannot modify this dare');
        }
      }
    }

    Object.assign(dare, updateDareDto);
    return await this.daresRepository.save(dare);
  }

  async remove(id: string, deviceId: string): Promise<void> {
    const dare = await this.findOne(id);
    const device = await this.devicesRepository.findOne({
      where: { id: deviceId },
    });

    if (!device) {
      throw new NotFoundException('Device not found');
    }

    // Only allow deletion of proposed dares by their proposer or any dare by darer
    if (device.role === DeviceRole.DOER) {
      if (
        dare.state !== DareState.PROPOSED ||
        dare.proposerDeviceId !== deviceId
      ) {
        throw new ForbiddenException('Cannot delete this dare');
      }
    }

    await this.daresRepository.remove(dare);
  }

  private validateStateTransition(
    currentState: DareState,
    newState: DareState,
    deviceRole: DeviceRole,
  ) {
    const validTransitions: Record<DareState, DareState[]> = {
      [DareState.PROPOSED]: [DareState.ACTIVE, DareState.REJECTED],
      [DareState.ACTIVE]: [DareState.COMPLETED, DareState.REJECTED],
      [DareState.COMPLETED]: [],
      [DareState.REJECTED]: [],
    };

    if (!validTransitions[currentState]?.includes(newState)) {
      throw new BadRequestException(
        `Invalid state transition from ${currentState} to ${newState}`,
      );
    }

    // Role-based transition restrictions
    if (deviceRole === DeviceRole.DOER) {
      if (newState === DareState.ACTIVE || newState === DareState.REJECTED) {
        throw new ForbiddenException('Only Darer can approve/reject dares');
      }
    }
  }
}
