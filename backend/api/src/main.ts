import { NestFactory } from '@nestjs/core';
import { ValidationPipe } from '@nestjs/common';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { AppModule } from './app.module';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);

  // Enable validation pipes for DTO validation
  app.useGlobalPipes(
    new ValidationPipe({
      whitelist: true,
      forbidNonWhitelisted: true,
      transform: true,
    }),
  );

  // Setup Swagger/OpenAPI documentation
  const config = new DocumentBuilder()
    .setTitle('Dare App API')
    .setDescription('API for the Dare mobile application')
    .setVersion('1.0')
    .addTag('dares')
    .addTag('prizes')
    .addTag('points')
    .addTag('sessions')
    .addTag('notifications')
    .build();

  const document = SwaggerModule.createDocument(app, config);
  SwaggerModule.setup('api/docs', app, document);

  // Also serve the raw OpenAPI JSON for contract testing
  app.getHttpAdapter().get('/api/openapi.json', (req, res) => {
    res.json(document);
  });

  await app.listen(process.env.PORT ?? 3000);
  console.log(`Application is running on port ${process.env.PORT ?? 3000}`);
  console.log(
    `Swagger docs available at: http://localhost:${
      process.env.PORT ?? 3000
    }/api/docs`,
  );
  console.log(
    `OpenAPI JSON available at: http://localhost:${
      process.env.PORT ?? 3000
    }/api/openapi.json`,
  );
}
bootstrap();
