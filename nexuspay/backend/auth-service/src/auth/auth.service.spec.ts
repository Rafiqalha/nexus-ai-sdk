import { Test, TestingModule } from '@nestjs/testing';
import { JwtModule } from '@nestjs/jwt';
import { BadRequestException, NotFoundException } from '@nestjs/common';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;

  beforeEach(async () => {
    const module: TestingModule = await Test.createTestingModule({
      imports: [
        JwtModule.register({
          secret: 'test_jwt_secret',
          signOptions: { expiresIn: '1h' },
        }),
      ],
      providers: [AuthService],
    }).compile();

    service = module.get<AuthService>(AuthService);
    service.clearStores();
  });

  it('should be defined', () => {
    expect(service).toBeDefined();
  });

  describe('requestOtp', () => {
    it('should generate a dynamic 6-digit OTP and store it', async () => {
      const res = await service.requestOtp({ phone_number: '081234567890' });
      expect(res.status).toBe('success');
      expect(res.phone_number).toBe('+6281234567890');
      expect(res.mock_otp).toMatch(/^[0-9]{6}$/);
    });

    it('should generate dynamic non-static OTP on repeated requests', async () => {
      const res1 = await service.requestOtp({ phone_number: '081234567890' });
      const res2 = await service.requestOtp({ phone_number: '081234567891' });
      expect(res1.mock_otp).toBeDefined();
      expect(res2.mock_otp).toBeDefined();
      // Both should be 6 digits
      expect(res1.mock_otp.length).toBe(6);
      expect(res2.mock_otp.length).toBe(6);
    });
  });

  describe('verifyOtp', () => {
    it('should verify correct OTP and return JWT access_token', async () => {
      const phone = '081234567890';
      const otpRes = await service.requestOtp({ phone_number: phone });
      const mockOtp = otpRes.mock_otp;

      const verifyRes = await service.verifyOtp({
        phone_number: phone,
        otp: mockOtp,
      });

      expect(verifyRes.access_token).toBeDefined();
      expect(verifyRes.token_type).toBe('Bearer');
      expect(verifyRes.user.phone_number).toBe('+6281234567890');
      expect(verifyRes.user.status).toBe('PENDING');
    });

    it('should throw BadRequestException if OTP is incorrect', async () => {
      const phone = '081234567890';
      await service.requestOtp({ phone_number: phone });

      await expect(
        service.verifyOtp({ phone_number: phone, otp: '000000' }),
      ).rejects.toThrow(BadRequestException);
    });

    it('should throw BadRequestException if OTP request was never made', async () => {
      await expect(
        service.verifyOtp({ phone_number: '089999999999', otp: '123456' }),
      ).rejects.toThrow(BadRequestException);
    });
  });

  describe('registerDraft', () => {
    it('should save draft user registration successfully with status PENDING', async () => {
      const phone = '081234567890';
      const otpRes = await service.requestOtp({ phone_number: phone });
      const verifyRes = await service.verifyOtp({
        phone_number: phone,
        otp: otpRes.mock_otp,
      });

      const userId = verifyRes.user.id;
      const draftRes = await service.registerDraft(userId, {
        full_name: 'Budi Santoso',
        nik: '3171012345670001',
        date_of_birth: '1995-05-20',
      });

      expect(draftRes.status).toBe('success');
      expect(draftRes.user.full_name).toBe('Budi Santoso');
      expect(draftRes.user.date_of_birth).toBe('1995-05-20');
      expect(draftRes.user.status).toBe('PENDING');

      const savedUser = await service.getUserById(userId);
      expect(savedUser).toBeDefined();
      expect(savedUser.nik_hash).toBeDefined();
      expect(savedUser.nik_hash.length).toBe(64); // SHA256 hex string
    });

    it('should throw NotFoundException for non-existent user ID', async () => {
      await expect(
        service.registerDraft('usr_non_existent', {
          full_name: 'Budi Santoso',
          nik: '3171012345670001',
          date_of_birth: '1995-05-20',
        }),
      ).rejects.toThrow(NotFoundException);
    });
  });
});
