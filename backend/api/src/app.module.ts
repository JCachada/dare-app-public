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
import { DareAttempt } from './entities/dare-attempt.entity';
import { Prize } from './entities/prize.entity';
import { Points } from './entities/points.entity';
import { AuditLog } from './entities/audit-log.entity';
import { Notification } from './entities/notification.entity';
import { NotificationPreference } from './entities/notification-preference.entity';
import { GlobalExceptionFilter } from './common/filters/global-exception.filter';
import { CreateSessionAndDevice1734994800000 } from './database/migrations/1734994800000-CreateSessionAndDevice';
import { CreateNotifications1734996000000 } from './database/migrations/1734996000000-CreateNotifications';
import { CreateDares1734998000000 } from './database/migrations/1734998000000-CreateDares';
import { CreatePrizes1735000000000 } from './database/migrations/1735000000000-CreatePrizes';
import { FixPrizeStateEnum1735002000000 } from './database/migrations/1735002000000-FixPrizeStateEnum';
import { AddMissingColumnsOnly1735008000000 } from './database/migrations/1735008000000-AddMissingColumnsOnly';
import { CreatePointsTable1735010000000 } from './database/migrations/1735010000000-CreatePointsTable';
import { RenameNotificationColumns1735016000000 } from './database/migrations/1735016000000-RenameNotificationColumns';
import { CreateAuditLogTable1735020000000 } from './database/migrations/1735020000000-CreateAuditLogTable';
import { AddRepeatableDareSupport1754870464000 } from './database/migrations/1754870464000-AddRepeatableDareSupport';
import { AddInReviewDareState1754870465000 } from './database/migrations/1754870465000-AddInReviewDareState';
import { RemoveUnusedSessionFriendlyNames1754870466000 } from './database/migrations/1754870466000-RemoveUnusedSessionFriendlyNames';
import { RemoveSessionRoleUniqueConstraint1754870467000 } from './database/migrations/1754870467000-RemoveSessionRoleUniqueConstraint';

const migrations = [
  CreateSessionAndDevice1734994800000,
  CreateNotifications1734996000000,
  CreateDares1734998000000,
  CreatePrizes1735000000000,
  FixPrizeStateEnum1735002000000,
  AddMissingColumnsOnly1735008000000,
  CreatePointsTable1735010000000,
  RenameNotificationColumns1735016000000,
  CreateAuditLogTable1735020000000,
  AddRepeatableDareSupport1754870464000,
  AddInReviewDareState1754870465000,
  RemoveUnusedSessionFriendlyNames1754870466000,
  RemoveSessionRoleUniqueConstraint1754870467000,
];

console.log('TypeORM migrations configuration:');
console.log('Number of migrations:', migrations.length);
migrations.forEach((migration, index) => {
  console.log(`${index + 1}. ${migration.name} (${typeof migration})`);
});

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
        DareAttempt,
        Prize,
        Points,
        AuditLog,
        Notification,
        NotificationPreference,
      ],
      migrations: migrations,
      migrationsRun: true, // Automatically run migrations on startup
      synchronize: false, // Use migrations instead of synchronize
      logging: ['query', 'error', 'schema', 'warn', 'info', 'log', 'migration'],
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
