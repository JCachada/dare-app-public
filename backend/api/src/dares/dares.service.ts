// ABOUTME: Service for managing dare lifecycle and state transitions
// ABOUTME: Enforces business rules for dare creation, approval, and completion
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
import { Dare, DareState } from '../entities/dare.entity';
import { DareAttempt, DareAttemptState } from '../entities/dare-attempt.entity';
import { Device, DeviceRole } from '../entities/device.entity';
import { CreateDareDto } from './dto/create-dare.dto';
import { UpdateDareDto } from './dto/update-dare.dto';
import { CreateDareAttemptDto } from './dto/create-dare-attempt.dto';
import { ReviewDareAttemptDto } from './dto/review-dare-attempt.dto';
import { NotificationsService } from '../notifications/notifications.service';
import { PointsService } from '../points/points.service';

@Injectable()
export class DaresService {
  constructor(
    @InjectRepository(Dare)
    private daresRepository: Repository<Dare>,
    @InjectRepository(DareAttempt)
    private dareAttemptsRepository: Repository<DareAttempt>,
    @InjectRepository(Device)
    private devicesRepository: Repository<Device>,
    @Inject(forwardRef(() => NotificationsService))
    private notificationsService: NotificationsService,
    @Inject(forwardRef(() => PointsService))
    private pointsService: PointsService,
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

    const savedDare = await this.daresRepository.save(dare);

    // Create notification for cross-role action
    if (device.role === DeviceRole.DOER) {
      await this.notificationsService.createNotificationForCrossRoleAction(
        savedDare.sessionId,
        deviceId,
        'dare.proposed',
        `New dare proposed: ${savedDare.title}`,
      );
    }

    return savedDare;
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

    // Handle repeatable dares differently - they shouldn't be marked as completed directly
    if (updateDareDto.state === DareState.COMPLETED && dare.isRepeatable) {
      throw new BadRequestException(
        'Repeatable dares cannot be marked as completed directly. Submit an attempt instead.',
      );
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
      // Doers can only mark as in review (submit for approval) or edit their proposed dares
      if (updateDareDto.state && updateDareDto.state !== DareState.IN_REVIEW) {
        if (
          dare.state !== DareState.PROPOSED ||
          dare.proposerDeviceId !== deviceId
        ) {
          throw new ForbiddenException('Cannot modify this dare');
        }
      }
    }

    const previousState = dare.state;
    Object.assign(dare, updateDareDto);
    const updatedDare = await this.daresRepository.save(dare);

    // Create notifications for state changes
    if (updateDareDto.state && updateDareDto.state !== previousState) {
      let message = '';
      let eventType = '';

      switch (updateDareDto.state) {
        case DareState.ACTIVE:
          message = `Dare approved: ${updatedDare.title}`;
          eventType = 'dare.approved';
          break;
        case DareState.REJECTED:
          message = `Dare rejected: ${updatedDare.title}`;
          eventType = 'dare.rejected';
          break;
        case DareState.IN_REVIEW:
          message = `Dare submitted for review: ${updatedDare.title}`;
          eventType = 'dare.submitted';
          break;
        case DareState.COMPLETED:
          message = `Dare completed: ${updatedDare.title}`;
          eventType = 'dare.completed';
          break;
      }

      if (message) {
        await this.notificationsService.createNotificationForCrossRoleAction(
          updatedDare.sessionId,
          deviceId,
          eventType,
          message,
        );
      }
    }

    return updatedDare;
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
      [DareState.ACTIVE]: [DareState.IN_REVIEW, DareState.REJECTED],
      [DareState.IN_REVIEW]: [DareState.COMPLETED, DareState.REJECTED],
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
      if (newState === DareState.COMPLETED) {
        throw new ForbiddenException('Only Darer can mark dares as completed');
      }
    }
  }

  async createAttempt(
    createAttemptDto: CreateDareAttemptDto,
    deviceId: string,
  ): Promise<DareAttempt> {
    // Get device to check role
    const device = await this.devicesRepository.findOne({
      where: { id: deviceId },
    });

    if (!device) {
      throw new NotFoundException('Device not found');
    }

    if (device.role !== DeviceRole.DOER) {
      throw new ForbiddenException('Only Dare Doers can submit attempts');
    }

    // Get the dare and validate
    const dare = await this.findOne(createAttemptDto.dareId);

    if (!dare.isRepeatable) {
      throw new BadRequestException('This dare is not repeatable');
    }

    if (dare.state !== DareState.ACTIVE) {
      throw new BadRequestException(
        'Can only submit attempts for active dares',
      );
    }

    if (dare.sessionId !== device.sessionId) {
      throw new ForbiddenException(
        'Cannot submit attempt for dare from different session',
      );
    }

    const attempt = this.dareAttemptsRepository.create({
      dareId: dare.id,
      sessionId: dare.sessionId,
      deviceId,
      submissionNotes: createAttemptDto.submissionNotes,
      state: DareAttemptState.PENDING,
    });

    const savedAttempt = await this.dareAttemptsRepository.save(attempt);

    // Create notification for darer
    await this.notificationsService.createNotificationForCrossRoleAction(
      dare.sessionId,
      deviceId,
      'dare.attempt.submitted',
      `New attempt submitted for: ${dare.title}`,
    );

    return savedAttempt;
  }

  async reviewAttempt(
    attemptId: string,
    reviewDto: ReviewDareAttemptDto,
    deviceId: string,
  ): Promise<DareAttempt> {
    // Get device to check role
    const device = await this.devicesRepository.findOne({
      where: { id: deviceId },
    });

    if (!device) {
      throw new NotFoundException('Device not found');
    }

    if (device.role !== DeviceRole.DARER) {
      throw new ForbiddenException('Only Darers can review attempts');
    }

    // Get the attempt
    const attempt = await this.dareAttemptsRepository.findOne({
      where: { id: attemptId },
      relations: ['dare'],
    });

    if (!attempt) {
      throw new NotFoundException('Dare attempt not found');
    }

    if (attempt.sessionId !== device.sessionId) {
      throw new ForbiddenException(
        'Cannot review attempt from different session',
      );
    }

    if (attempt.state !== DareAttemptState.PENDING) {
      throw new BadRequestException('Attempt has already been reviewed');
    }

    // Update attempt
    attempt.state = reviewDto.state;
    attempt.reviewNotes = reviewDto.reviewNotes || null;
    const updatedAttempt = await this.dareAttemptsRepository.save(attempt);

    // Award points if approved
    if (reviewDto.state === DareAttemptState.APPROVED) {
      await this.pointsService.awardPointsForAttempt(attempt.id);
    }

    // Create notification
    const isApproved = reviewDto.state === DareAttemptState.APPROVED;
    const eventType = isApproved
      ? 'dare.attempt.approved'
      : 'dare.attempt.rejected';
    const message = `Attempt ${isApproved ? 'approved' : 'rejected'} for: ${
      attempt.dare.title
    }`;

    await this.notificationsService.createNotificationForCrossRoleAction(
      attempt.sessionId,
      deviceId,
      eventType,
      message,
    );

    return updatedAttempt;
  }

  async findAttemptsBySession(
    sessionId: string,
    state?: DareAttemptState,
  ): Promise<DareAttempt[]> {
    const where: any = { sessionId };
    if (state) {
      where.state = state;
    }

    return await this.dareAttemptsRepository.find({
      where,
      relations: ['dare'],
      order: { createdAt: 'DESC' },
    });
  }

  async findAttemptsByDare(dareId: string): Promise<DareAttempt[]> {
    return await this.dareAttemptsRepository.find({
      where: { dareId },
      order: { createdAt: 'DESC' },
    });
  }
}
