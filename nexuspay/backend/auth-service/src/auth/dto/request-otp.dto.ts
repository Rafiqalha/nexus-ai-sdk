import { IsNotEmpty, IsString, Matches } from 'class-validator';

export class RequestOtpDto {
  @IsNotEmpty({ message: 'Nomor HP wajib diisi' })
  @IsString()
  @Matches(/^(\+62|62|0)8[1-9][0-9]{7,11}$/, {
    message: 'Format nomor HP tidak valid (contoh: 081234567890 atau +6281234567890)',
  })
  phone_number: string;
}
