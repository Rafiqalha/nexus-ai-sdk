import { Injectable } from '@nestjs/common';

export interface NotificationPreference {
  user_id: string;
  push_enabled: boolean;
  email_enabled: boolean;
  transaction_alert: boolean;
}

export interface PushNotificationRecord {
  id: string;
  user_id: string;
  title: string;
  message: string;
  metadata?: Record<string, any>;
  fcm_token_mock: string;
  status: 'DELIVERED' | 'FAILED';
  created_at: string;
}

@Injectable()
export class NotificationService {
  private readonly preferencesStore = new Map<string, NotificationPreference>();
  private readonly notificationsStore: PushNotificationRecord[] = [];

  getPreferences(userId: string): NotificationPreference {
    let pref = this.preferencesStore.get(userId);
    if (!pref) {
      pref = {
        user_id: userId,
        push_enabled: true,
        email_enabled: false,
        transaction_alert: true,
      };
      this.preferencesStore.set(userId, pref);
    }
    return pref;
  }

  updatePreferences(userId: string, updates: Partial<NotificationPreference>): NotificationPreference {
    const current = this.getPreferences(userId);
    const updated = { ...current, ...updates, user_id: userId };
    this.preferencesStore.set(userId, updated);
    return updated;
  }

  sendPushNotification(userId: string, title: string, message: string, metadata?: Record<string, any>) {
    const pref = this.getPreferences(userId);

    // If push notifications disabled by user, skip sending
    if (!pref.push_enabled) {
      return {
        status: 'SKIPPED',
        message: 'Pengguna menonaktifkan notifikasi push',
      };
    }

    const mockFcmToken = `fcm_mock_${userId}_${Date.now()}`;
    const record: PushNotificationRecord = {
      id: `notif_${Date.now()}_${Math.floor(1000 + Math.random() * 9000)}`,
      user_id: userId,
      title,
      message,
      metadata,
      fcm_token_mock: mockFcmToken,
      status: 'DELIVERED',
      created_at: new Date().toISOString(),
    };

    this.notificationsStore.unshift(record);

    console.log(`[FCM Mock Push Sent] User: ${userId} | Title: "${title}" | Message: "${message}" | Token: ${mockFcmToken}`);

    return {
      status: 'SUCCESS',
      notification: record,
    };
  }

  getNotifications(userId: string): PushNotificationRecord[] {
    return this.notificationsStore.filter((n) => n.user_id === userId);
  }
}
