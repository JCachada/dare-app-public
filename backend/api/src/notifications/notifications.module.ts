import { Module, forwardRef } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { NotificationsController } from './notifications.controller';
import { NotificationsService } from './notifications.service';
import { Notification } from '../entities/notification.entity';
import { NotificationPreference } from '../entities/notification-preference.entity';
import { Device } from '../entities/device.entity';
import { AppWebSocketGateway } from '../websocket/websocket.gateway';

@Module({
  imports: [
    TypeOrmModule.forFeature([Notification, NotificationPreference, Device]),
  ],
  controllers: [NotificationsController],
  providers: [NotificationsService, AppWebSocketGateway],
  exports: [NotificationsService, AppWebSocketGateway],
})
export class NotificationsModule {}
