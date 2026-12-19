# Laundry Desktop

Aplikasi Java Swing untuk mengelola pelanggan, layanan, transaksi, nota, status, dan pengambilan laundry. Proyek menggunakan JDK 25, Maven, target Java 21, serta PostgreSQL 15.

## Persiapan database

Jalankan perintah dari folder yang berisi `pom.xml`. Gunakan PostgreSQL 15 dengan `psql` versi 15.20 atau lebih baru. Contoh berikut menggunakan container tim `postgres-general` pada `127.0.0.1:5432` dan role PostgreSQL `admin_db`. Sesuaikan nama container dan role jika berbeda.

Jika database sudah tersedia, lewati perintah `createdb`. Impor skema hanya pada database kosong.

```sh
docker exec postgres-general createdb -U admin_db -O admin_db laundry_db
docker exec -i postgres-general psql -X -v ON_ERROR_STOP=1 -U admin_db -d laundry_db < database/schema.sql
```

### Akun awal untuk demo lokal

Pada database latihan, jalankan seed untuk menambahkan satu petugas, tiga pelanggan, dan tiga layanan fiktif. Seed melewati setiap tabel yang sudah berisi data. Jika tabel `users` sudah memiliki akun, gunakan akun yang tersedia.

```sh
docker exec -i postgres-general psql -X -v ON_ERROR_STOP=1 -U admin_db -d laundry_db < database/seed.sql
```

Gunakan username `demo` dan password `CobaLaundry-21` untuk masuk ke aplikasi setelah seed. Password demo ini bersifat publik. Jangan gunakan akun atau seed demo pada database operasional. Aplikasi memeriksa hash BCrypt dengan jBCrypt.

## Konfigurasi lokal

Salin `db.properties.example` menjadi `db.properties` di samping `pom.xml` jika file tersebut belum ada. Sesuaikan `db.url` dan `db.user`, lalu isi `db.password` dengan password role PostgreSQL lokal. Simpan file tersebut hanya di komputer masing-masing.

## Menjalankan melalui IntelliJ IDEA

1. Buka folder utama, pilih `pom.xml` dan impor sebagai proyek Maven.
2. Di **File → Project Structure → Project SDK**, pilih JDK 25. Tunggu sinkronisasi Maven selesai.
3. Buka `src/main/java/com/laundry/Main.java` dan klik **Run 'Main.main()'**. Pastikan **Working directory** mengarah ke folder utama proyek (`$PROJECT_DIR$`).
4. Masuk dengan akun petugas. Untuk menjalankan dari terminal, gunakan perintah berikut.

```sh
mvn clean package
mvn compile exec:java
```

Untuk menguji koneksi tanpa membuka GUI, jalankan `mvn compile exec:java -Dexec.args=--cek-db`. Pengujian ini hanya menjalankan `SELECT 1`.

## Alur petugas

1. Login, lalu lengkapi data pelanggan dan layanan.
2. Buka Transaksi, pilih pelanggan dan layanan, isi kuantitas, lalu tambah item. Simpan untuk melihat nota.
3. Pada Monitoring Status, pilih pesanan dan ubah status dari `DITERIMA` ke `DIPROSES`, lalu `SIAP_DIAMBIL`.
4. Pada Pengambilan, cari kode transaksi dan konfirmasi penyerahan untuk mencatat `DIAMBIL`. Riwayat mencatat waktu dan petugas setiap kali status berubah.

Dashboard menampilkan nilai seluruh transaksi. Skema saat ini belum mencatat pembayaran.
