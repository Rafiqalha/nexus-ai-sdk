import { IsNotEmpty, IsString, Length, Matches } from 'class-validator';

export class RegisterDraftDto {
  @IsNotEmpty({ message: 'Nama lengkap wajib diisi' })
  @IsString()
  full_name: string;

  @IsNotEmpty({ message: 'NIK wajib diisi' })
  @IsString()
  @Length(16, 16, { message: 'NIK harus persis 16 digit' })
  @Matches(/^[1-9][0-9]{15}$/, { message: 'Format NIK tidak valid (harus 16 digit angka)' })
  nik: string;

  @IsNotEmpty({ message: 'Tanggal lahir wajib diisi' })
  @IsString()
  @Matches(/^\d{4}-\d{2}-\d{2}$/, { message: 'Format tanggal lahir harus YYYY-MM-DD' })
  date_of_birth: string;
}
