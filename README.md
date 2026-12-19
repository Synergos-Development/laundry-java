# Laundry Desktop

Tahap pertama menguji koneksi ke PostgreSQL 15 melalui JDBC. Proyek ini menggunakan JDK 25 dan Maven dengan target kompilasi Java 21.

## Cara menjalankan

1. Pastikan container `postgres-general` aktif dan database `laundry_db` tersedia di `127.0.0.1:5432`.
2. Jika `db.properties` belum ada, salin `db.properties.example` menjadi `db.properties` di folder yang sama dengan `pom.xml`. Isi `db.password` dengan password `admin_db`. Simpan file ini hanya di komputer lokal.
3. Jalankan perintah berikut dari folder utama proyek.

```sh
mvn clean package
mvn compile exec:java
```

Jika koneksi berhasil, terminal menampilkan `Koneksi database berhasil. SELECT 1 menghasilkan 1.`

Pengujian ini tidak mengubah data. File `database/schema.sql` hanya digunakan sebagai referensi.
