import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { AppController } from './app.controller';
import { AppService } from './app.service';
import { HealthController } from './health/health.controller';
import { SessionsModule } from './sessions/sessions.module';
import { DaresModule } from './dares/dares.module';
import { PrizesModule } from './prizes/prizes.module';
import { Session } from './entities/session.entity';
import { Device } from './entities/device.entity';
import { Dare } from './entities/dare.entity';
import { Prize } from './entities/prize.entity';

@Module({
  imports: [
    TypeOrmModule.forRoot({
      type: 'postgres',
      host: process.env.DB_HOST || 'localhost',
      port: parseInt(process.env.DB_PORT || '5432'),
      username: process.env.DB_USERNAME || 'postgres',
      password: process.env.DB_PASSWORD || 'postgres',
      database: process.env.DB_NAME || 'dare_app',
      entities: [Session, Device, Dare, Prize],
      synchronize: process.env.NODE_ENV !== 'production',
      logging: process.env.NODE_ENV === 'development',
    }),
    SessionsModule,
    DaresModule,
    PrizesModule,
  ],
  controllers: [AppController, HealthController],
  providers: [AppService],
})
export class AppModule {}
