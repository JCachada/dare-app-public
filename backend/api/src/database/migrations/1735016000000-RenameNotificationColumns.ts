import { MigrationInterface, QueryRunner } from 'typeorm';

export class RenameNotificationColumns1735016000000
  implements MigrationInterface
{
  public async up(queryRunner: QueryRunner): Promise<void> {
    // First, drop the unique constraint on notification_preferences
    await queryRunner.query(
      'ALTER TABLE notification_preferences DROP CONSTRAINT IF EXISTS unique_device_event_type',
    );

    // Rename columns in notifications table from snake_case to camelCase
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN session_id TO "sessionId"',
    );
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN event_type TO "eventType"',
    );
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN read_by_device_id TO "readByDeviceId"',
    );
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN target_device_id TO "targetDeviceId"',
    );
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN created_at TO "createdAt"',
    );

    // Rename columns in notification_preferences table
    await queryRunner.query(
      'ALTER TABLE notification_preferences RENAME COLUMN device_id TO "deviceId"',
    );
    await queryRunner.query(
      'ALTER TABLE notification_preferences RENAME COLUMN event_type TO "eventType"',
    );
    await queryRunner.query(
      'ALTER TABLE notification_preferences RENAME COLUMN push_enabled TO "pushEnabled"',
    );

    // Recreate the unique constraint with the new column names
    await queryRunner.query(
      'ALTER TABLE notification_preferences ADD CONSTRAINT unique_device_event_type UNIQUE ("deviceId", "eventType")',
    );
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Drop the constraint first
    await queryRunner.query(
      'ALTER TABLE notification_preferences DROP CONSTRAINT IF EXISTS unique_device_event_type',
    );

    // Revert notifications table columns back to snake_case
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN "sessionId" TO session_id',
    );
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN "eventType" TO event_type',
    );
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN "readByDeviceId" TO read_by_device_id',
    );
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN "targetDeviceId" TO target_device_id',
    );
    await queryRunner.query(
      'ALTER TABLE notifications RENAME COLUMN "createdAt" TO created_at',
    );

    // Revert notification_preferences table columns
    await queryRunner.query(
      'ALTER TABLE notification_preferences RENAME COLUMN "deviceId" TO device_id',
    );
    await queryRunner.query(
      'ALTER TABLE notification_preferences RENAME COLUMN "eventType" TO event_type',
    );
    await queryRunner.query(
      'ALTER TABLE notification_preferences RENAME COLUMN "pushEnabled" TO push_enabled',
    );

    // Recreate the original constraint
    await queryRunner.query(
      'ALTER TABLE notification_preferences ADD CONSTRAINT unique_device_event_type UNIQUE (device_id, event_type)',
    );
  }
}
