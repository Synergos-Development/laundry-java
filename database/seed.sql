-- Data fiktif untuk demo lokal. Setiap tabel hanya diisi jika masih kosong.
BEGIN;

INSERT INTO users (nama, username, password, role)
SELECT 'Petugas Demo', 'demo', '$2a$10$OWezI9A.4y.5M2MhgZb4c.RHtBgyeVH571ksSWnQqdsxJEVgb62F6', 'PEGAWAI'
WHERE NOT EXISTS (SELECT 1 FROM users);

INSERT INTO pelanggan (nama, no_hp, alamat)
SELECT * FROM (VALUES
    ('Pelanggan Demo A', '080000000001', 'Jalan Contoh 1'),
    ('Pelanggan Demo B', '080000000002', 'Jalan Contoh 2'),
    ('Pelanggan Demo C', '080000000003', NULL)
) AS contoh(nama, no_hp, alamat)
WHERE NOT EXISTS (SELECT 1 FROM pelanggan);

INSERT INTO layanan (nama_layanan, harga, satuan, estimasi_hari)
SELECT * FROM (VALUES
    ('Cuci reguler', 7500.00, 'kg', 2),
    ('Cuci express', 12000.00, 'kg', 1),
    ('Setrika', 2000.50, 'pcs', 4)
) AS contoh(nama_layanan, harga, satuan, estimasi_hari)
WHERE NOT EXISTS (SELECT 1 FROM layanan);

COMMIT;
