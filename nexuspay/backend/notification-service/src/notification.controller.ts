import { Controller, Get, Post, Body, UseGuards, Req, HttpCode, HttpStatus } from '@nestjs/common';
import { NotificationService } from './notification.service';
import { JwtAuthGuard } from './jwt.guard';

@Controller('v1/notifications')
export class NotificationController {
  constructor(private readonly notificationService: NotificationService) {}

  @Get('preferences')
  @UseGuards(JwtAuthGuard)
  async getPreferences(@Req() req: any) {
    const userId = req.user.sub;
    return {
      status: 'success',
      preferences: this.notificationService.getPreferences(userId),
    };
  }

  @Post('preferences')
  @UseGuards(JwtAuthGuard)
  @HttpCode(HttpStatus.OK)
  async updatePreferences(
    @Req() req: any,
    @Body() body: { push_enabled?: boolean; email_enabled?: boolean; transaction_alert?: boolean }
  ) {
    const userId = req.user.sub;
    const updated = this.notificationService.updatePreferences(userId, body);
    return {
      status: 'success',
      message: 'Preferensi notifikasi berhasil diperbarui',
      preferences: updated,
    };
  }

  @Post('push')
  @HttpCode(HttpStatus.OK)
  async sendPushNotification(
    @Body() body: { user_id: string; title: string; message: string; metadata?: Record<string, any> }
  ) {
    return this.notificationService.sendPushNotification(body.user_id, body.title, body.message, body.metadata);
  }

  @Get()
  @UseGuards(JwtAuthGuard)
  async getNotifications(@Req() req: any) {
    const userId = req.user.sub;
    return {
      status: 'success',
      notifications: this.notificationService.getNotifications(userId),
    };
  }
}
