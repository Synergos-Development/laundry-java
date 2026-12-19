--
-- PostgreSQL database dump
--

\restrict roawU1Le1BgSJnYtuWhpZV7FPlV7hon1Xl7p9kJZAdvAJ2VnFvB4oMyJ6wSCKEI

-- Dumped from database version 15.20
-- Dumped by pg_dump version 15.20

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: detail_transaksi; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.detail_transaksi (
    id integer NOT NULL,
    transaksi_id integer NOT NULL,
    layanan_id integer NOT NULL,
    kuantitas numeric(10,2) NOT NULL,
    harga_satuan numeric(12,2),
    subtotal numeric(12,2) NOT NULL
);


--
-- Name: TABLE detail_transaksi; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.detail_transaksi IS 'Menyimpan rincian layanan, kuantitas, harga satuan, dan subtotal setiap transaksi.';


--
-- Name: detail_transaksi_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.detail_transaksi_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: detail_transaksi_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.detail_transaksi_id_seq OWNED BY public.detail_transaksi.id;


--
-- Name: layanan; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.layanan (
    id integer NOT NULL,
    nama_layanan character varying(100) NOT NULL,
    harga numeric(12,2) NOT NULL,
    satuan character varying(20) NOT NULL,
    estimasi_hari integer NOT NULL
);


--
-- Name: TABLE layanan; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.layanan IS 'Menyimpan jenis layanan laundry beserta harga dan estimasi pengerjaan.';


--
-- Name: layanan_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.layanan_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: layanan_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.layanan_id_seq OWNED BY public.layanan.id;


--
-- Name: pelanggan; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pelanggan (
    id integer NOT NULL,
    nama character varying(100) NOT NULL,
    no_hp character varying(20) NOT NULL,
    alamat text
);


--
-- Name: TABLE pelanggan; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pelanggan IS 'Menyimpan informasi pelanggan laundry.';


--
-- Name: pelanggan_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.pelanggan_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: pelanggan_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.pelanggan_id_seq OWNED BY public.pelanggan.id;


--
-- Name: riwayat_status; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.riwayat_status (
    id integer NOT NULL,
    transaksi_id integer NOT NULL,
    user_id integer NOT NULL,
    status character varying(30) NOT NULL,
    waktu_status timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    keterangan text
);


--
-- Name: TABLE riwayat_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.riwayat_status IS 'Mencatat riwayat perubahan status pengerjaan laundry.';


--
-- Name: riwayat_status_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.riwayat_status_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: riwayat_status_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.riwayat_status_id_seq OWNED BY public.riwayat_status.id;


--
-- Name: transaksi; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.transaksi (
    id integer NOT NULL,
    kode_transaksi character varying(30) NOT NULL,
    pelanggan_id integer NOT NULL,
    user_id integer NOT NULL,
    tanggal_masuk timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    estimasi_selesai timestamp without time zone,
    status character varying(30) DEFAULT 'DITERIMA'::character varying NOT NULL,
    total_harga numeric(12,2) DEFAULT 0 NOT NULL
);


--
-- Name: TABLE transaksi; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.transaksi IS 'Mencatat penerimaan laundry, estimasi selesai, status pengerjaan, dan total harga.';


--
-- Name: transaksi_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.transaksi_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: transaksi_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.transaksi_id_seq OWNED BY public.transaksi.id;


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id integer NOT NULL,
    nama character varying(100) NOT NULL,
    username character varying(50) NOT NULL,
    password character varying(255) NOT NULL,
    role character varying(20) NOT NULL
);


--
-- Name: TABLE users; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.users IS 'Menyimpan data akun admin dan pegawai laundry.';


--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.users_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- Name: detail_transaksi id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.detail_transaksi ALTER COLUMN id SET DEFAULT nextval('public.detail_transaksi_id_seq'::regclass);


--
-- Name: layanan id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.layanan ALTER COLUMN id SET DEFAULT nextval('public.layanan_id_seq'::regclass);


--
-- Name: pelanggan id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pelanggan ALTER COLUMN id SET DEFAULT nextval('public.pelanggan_id_seq'::regclass);


--
-- Name: riwayat_status id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.riwayat_status ALTER COLUMN id SET DEFAULT nextval('public.riwayat_status_id_seq'::regclass);


--
-- Name: transaksi id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi ALTER COLUMN id SET DEFAULT nextval('public.transaksi_id_seq'::regclass);


--
-- Name: users id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- Name: detail_transaksi pk_detail_transaksi; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.detail_transaksi
    ADD CONSTRAINT pk_detail_transaksi PRIMARY KEY (id);


--
-- Name: layanan pk_layanan; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.layanan
    ADD CONSTRAINT pk_layanan PRIMARY KEY (id);


--
-- Name: pelanggan pk_pelanggan; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pelanggan
    ADD CONSTRAINT pk_pelanggan PRIMARY KEY (id);


--
-- Name: riwayat_status pk_riwayat_status; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.riwayat_status
    ADD CONSTRAINT pk_riwayat_status PRIMARY KEY (id);


--
-- Name: transaksi pk_transaksi; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi
    ADD CONSTRAINT pk_transaksi PRIMARY KEY (id);


--
-- Name: users pk_users; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT pk_users PRIMARY KEY (id);


--
-- Name: transaksi unq_transaksi; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi
    ADD CONSTRAINT unq_transaksi UNIQUE (kode_transaksi);


--
-- Name: users unq_users_username; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT unq_users_username UNIQUE (username);


--
-- Name: detail_transaksi fk_detail_transaksi_layanan; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.detail_transaksi
    ADD CONSTRAINT fk_detail_transaksi_layanan FOREIGN KEY (layanan_id) REFERENCES public.layanan(id);


--
-- Name: detail_transaksi fk_detail_transaksi_transaksi; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.detail_transaksi
    ADD CONSTRAINT fk_detail_transaksi_transaksi FOREIGN KEY (transaksi_id) REFERENCES public.transaksi(id);


--
-- Name: riwayat_status fk_riwayat_status_transaksi; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.riwayat_status
    ADD CONSTRAINT fk_riwayat_status_transaksi FOREIGN KEY (transaksi_id) REFERENCES public.transaksi(id);


--
-- Name: riwayat_status fk_riwayat_status_users; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.riwayat_status
    ADD CONSTRAINT fk_riwayat_status_users FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: transaksi fk_transaksi_pelanggan; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi
    ADD CONSTRAINT fk_transaksi_pelanggan FOREIGN KEY (pelanggan_id) REFERENCES public.pelanggan(id);


--
-- Name: transaksi fk_transaksi_users; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi
    ADD CONSTRAINT fk_transaksi_users FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- PostgreSQL database dump complete
--

\unrestrict roawU1Le1BgSJnYtuWhpZV7FPlV7hon1Xl7p9kJZAdvAJ2VnFvB4oMyJ6wSCKEI

