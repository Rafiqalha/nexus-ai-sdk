import { Injectable, BadRequestException, UnauthorizedException, NotFoundException } from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import * as crypto from 'crypto';
import { RequestOtpDto } from './dto/request-otp.dto';
import { VerifyOtpDto } from './dto/verify-otp.dto';
import { RegisterDraftDto } from './dto/register-draft.dto';

export interface OtpRecord {
  phone_number: string;
  otp: string;
  expires_at: number; // timestamp ms
}

export interface UserEntity {
  id: string;
  phone_number: string;
  full_name?: string;
  nik_hash?: string;
  pin_hash?: string;
  date_of_birth?: string;
  status: 'PENDING' | 'VERIFIED' | 'BLOCKED';
  created_at: string;
  updated_at: string;
}

@Injectable()
export class AuthService {
  private readonly otpStore = new Map<string, OtpRecord>();
  private readonly userStore = new Map<string, UserEntity>(); // key: id or phone_number

  constructor(private readonly jwtService: JwtService) {}

  public normalizePhoneNumber(phone: string): string {
    let clean = phone.trim();
    if (clean.startsWith('0')) {
      clean = '+62' + clean.substring(1);
    } else if (clean.startsWith('62')) {
      clean = '+' + clean;
    }
    return clean;
  }

  public hashNik(nik: string): string {
    return crypto.createHash('sha256').update(nik).digest('hex');
  }

  async requestOtp(dto: RequestOtpDto) {
    const phone = this.normalizePhoneNumber(dto.phone_number);
    
    // Dynamic OTP generation (not static / hardcoded)
    const otp = Math.floor(100000 + Math.random() * 900000).toString();
    const expiresAt = Date.now() + 5 * 60 * 1000; // 5 minutes

    this.otpStore.set(phone, {
      phone_number: phone,
      otp: otp,
      expires_at: expiresAt,
    });

    return {
      status: 'success',
      message: 'OTP berhasil dikirim ke nomor HP',
      phone_number: phone,
      mock_otp: otp, // Returned for dev / testing mode
      expires_in_seconds: 300,
    };
  }

  async verifyOtp(dto: VerifyOtpDto) {
    const phone = this.normalizePhoneNumber(dto.phone_number);
    const record = this.otpStore.get(phone);

    if (!record) {
      throw new BadRequestException('Kode OTP tidak ditemukan. Silakan minta OTP baru.');
    }

    if (Date.now() > record.expires_at) {
      this.otpStore.delete(phone);
      throw new BadRequestException('Kode OTP sudah kadaluarsa. Silakan minta OTP baru.');
    }

    if (record.otp !== dto.otp) {
      throw new BadRequestException('Kode OTP tidak sesuai');
    }

    // Invalidate OTP after success
    this.otpStore.delete(phone);

    // Find or create user
    let user = Array.from(this.userStore.values()).find((u) => u.phone_number === phone);
    let isNewUser = false;

    if (!user) {
      isNewUser = true;
      const userId = 'usr_' + crypto.randomBytes(8).toString('hex');
      const now = new Date().toISOString();
      user = {
        id: userId,
        phone_number: phone,
        status: 'PENDING',
        created_at: now,
        updated_at: now,
      };
      this.userStore.set(userId, user);
    }

    const payload = { sub: user.id, phone_number: user.phone_number };
    const accessToken = this.jwtService.sign(payload);

    return {
      access_token: accessToken,
      token_type: 'Bearer',
      expires_in: 86400,
      is_new_user: isNewUser,
      user: {
        id: user.id,
        phone_number: user.phone_number,
        full_name: user.full_name || null,
        status: user.status,
      },
    };
  }

  async registerDraft(userId: string, dto: RegisterDraftDto) {
    const user = this.userStore.get(userId);

    if (!user) {
      throw new NotFoundException('Pengguna tidak ditemukan. Silakan verifikasi OTP terlebih dahulu.');
    }

    const nikHash = this.hashNik(dto.nik);
    const now = new Date().toISOString();

    user.full_name = dto.full_name;
    user.nik_hash = nikHash;
    user.date_of_birth = dto.date_of_birth;
    user.status = 'PENDING'; // Draft registration state (belum aktif)
    user.updated_at = now;

    this.userStore.set(userId, user);

    return {
      status: 'success',
      message: 'Draft registrasi berhasil disimpan (belum aktif)',
      user: {
        id: user.id,
        phone_number: user.phone_number,
        full_name: user.full_name,
        date_of_birth: user.date_of_birth,
        status: user.status,
        created_at: user.created_at,
      },
    };
  }

  async getUserById(userId: string): Promise<UserEntity | undefined> {
    return this.userStore.get(userId);
  }

  public hashPin(pin: string): string {
    return crypto.createHash('sha256').update(pin).digest('hex');
  }

  async changePin(userId: string, currentPin: string, newPin: string) {
    if (!currentPin || currentPin.trim().length !== 6) {
      throw new BadRequestException('PIN saat ini harus 6 digit');
    }
    if (!newPin || newPin.trim().length !== 6) {
      throw new BadRequestException('PIN baru harus 6 digit');
    }

    const user = this.userStore.get(userId);
    const defaultPinHash = this.hashPin('123456');

    // Default PIN for new users is 123456
    const expectedCurrentHash = user?.pin_hash || defaultPinHash;
    const inputCurrentHash = this.hashPin(currentPin);

    if (inputCurrentHash !== expectedCurrentHash) {
      throw new UnauthorizedException('PIN saat ini tidak sesuai');
    }

    const newPinHash = this.hashPin(newPin);
    if (user) {
      user.pin_hash = newPinHash;
      user.updated_at = new Date().toISOString();
      this.userStore.set(userId, user);
    }

    return {
      status: 'success',
      message: 'PIN berhasil diubah',
    };
  }

  // Clear memory for testing
  clearStores() {
    this.otpStore.clear();
    this.userStore.clear();
  }
}
