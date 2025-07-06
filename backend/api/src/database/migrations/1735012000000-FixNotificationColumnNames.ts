import { MigrationInterface, QueryRunner } from 'typeorm';

export class FixNotificationColumnNames1735012000000
  implements MigrationInterface
{
  public async up(queryRunner: QueryRunner): Promise<void> {
    // Rename snake_case columns to camelCase to match TypeORM entity expectations
    // This ensures JSON serialization uses camelCase field names that the mobile app expects

    // Rename columns in notifications table
    await queryRunner.renameColumn('notifications', 'session_id', 'sessionId');
    await queryRunner.renameColumn('notifications', 'event_type', 'eventType');
    await queryRunner.renameColumn(
      'notifications',
      'read_by_device_id',
      'readByDeviceId',
    );
    await queryRunner.renameColumn(
      'notifications',
      'target_device_id',
      'targetDeviceId',
    );
    await queryRunner.renameColumn('notifications', 'created_at', 'createdAt');

    // Rename columns in notification_preferences table
    await queryRunner.renameColumn(
      'notification_preferences',
      'device_id',
      'deviceId',
    );
    await queryRunner.renameColumn(
      'notification_preferences',
      'event_type',
      'eventType',
    );
    await queryRunner.renameColumn(
      'notification_preferences',
      'push_enabled',
      'pushEnabled',
    );

    // Update the unique constraint name after column rename
    await queryRunner.query(
      'ALTER TABLE notification_preferences DROP CONSTRAINT IF EXISTS unique_device_event_type',
    );
    await queryRunner.query(
      'ALTER TABLE notification_preferences ADD CONSTRAINT unique_device_event_type UNIQUE (deviceId, eventType)',
    );
  }

  public async down(queryRunner: QueryRunner): Promise<void> {
    // Revert back to snake_case column names

    // Revert notifications table
    await queryRunner.renameColumn('notifications', 'sessionId', 'session_id');
    await queryRunner.renameColumn('notifications', 'eventType', 'event_type');
    await queryRunner.renameColumn(
      'notifications',
      'readByDeviceId',
      'read_by_device_id',
    );
    await queryRunner.renameColumn(
      'notifications',
      'targetDeviceId',
      'target_device_id',
    );
    await queryRunner.renameColumn('notifications', 'createdAt', 'created_at');

    // Revert notification_preferences table
    await queryRunner.renameColumn(
      'notification_preferences',
      'deviceId',
      'device_id',
    );
    await queryRunner.renameColumn(
      'notification_preferences',
      'eventType',
      'event_type',
    );
    await queryRunner.renameColumn(
      'notification_preferences',
      'pushEnabled',
      'push_enabled',
    );

    // Restore original constraint
    await queryRunner.query(
      'ALTER TABLE notification_preferences DROP CONSTRAINT IF EXISTS unique_device_event_type',
    );
    await queryRunner.query(
      'ALTER TABLE notification_preferences ADD CONSTRAINT unique_device_event_type UNIQUE (device_id, event_type)',
    );
  }
}
