import { Module } from '@nestjs/common';
import { APP_FILTER } from '@nestjs/core';
import { TypeOrmModule } from '@nestjs/typeorm';
import { AppController } from './app.controller';
import { AppService } from './app.service';
import { HealthController } from './health/health.controller';
import { SessionsModule } from './sessions/sessions.module';
import { DaresModule } from './dares/dares.module';
import { PrizesModule } from './prizes/prizes.module';
import { PointsModule } from './points/points.module';
import { NotificationsModule } from './notifications/notifications.module';
import { Session } from './entities/session.entity';
import { Device } from './entities/device.entity';
import { Dare } from './entities/dare.entity';
import { Prize } from './entities/prize.entity';
import { Points } from './entities/points.entity';
import { AuditLog } from './entities/audit-log.entity';
import { Notification } from './entities/notification.entity';
import { NotificationPreference } from './entities/notification-preference.entity';
import { GlobalExceptionFilter } from './common/filters/global-exception.filter';

@Module({
  imports: [
    TypeOrmModule.forRoot({
      type: 'postgres',
      host: process.env.DB_HOST || 'localhost',
      port: parseInt(process.env.DB_PORT || '5432'),
      username: process.env.DB_USERNAME || 'postgres',
      password: process.env.DB_PASSWORD || 'postgres',
      database: process.env.DB_NAME || 'dare_app',
      entities: [
        Session,
        Device,
        Dare,
        Prize,
        Points,
        AuditLog,
        Notification,
        NotificationPreference,
      ],
      synchronize: process.env.NODE_ENV !== 'production',
      logging: process.env.NODE_ENV === 'development',
    }),
    SessionsModule,
    DaresModule,
    PrizesModule,
    PointsModule,
    NotificationsModule,
  ],
  controllers: [AppController, HealthController],
  providers: [
    AppService,
    {
      provide: APP_FILTER,
      useClass: GlobalExceptionFilter,
    },
  ],
})
export class AppModule {}
