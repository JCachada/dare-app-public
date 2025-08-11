import {
  MigrationInterface,
  QueryRunner,
  Table,
  TableForeignKey,
} from 'typeorm';

export class CreateNotifications1734996000000 implements MigrationInterface {
  public async up(queryRunner: QueryRunner): Promise<void> {
    // Check if notifications table exists before creating
    const notificationsExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.tables WHERE table_name = 'notifications'
    `);

    if (notificationsExists.length === 0) {
      await queryRunner.query(`
        CREATE TABLE "notifications" (
          "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
          "sessionId" uuid NOT NULL,
          "message" character varying NOT NULL,
          "eventType" character varying(50) NOT NULL,
          "readByDeviceId" uuid,
          "targetDeviceId" uuid NOT NULL,
          "createdAt" TIMESTAMP NOT NULL DEFAULT now(),
          CONSTRAINT "PK_notifications" PRIMARY KEY ("id")
        )
      `);
    }

    // Check if notification_preferences table exists before creating
    const notificationPreferencesExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.tables WHERE table_name = 'notification_preferences'
    `);

    if (notificationPreferencesExists.length === 0) {
      await queryRunner.query(`
        CREATE TABLE "notification_preferences" (
          "id" uuid NOT NULL DEFAULT uuid_generate_v4(),
          "deviceId" uuid NOT NULL,
          "eventType" character varying(50) NOT NULL,
          "pushEnabled" boolean NOT NULL DEFAULT true,
          CONSTRAINT "PK_notification_preferences" PRIMARY KEY ("id")
        )
      `);
    }

    // Add foreign key constraints with existence checks
    const sessionFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_notifications_sessions'
    `);

    if (sessionFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "notifications"
        ADD CONSTRAINT "FK_notifications_sessions"
        FOREIGN KEY ("sessionId") REFERENCES "sessions"("id") ON DELETE CASCADE
      `);
    }

    const readDeviceFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_notifications_read_device'
    `);

    if (readDeviceFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "notifications"
        ADD CONSTRAINT "FK_notifications_read_device"
        FOREIGN KEY ("readByDeviceId") REFERENCES "devices"("id") ON DELETE SET NULL
      `);
    }

    const targetDeviceFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_notifications_target_device'
    `);

    if (targetDeviceFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "notifications"
        ADD CONSTRAINT "FK_notifications_target_device"
        FOREIGN KEY ("targetDeviceId") REFERENCES "devices"("id") ON DELETE CASCADE
      `);
    }

    const prefDeviceFkExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'FK_notification_preferences_device'
    `);

    if (prefDeviceFkExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "notification_preferences"
        ADD CONSTRAINT "FK_notification_preferences_device"
        FOREIGN KEY ("deviceId") REFERENCES "devices"("id") ON DELETE CASCADE
      `);
    }

    // Add unique constraint for notification preferences
    const uniqueConstraintExists = await queryRunner.query(`
      SELECT 1 FROM information_schema.table_constraints
      WHERE constraint_name = 'unique_device_event_type'
    `);

    if (uniqueConstraintExists.length === 0) {
      await queryRunner.query(`
        ALTER TABLE "notification_preferences"
        ADD CONSTRAINT "unique_device_event_type" UNIQUE ("deviceId", "eventType")
      `);
    }
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    await queryRunner.dropTable('notification_preferences');
    await queryRunner.dropTable('notifications');
  }
}
