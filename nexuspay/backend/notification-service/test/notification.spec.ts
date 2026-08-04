import { Test, TestingModule } from '@nestjs/testing';
import { NotificationService } from '../src/notification.service';

describe('NotificationService Unit Tests', () => {
  let notificationService: NotificationService;

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      providers: [NotificationService],
    }).compile();

    notificationService = module.get<NotificationService>(NotificationService);
  });

  it('should return default user preferences', () => {
    const prefs = notificationService.getPreferences('usr_test_1');
    expect(prefs).toBeDefined();
    expect(prefs.user_id).toBe('usr_test_1');
    expect(prefs.push_enabled).toBe(true);
    expect(prefs.transaction_alert).toBe(true);
  });

  it('should update user preferences correctly', () => {
    const updated = notificationService.updatePreferences('usr_test_1', { push_enabled: false });
    expect(updated.push_enabled).toBe(false);
    expect(updated.transaction_alert).toBe(true);
  });

  it('should send FCM mock push notification when push is enabled', () => {
    const res = notificationService.sendPushNotification('usr_test_1', 'Test Title', 'Test Message');
    expect(res.status).toBe('SUCCESS');
    expect(res.notification).toBeDefined();
    expect(res.notification?.fcm_token_mock).toContain('fcm_mock_usr_test_1');

    const history = notificationService.getNotifications('usr_test_1');
    expect(history.length).toBeGreaterThan(0);
    expect(history[0].title).toBe('Test Title');
  });

  it('should skip push notification when push_enabled is false', () => {
    notificationService.updatePreferences('usr_test_2', { push_enabled: false });
    const res = notificationService.sendPushNotification('usr_test_2', 'Test Title', 'Test Message');
    expect(res.status).toBe('SKIPPED');
  });
});
