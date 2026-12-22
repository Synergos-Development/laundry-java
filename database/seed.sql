-- Data latihan untuk skema kosong. Seluruh contoh dibuat dalam satu transaksi.
DO $$
DECLARE
    petugas integer;
    pelanggan_baru integer;
    layanan_baru integer;
    pesanan integer;
    masuk timestamp;
    harga numeric;
BEGIN
    IF EXISTS (SELECT 1 FROM users) OR EXISTS (SELECT 1 FROM pelanggan)
       OR EXISTS (SELECT 1 FROM layanan) THEN
        RAISE NOTICE 'Seed dilewati karena database sudah berisi data.';
        RETURN;
    END IF;
    FOR i IN 1..5 LOOP
        INSERT INTO users (nama, username, password, role)
        VALUES ('Petugas Demo ' || i, CASE i WHEN 1 THEN 'demo' WHEN 2 THEN 'demo_admin' ELSE 'demo' || i END,
                '$2a$10$OWezI9A.4y.5M2MhgZb4c.RHtBgyeVH571ksSWnQqdsxJEVgb62F6', CASE i WHEN 2 THEN 'ADMIN' ELSE 'PEGAWAI' END)
        RETURNING id INTO petugas;
        INSERT INTO pelanggan (nama, no_hp, alamat)
        VALUES ('Pelanggan Demo ' || i, '08000000000' || i, 'Jalan Contoh ' || i)
        RETURNING id INTO pelanggan_baru;
        harga := (ARRAY[7500,12000,2000.50,9000,15000])[i];
        INSERT INTO layanan (nama_layanan, harga, satuan, estimasi_hari)
        VALUES ((ARRAY['Cuci reguler','Cuci express','Setrika','Cuci lipat','Cuci selimut'])[i],
                harga, CASE WHEN i IN (3,5) THEN 'pcs' ELSE 'kg' END, 2)
        RETURNING id INTO layanan_baru;
        masuk := localtimestamp - i * interval '1 day';
        INSERT INTO transaksi (kode_transaksi, pelanggan_id, user_id, tanggal_masuk, estimasi_selesai, status, total_harga)
        VALUES ('DEMO-' || i, pelanggan_baru, petugas, masuk, masuk + interval '2 days', 'DITERIMA', harga * 2)
        RETURNING id INTO pesanan;
        INSERT INTO detail_transaksi (transaksi_id, layanan_id, kuantitas, harga_satuan, subtotal)
        VALUES (pesanan, layanan_baru, 2, harga, harga * 2);
        INSERT INTO riwayat_status (transaksi_id, user_id, status, waktu_status, keterangan)
        VALUES (pesanan, petugas, 'DITERIMA', masuk, 'Transaksi diterima');
    END LOOP;
END;
$$;
