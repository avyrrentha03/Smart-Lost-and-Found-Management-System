USE slfms;
INSERT INTO konfigurasi (kunci, nilai, keterangan) VALUES
 ('ambang_skor','60','Skor minimal kandidat (BR-03)'),
 ('batas_simpan_hari','30','Lama penyimpanan barang temuan (BR-01)'),
 ('maks_percobaan','3','Maks percobaan verifikasi online (BR-02)'),
 ('bobot_kategori','30','Bobot kriteria kategori'),
 ('bobot_warna','20','Bobot kriteria warna'),
 ('bobot_lokasi','25','Bobot kriteria lokasi'),
 ('bobot_waktu','25','Bobot kriteria waktu');

-- Contoh lokasi (ganti dengan daftar lokasi kampus sebenarnya)
INSERT INTO lokasi (nama, area) VALUES
 ('Gedung Informatika','Fakultas Teknik'),
 ('Laboratorium Komputer','Fakultas Teknik'),
 ('Perpustakaan','Pusat'),
 ('Masjid Kampus','Pusat'),
 ('Kantin','Fasilitas Umum'),
 ('Area Parkir','Fasilitas Umum'),
 ('Auditorium','Pusat');
-- Akun admin awal (admin / admin123) dibuat oleh aplikasi saat pertama kali jalan.
