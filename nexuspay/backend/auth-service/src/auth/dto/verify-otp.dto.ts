import { IsNotEmpty, IsString, Length, Matches } from 'class-validator';

export class VerifyOtpDto {
  @IsNotEmpty({ message: 'Nomor HP wajib diisi' })
  @IsString()
  @Matches(/^(\+62|62|0)8[1-9][0-9]{7,11}$/, {
    message: 'Format nomor HP tidak valid',
  })
  phone_number: string;

  @IsNotEmpty({ message: 'Kode OTP wajib diisi' })
  @IsString()
  @Length(6, 6, { message: 'Kode OTP harus 6 digit angka' })
  @Matches(/^[0-9]{6}$/, { message: 'Kode OTP harus berupa angka' })
  otp: string;
}
