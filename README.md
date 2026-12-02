# SLFMS - Smart Lost and Found Management System (UAS PBO D08)

Aplikasi desktop Java Swing + MySQL untuk mengelola barang hilang/temuan di kampus.
Pelapor dan Penemu **tanpa login** (akses ulang dengan kode laporan + PIN 6 digit); hanya **Admin** yang login.

## Prasyarat
JDK 17+, Maven 3.8+, MySQL 8 (atau XAMPP/MariaDB).

## Setup
```bash
mysql -u root -p < db/schema.sql
mysql -u root -p < db/seed.sql        # ganti daftar lokasi sesuai kampus
cp config.example.properties config.properties   # isi user/password MySQL
mvn clean package
java -jar target/slfms-1.0.jar
mvn test                               # unit test (tanpa DB)
```
Akun admin awal dibuat otomatis saat pertama jalan: **admin / admin123** (ganti sebelum demo).

## Struktur paket (`id.ac.unsil.lostfound`)
`model` (domain, enum) · `matching` (skor berbobot, Strategy) · `verification` (Strategy + Factory) ·
`service` (logika bisnis) · `repository` (JDBC, PreparedStatement) · `notification` · `export` (CSV) ·
`exception` · `util` (DatabaseConnection singleton, HashUtil, Validator) · `ui` (Swing).

## Alur demo
1. Beranda -> *Saya Kehilangan Barang* -> isi form -> catat kode + PIN.
2. *Saya Menemukan Barang* -> pilih laporan -> *Ini Barang yang Saya Temukan* -> jawab salah, lalu benar.
3. Admin: login -> Penerimaan Barang -> Konfirmasi -> Verifikasi & Serah Terima (PIN pelapor) -> Log/Ekspor.

## Catatan
- Exception dasar `SlfException` bersifat unchecked; UI menampilkan pesan ramah lewat `UiUtil.galat`.
- Kegagalan verifikasi online dikembalikan sebagai hasil (bukan exception) agar percobaan tetap ter-commit.
- `config.properties` tidak di-commit (lihat `.gitignore`).
