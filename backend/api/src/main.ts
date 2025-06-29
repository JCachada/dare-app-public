import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module';
import { AppDataSource } from './database/data-source';

async function bootstrap() {
  try {
    // Initialize database connection and run migrations safely
    if (!AppDataSource.isInitialized) {
      console.log('Initializing database connection...');
      await AppDataSource.initialize();
      console.log('Database connected successfully');

      // Run migrations - TypeORM automatically skips already-run migrations
      console.log('Running database migrations...');
      const migrations = await AppDataSource.runMigrations();

      if (migrations.length === 0) {
        console.log('No new migrations to run - database is up to date');
      } else {
        console.log(`Successfully ran ${migrations.length} migration(s):`);
        migrations.forEach((migration) => console.log(`  - ${migration.name}`));
      }
    }
  } catch (error) {
    console.error('Database initialization failed:', error);
    // Don't exit - let NestJS handle database connections through TypeORM module
    console.log('Continuing with application startup...');
  }

  const app = await NestFactory.create(AppModule);
  await app.listen(process.env.PORT ?? 3000);
  console.log(`Application is running on port ${process.env.PORT ?? 3000}`);
}
bootstrap();
