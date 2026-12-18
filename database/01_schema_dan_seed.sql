--
-- PostgreSQL database dump
--

\restrict VquomtxY2ElKgj6ByaRRhEgzwur6kbKEm83RvUJwQlkbRx8is5IxxuyLRQcaAqx

-- Dumped from database version 19.0
-- Dumped by pg_dump version 19.0

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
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
-- Name: client; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.client (
    id integer NOT NULL,
    nama_perusahaan character varying(100) NOT NULL,
    pic character varying(100),
    kontak character varying(30),
    email character varying(100),
    aktif boolean DEFAULT true NOT NULL
);


--
-- Name: client_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.client_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: client_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.client_id_seq OWNED BY public.client.id;


--
-- Name: handover; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.handover (
    id integer NOT NULL,
    tanggal date NOT NULL,
    id_shift_asal integer NOT NULL,
    id_shift_tujuan integer NOT NULL,
    id_pembuat integer NOT NULL,
    id_penerima integer,
    ringkasan text NOT NULL,
    status character varying(10) DEFAULT 'draft'::character varying NOT NULL,
    dibuat timestamp without time zone DEFAULT now() NOT NULL,
    diterima_pada timestamp without time zone,
    CONSTRAINT handover_status_check CHECK (((status)::text = ANY ((ARRAY['draft'::character varying, 'diserahkan'::character varying, 'diterima'::character varying])::text[])))
);


--
-- Name: handover_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.handover_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: handover_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.handover_id_seq OWNED BY public.handover.id;


--
-- Name: handover_tiket; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.handover_tiket (
    id integer NOT NULL,
    id_handover integer NOT NULL,
    id_tiket integer NOT NULL,
    catatan text
);


--
-- Name: handover_tiket_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.handover_tiket_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: handover_tiket_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.handover_tiket_id_seq OWNED BY public.handover_tiket.id;


--
-- Name: jadwal_shift; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.jadwal_shift (
    id integer NOT NULL,
    tanggal date NOT NULL,
    id_pengguna integer NOT NULL,
    id_shift integer NOT NULL
);


--
-- Name: jadwal_shift_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.jadwal_shift_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: jadwal_shift_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.jadwal_shift_id_seq OWNED BY public.jadwal_shift.id;


--
-- Name: kategori_tiket; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.kategori_tiket (
    id integer NOT NULL,
    jenis character varying(60) NOT NULL
);


--
-- Name: kategori_tiket_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.kategori_tiket_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: kategori_tiket_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.kategori_tiket_id_seq OWNED BY public.kategori_tiket.id;


--
-- Name: pengguna; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pengguna (
    id integer NOT NULL,
    nama character varying(100) NOT NULL,
    username character varying(30) NOT NULL,
    password_hash character varying(64) NOT NULL,
    email character varying(100),
    peran character varying(15) DEFAULT 'engineer'::character varying NOT NULL,
    status_akun character varying(10) DEFAULT 'menunggu'::character varying NOT NULL,
    dibuat timestamp without time zone DEFAULT now() NOT NULL,
    disetujui_oleh integer,
    disetujui_pada timestamp without time zone,
    status_pegawai character varying(15) DEFAULT 'Kontrak'::character varying NOT NULL,
    CONSTRAINT pengguna_peran_check CHECK (((peran)::text = ANY ((ARRAY['admin'::character varying, 'noc'::character varying, 'lead_noc'::character varying, 'engineer'::character varying, 'lead_engineer'::character varying])::text[]))),
    CONSTRAINT pengguna_status_akun_check CHECK (((status_akun)::text = ANY ((ARRAY['menunggu'::character varying, 'aktif'::character varying, 'ditolak'::character varying, 'nonaktif'::character varying])::text[]))),
    CONSTRAINT pengguna_status_pegawai_check CHECK (((status_pegawai)::text = ANY ((ARRAY['PKL'::character varying, 'Magang'::character varying, 'Kontrak'::character varying])::text[])))
);


--
-- Name: pengguna_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.pengguna_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: pengguna_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.pengguna_id_seq OWNED BY public.pengguna.id;


--
-- Name: seq_kode_tiket; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.seq_kode_tiket
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: shift; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.shift (
    id integer NOT NULL,
    nama_shift character varying(20) NOT NULL,
    jam_mulai time without time zone NOT NULL,
    jam_selesai time without time zone NOT NULL
);


--
-- Name: shift_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.shift_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: shift_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.shift_id_seq OWNED BY public.shift.id;


--
-- Name: tiket; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tiket (
    id integer NOT NULL,
    kode character varying(15) DEFAULT ('PRC-'::text || lpad((nextval('public.seq_kode_tiket'::regclass))::text, 4, '0'::text)) NOT NULL,
    judul character varying(150) NOT NULL,
    deskripsi text,
    sumber_laporan character varying(10) DEFAULT 'Telegram'::character varying NOT NULL,
    id_client integer NOT NULL,
    id_kategori integer NOT NULL,
    prioritas character varying(6) NOT NULL,
    status character varying(12) DEFAULT 'baru'::character varying NOT NULL,
    id_pembuat integer NOT NULL,
    id_engineer integer,
    dibuat timestamp without time zone DEFAULT now() NOT NULL,
    respon_pada timestamp without time zone,
    selesai_pada timestamp without time zone,
    alasan_pending character varying(15),
    dijeda_sejak timestamp without time zone,
    total_jeda_menit integer DEFAULT 0 NOT NULL,
    penyebab text,
    ringkasan_solusi text,
    CONSTRAINT tiket_alasan_pending_check CHECK (((alasan_pending)::text = ANY ((ARRAY['menunggu_user'::character varying, 'menunggu_vendor'::character varying, 'menunggu_jadwal'::character varying])::text[]))),
    CONSTRAINT tiket_prioritas_check CHECK (((prioritas)::text = ANY ((ARRAY['high'::character varying, 'normal'::character varying, 'low'::character varying])::text[]))),
    CONSTRAINT tiket_status_check CHECK (((status)::text = ANY ((ARRAY['baru'::character varying, 'in_progress'::character varying, 'pending'::character varying, 'selesai'::character varying])::text[]))),
    CONSTRAINT tiket_sumber_laporan_check CHECK (((sumber_laporan)::text = ANY ((ARRAY['Telegram'::character varying, 'WhatsApp'::character varying, 'Email'::character varying, 'Telepon'::character varying, 'Lainnya'::character varying])::text[])))
);


--
-- Name: tiket_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tiket_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tiket_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tiket_id_seq OWNED BY public.tiket.id;


--
-- Name: tiket_riwayat; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tiket_riwayat (
    id integer NOT NULL,
    id_tiket integer NOT NULL,
    id_pengguna integer NOT NULL,
    aksi character varying(20) NOT NULL,
    status_lama character varying(12),
    status_baru character varying(12),
    keterangan text,
    waktu timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT tiket_riwayat_aksi_check CHECK (((aksi)::text = ANY ((ARRAY['dibuat'::character varying, 'status_diubah'::character varying, 'engineer_diassign'::character varying, 'prioritas_diubah'::character varying, 'catatan'::character varying])::text[])))
);


--
-- Name: tiket_riwayat_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tiket_riwayat_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tiket_riwayat_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tiket_riwayat_id_seq OWNED BY public.tiket_riwayat.id;


--
-- Name: troubleshooting; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.troubleshooting (
    id integer NOT NULL,
    id_tiket integer,
    id_kategori integer,
    id_penulis integer NOT NULL,
    judul character varying(150) NOT NULL,
    gejala text,
    langkah text,
    solusi text,
    dibuat timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: troubleshooting_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.troubleshooting_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: troubleshooting_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.troubleshooting_id_seq OWNED BY public.troubleshooting.id;


--
-- Name: tukar_shift; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tukar_shift (
    id integer NOT NULL,
    id_jadwal integer NOT NULL,
    id_pemohon integer NOT NULL,
    id_pengganti integer NOT NULL,
    alasan text,
    status character varying(10) DEFAULT 'diajukan'::character varying NOT NULL,
    disetujui_oleh integer,
    dibuat timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT tukar_shift_status_check CHECK (((status)::text = ANY ((ARRAY['diajukan'::character varying, 'disetujui'::character varying, 'ditolak'::character varying])::text[])))
);


--
-- Name: tukar_shift_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tukar_shift_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tukar_shift_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tukar_shift_id_seq OWNED BY public.tukar_shift.id;


--
-- Name: client id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client ALTER COLUMN id SET DEFAULT nextval('public.client_id_seq'::regclass);


--
-- Name: handover id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover ALTER COLUMN id SET DEFAULT nextval('public.handover_id_seq'::regclass);


--
-- Name: handover_tiket id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover_tiket ALTER COLUMN id SET DEFAULT nextval('public.handover_tiket_id_seq'::regclass);


--
-- Name: jadwal_shift id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jadwal_shift ALTER COLUMN id SET DEFAULT nextval('public.jadwal_shift_id_seq'::regclass);


--
-- Name: kategori_tiket id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.kategori_tiket ALTER COLUMN id SET DEFAULT nextval('public.kategori_tiket_id_seq'::regclass);


--
-- Name: pengguna id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pengguna ALTER COLUMN id SET DEFAULT nextval('public.pengguna_id_seq'::regclass);


--
-- Name: shift id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.shift ALTER COLUMN id SET DEFAULT nextval('public.shift_id_seq'::regclass);


--
-- Name: tiket id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket ALTER COLUMN id SET DEFAULT nextval('public.tiket_id_seq'::regclass);


--
-- Name: tiket_riwayat id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket_riwayat ALTER COLUMN id SET DEFAULT nextval('public.tiket_riwayat_id_seq'::regclass);


--
-- Name: troubleshooting id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.troubleshooting ALTER COLUMN id SET DEFAULT nextval('public.troubleshooting_id_seq'::regclass);


--
-- Name: tukar_shift id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tukar_shift ALTER COLUMN id SET DEFAULT nextval('public.tukar_shift_id_seq'::regclass);


--
-- Data for Name: client; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.client (id, nama_perusahaan, pic, kontak, email, aktif) FROM stdin;
1	PT Nusantara Retail	Rina Aulia	081200000001	rina@nusantararetail.example	t
2	CV Karya Mandiri	Agus Salim	081200000002	agus@karyamandiri.example	t
3	Klinik Sehat Sentosa	dr. Maya	081200000003	maya@kliniksehat.example	t
4	PT Digital Nusantara	Rizky Firmansyah	081234567801	digital@example.com	t
5	CV Teknologi Mandiri	Sinta Maharani	081234567802	teknologi@example.com	t
\.


--
-- Data for Name: handover; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.handover (id, tanggal, id_shift_asal, id_shift_tujuan, id_pembuat, id_penerima, ringkasan, status, dibuat, diterima_pada) FROM stdin;
1	2026-12-12	1	2	3	4	Shift pagi: tiket latensi masih ditangani, pantau packet loss tiap 30 menit.	diterima	2026-12-12 08:58:30.366256	2026-12-12 08:58:30.366256
2	2026-12-15	1	2	1	1	dadf	diterima	2026-12-15 10:49:50.24635	2026-12-15 10:49:55.087656
4	2026-12-18	1	2	2	\N	Serah terima kondisi jaringan dan tiket aktif.	draft	2026-12-17 13:21:32.125995	\N
5	2026-12-19	2	3	3	\N	Serah terima pemantauan server dan koneksi.	draft	2026-12-17 13:21:32.125995	\N
6	2026-12-20	3	1	4	\N	Serah terima pekerjaan troubleshooting.	draft	2026-12-17 13:21:32.125995	\N
\.


--
-- Data for Name: handover_tiket; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.handover_tiket (id, id_handover, id_tiket, catatan) FROM stdin;
1	1	2	Pantau packet loss, update klien tiap jam.
2	4	1	Tiket masih perlu dipantau.
3	5	2	Periksa kembali latensi server.
4	6	6	Pastikan perubahan konfigurasi selesai.
5	6	9	Periksa hasil perubahan alamat IP.
\.


--
-- Data for Name: jadwal_shift; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.jadwal_shift (id, tanggal, id_pengguna, id_shift) FROM stdin;
1	2026-12-12	3	1
2	2026-12-12	4	2
3	2026-12-12	2	3
5	2026-12-16	11	4
6	2026-12-17	4	5
\.


--
-- Data for Name: kategori_tiket; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.kategori_tiket (id, jenis) FROM stdin;
1	Gangguan
2	Permintaan
3	Deteksi & Peringatan
4	Pemulihan & Penanggulangan
5	Evaluasi & Pelaporan
\.


--
-- Data for Name: pengguna; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.pengguna (id, nama, username, password_hash, email, peran, status_akun, dibuat, disetujui_oleh, disetujui_pada, status_pegawai) FROM stdin;
1	Administrator	admin	2becc4dfdffceeb26f10c943aab5575bb74dd85dfcfa3e44d712003e86dbae5d	admin@pracnet.local	admin	aktif	2026-12-12 08:54:58.661452	\N	2026-12-12 08:54:58.661452	Kontrak
2	Budi Santoso	budi	2becc4dfdffceeb26f10c943aab5575bb74dd85dfcfa3e44d712003e86dbae5d	budi@pracnet.local	lead_noc	aktif	2026-12-12 08:58:30.287088	1	2026-12-12 08:58:30.287088	Kontrak
3	Citra Lestari	citra	2becc4dfdffceeb26f10c943aab5575bb74dd85dfcfa3e44d712003e86dbae5d	citra@pracnet.local	lead_engineer	aktif	2026-12-12 08:58:30.287088	1	2026-12-12 08:58:30.287088	Kontrak
4	Dedi Pratama	dedi	2becc4dfdffceeb26f10c943aab5575bb74dd85dfcfa3e44d712003e86dbae5d	dedi@pracnet.local	engineer	aktif	2026-12-12 08:58:30.287088	1	2026-12-12 08:58:30.287088	Kontrak
13	Dzaki Fasya	dzaki	2becc4dfdffceeb26f10c943aab5575bb74dd85dfcfa3e44d712003e86dbae5d	dzaki@pracnet.local	noc	aktif	2026-12-17 15:17:10.34385	1	2026-12-17 15:17:10.34385	Magang
11	Andi Saputra	andi	6331db1541f2051faf675727860f9e52bbc1d2410b3bea6355fa9571c38abda0	andi@pracnet.local	noc	aktif	2026-12-17 13:18:20.700376	1	2026-12-17 15:17:38.575537	PKL
\.


--
-- Data for Name: shift; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.shift (id, nama_shift, jam_mulai, jam_selesai) FROM stdin;
1	Pagi	07:00:00	15:00:00
2	Sore	15:00:00	23:00:00
3	Malam	23:00:00	07:00:00
4	Piket Khusus	08:00:00	16:00:00
5	Cadangan	16:00:00	00:00:00
\.


--
-- Data for Name: tiket; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.tiket (id, kode, judul, deskripsi, sumber_laporan, id_client, id_kategori, prioritas, status, id_pembuat, id_engineer, dibuat, respon_pada, selesai_pada, alasan_pending, dijeda_sejak, total_jeda_menit, penyebab, ringkasan_solusi) FROM stdin;
1	PRC-0001	Seluruh cabang tidak bisa akses internet	Link utama down sejak beberapa menit lalu.	Telegram	1	1	high	baru	2	\N	2026-12-12 08:46:30.332646	\N	\N	\N	\N	0	\N	\N
2	PRC-0002	Latensi tinggi ke server aplikasi	Packet loss sekitar 20% pada jam sibuk.	WhatsApp	2	1	normal	in_progress	2	3	2026-12-11 06:58:30.350652	2026-12-11 07:18:30.350652	\N	\N	\N	0	\N	\N
4	PRC-0004	Konsultasi konfigurasi VLAN	Klien menanyakan pemisahan VLAN kantor dan tamu.	Telegram	1	2	low	selesai	2	3	2026-12-12 03:58:30.354499	2026-12-12 04:08:30.354499	2026-12-12 06:58:30.354499	\N	\N	0	\N	Dijelaskan skema VLAN 10 (kantor) dan VLAN 20 (tamu), dokumen konfigurasi dikirim.
6	PRC-0006	Ganti Config	Assalamu’alaikum warahmatullahi wabarakatuh, selamat malam rekan-rekan.\n\nBerikut informasi perkuliahan\nPertemuan ke-12\nMata Kuliah: Incident Response\nDosen Pengampu: Tubagus Rizky Dharmawan, S.T., M.Sc.\nJadwal Reguler: Sabtu, 10.00–12.30 WIB\nRuang Kelas: Offline – Ruang B1-101\n\nMateri Pertemuan 12:\nHandling and Responding Insider Threat\n\nCourse Outline:\nhttps://docs.google.com/spreadsheets/d/1aaSIYd4W5pMrlsboRWWw1Has2gJQWAIhdebMSVyvCAo/edit?usp=sharing\n\n\nMohon seluruh mahasiswa memantau grup secara berkala, karena informasi perkuliahan, materi, diskusi, pengumuman, dan penugasan disampaikan melalui grup ini.\n\nSee you in class	Telegram	2	2	normal	baru	1	\N	2026-12-12 11:36:21.504401	\N	\N	\N	\N	0	\N	\N
7	PRC-0007	mengubah password	adalah pokoknya	Email	2	2	high	baru	1	\N	2026-12-14 18:09:51.487158	\N	\N	\N	\N	0	\N	\N
3	PRC-0003	Permintaan akses VPN karyawan baru	Mohon dibuatkan akun VPN untuk 2 karyawan.	Email	3	2	low	selesai	2	4	2026-12-12 07:58:30.352573	2026-12-12 08:08:30.352573	2026-12-14 18:10:41.791981	\N	\N	0	\N	selesai
9	PRC-0009	ngubah ip	ertyuiuyrgrggthy	Telegram	3	2	normal	selesai	1	2	2026-12-15 10:48:08.266831	2026-12-15 10:48:08.324237	2026-12-15 10:48:46.943233	\N	\N	0	dsgvfsjf	sjnskj
\.


--
-- Data for Name: tiket_riwayat; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.tiket_riwayat (id, id_tiket, id_pengguna, aksi, status_lama, status_baru, keterangan, waktu) FROM stdin;
1	1	2	dibuat	\N	baru	Tiket dibuat dari laporan Telegram	2026-12-12 08:46:30.332646
2	2	2	dibuat	\N	baru	Tiket dibuat dari laporan WhatsApp	2026-12-11 06:58:30.350652
3	3	2	dibuat	\N	baru	Tiket dibuat dari laporan Email	2026-12-12 07:58:30.352573
4	4	2	dibuat	\N	baru	Tiket dibuat dari laporan Telegram	2026-12-12 03:58:30.354499
6	2	2	engineer_diassign	baru	in_progress	Engineer ditugaskan	2026-12-11 07:18:30.350652
7	3	2	engineer_diassign	baru	in_progress	Engineer ditugaskan	2026-12-12 08:08:30.352573
8	4	2	engineer_diassign	baru	selesai	Engineer ditugaskan	2026-12-12 04:08:30.354499
10	6	1	dibuat	\N	baru	Tiket dibuat	2026-12-12 11:36:21.504401
11	7	1	dibuat	\N	baru	Tiket dibuat	2026-12-14 18:09:51.487158
12	3	1	status_diubah	in_progress	selesai	Selesai: selesai	2026-12-14 18:10:41.896104
16	9	1	dibuat	\N	baru	Tiket dibuat	2026-12-15 10:48:08.266831
17	9	1	engineer_diassign	baru	in_progress	Di-assign saat pembuatan tiket ke Budi Santoso	2026-12-15 10:48:08.430489
18	9	1	status_diubah	in_progress	selesai	Selesai: sjnskj	2026-12-15 10:48:47.156526
\.


--
-- Data for Name: troubleshooting; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.troubleshooting (id, id_tiket, id_kategori, id_penulis, judul, gejala, langkah, solusi, dibuat) FROM stdin;
1	4	2	3	Memisahkan jaringan tamu dengan VLAN	Perangkat tamu dapat mengakses server internal.	1) Buat VLAN 20 untuk tamu. 2) Atur trunk port ke switch. 3) Pasang ACL blok VLAN 20 ke subnet server.	Akses tamu hanya ke internet; server internal tidak terjangkau.	2026-12-12 08:58:30.393036
2	1	1	3	Pemeriksaan koneksi jaringan cabang	Koneksi jaringan cabang tidak dapat digunakan.	Periksa koneksi fisik, perangkat jaringan, dan konfigurasi IP.	Perbaiki koneksi atau konfigurasi jaringan yang bermasalah.	2026-12-17 13:21:39.138367
3	2	1	4	Penanganan latensi server	Akses aplikasi mengalami keterlambatan.	Periksa penggunaan bandwidth dan respons server.	Lakukan optimasi jaringan dan pemantauan server.	2026-12-17 13:21:39.138367
4	6	2	11	Pemeriksaan konfigurasi perangkat	Konfigurasi perangkat tidak berjalan sesuai harapan.	Periksa konfigurasi dan bandingkan dengan konfigurasi sebelumnya.	Sesuaikan konfigurasi berdasarkan kebutuhan jaringan.	2026-12-17 13:21:39.138367
5	9	2	3	Penanganan perubahan alamat IP	Perangkat mengalami masalah setelah perubahan alamat IP.	Periksa alamat IP, subnet mask, gateway, dan DNS.	Perbaiki konfigurasi IP agar sesuai dengan jaringan.	2026-12-17 13:21:39.138367
\.


--
-- Data for Name: tukar_shift; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.tukar_shift (id, id_jadwal, id_pemohon, id_pengganti, alasan, status, disetujui_oleh, dibuat) FROM stdin;
1	1	3	4	Ada keperluan pribadi.	diajukan	\N	2026-12-17 13:21:46.173329
2	2	4	2	Memerlukan pertukaran jadwal.	diajukan	\N	2026-12-17 13:21:46.173329
3	3	2	3	Ada keperluan keluarga.	diajukan	\N	2026-12-17 13:21:46.173329
4	5	11	4	Penyesuaian jadwal kerja.	diajukan	\N	2026-12-17 13:21:46.173329
5	6	4	11	Ada keperluan mendadak.	diajukan	\N	2026-12-17 13:21:46.173329
\.


--
-- Name: client_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.client_id_seq', 5, true);


--
-- Name: handover_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.handover_id_seq', 6, true);


--
-- Name: handover_tiket_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.handover_tiket_id_seq', 5, true);


--
-- Name: jadwal_shift_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.jadwal_shift_id_seq', 6, true);


--
-- Name: kategori_tiket_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.kategori_tiket_id_seq', 15, true);


--
-- Name: pengguna_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.pengguna_id_seq', 13, true);


--
-- Name: seq_kode_tiket; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.seq_kode_tiket', 10, true);


--
-- Name: shift_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.shift_id_seq', 5, true);


--
-- Name: tiket_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tiket_id_seq', 10, true);


--
-- Name: tiket_riwayat_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tiket_riwayat_id_seq', 23, true);


--
-- Name: troubleshooting_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.troubleshooting_id_seq', 5, true);


--
-- Name: tukar_shift_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tukar_shift_id_seq', 5, true);


--
-- Name: client client_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client
    ADD CONSTRAINT client_pkey PRIMARY KEY (id);


--
-- Name: handover handover_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover
    ADD CONSTRAINT handover_pkey PRIMARY KEY (id);


--
-- Name: handover_tiket handover_tiket_id_handover_id_tiket_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover_tiket
    ADD CONSTRAINT handover_tiket_id_handover_id_tiket_key UNIQUE (id_handover, id_tiket);


--
-- Name: handover_tiket handover_tiket_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover_tiket
    ADD CONSTRAINT handover_tiket_pkey PRIMARY KEY (id);


--
-- Name: jadwal_shift jadwal_shift_id_pengguna_tanggal_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jadwal_shift
    ADD CONSTRAINT jadwal_shift_id_pengguna_tanggal_key UNIQUE (id_pengguna, tanggal);


--
-- Name: jadwal_shift jadwal_shift_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jadwal_shift
    ADD CONSTRAINT jadwal_shift_pkey PRIMARY KEY (id);


--
-- Name: kategori_tiket kategori_tiket_jenis_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.kategori_tiket
    ADD CONSTRAINT kategori_tiket_jenis_key UNIQUE (jenis);


--
-- Name: kategori_tiket kategori_tiket_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.kategori_tiket
    ADD CONSTRAINT kategori_tiket_pkey PRIMARY KEY (id);


--
-- Name: pengguna pengguna_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pengguna
    ADD CONSTRAINT pengguna_pkey PRIMARY KEY (id);


--
-- Name: pengguna pengguna_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pengguna
    ADD CONSTRAINT pengguna_username_key UNIQUE (username);


--
-- Name: shift shift_nama_shift_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.shift
    ADD CONSTRAINT shift_nama_shift_key UNIQUE (nama_shift);


--
-- Name: shift shift_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.shift
    ADD CONSTRAINT shift_pkey PRIMARY KEY (id);


--
-- Name: tiket tiket_kode_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket
    ADD CONSTRAINT tiket_kode_key UNIQUE (kode);


--
-- Name: tiket tiket_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket
    ADD CONSTRAINT tiket_pkey PRIMARY KEY (id);


--
-- Name: tiket_riwayat tiket_riwayat_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket_riwayat
    ADD CONSTRAINT tiket_riwayat_pkey PRIMARY KEY (id);


--
-- Name: troubleshooting troubleshooting_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.troubleshooting
    ADD CONSTRAINT troubleshooting_pkey PRIMARY KEY (id);


--
-- Name: tukar_shift tukar_shift_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tukar_shift
    ADD CONSTRAINT tukar_shift_pkey PRIMARY KEY (id);


--
-- Name: idx_jadwal_tanggal; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_jadwal_tanggal ON public.jadwal_shift USING btree (tanggal);


--
-- Name: idx_riwayat_tiket; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_riwayat_tiket ON public.tiket_riwayat USING btree (id_tiket);


--
-- Name: idx_tiket_client; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_tiket_client ON public.tiket USING btree (id_client);


--
-- Name: idx_tiket_engineer; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_tiket_engineer ON public.tiket USING btree (id_engineer);


--
-- Name: idx_tiket_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_tiket_status ON public.tiket USING btree (status);


--
-- Name: handover handover_id_pembuat_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover
    ADD CONSTRAINT handover_id_pembuat_fkey FOREIGN KEY (id_pembuat) REFERENCES public.pengguna(id);


--
-- Name: handover handover_id_penerima_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover
    ADD CONSTRAINT handover_id_penerima_fkey FOREIGN KEY (id_penerima) REFERENCES public.pengguna(id);


--
-- Name: handover handover_id_shift_asal_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover
    ADD CONSTRAINT handover_id_shift_asal_fkey FOREIGN KEY (id_shift_asal) REFERENCES public.shift(id);


--
-- Name: handover handover_id_shift_tujuan_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover
    ADD CONSTRAINT handover_id_shift_tujuan_fkey FOREIGN KEY (id_shift_tujuan) REFERENCES public.shift(id);


--
-- Name: handover_tiket handover_tiket_id_handover_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover_tiket
    ADD CONSTRAINT handover_tiket_id_handover_fkey FOREIGN KEY (id_handover) REFERENCES public.handover(id) ON DELETE CASCADE;


--
-- Name: handover_tiket handover_tiket_id_tiket_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.handover_tiket
    ADD CONSTRAINT handover_tiket_id_tiket_fkey FOREIGN KEY (id_tiket) REFERENCES public.tiket(id);


--
-- Name: jadwal_shift jadwal_shift_id_pengguna_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jadwal_shift
    ADD CONSTRAINT jadwal_shift_id_pengguna_fkey FOREIGN KEY (id_pengguna) REFERENCES public.pengguna(id) ON DELETE CASCADE;


--
-- Name: jadwal_shift jadwal_shift_id_shift_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jadwal_shift
    ADD CONSTRAINT jadwal_shift_id_shift_fkey FOREIGN KEY (id_shift) REFERENCES public.shift(id);


--
-- Name: pengguna pengguna_disetujui_oleh_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pengguna
    ADD CONSTRAINT pengguna_disetujui_oleh_fkey FOREIGN KEY (disetujui_oleh) REFERENCES public.pengguna(id);


--
-- Name: tiket tiket_id_client_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket
    ADD CONSTRAINT tiket_id_client_fkey FOREIGN KEY (id_client) REFERENCES public.client(id);


--
-- Name: tiket tiket_id_engineer_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket
    ADD CONSTRAINT tiket_id_engineer_fkey FOREIGN KEY (id_engineer) REFERENCES public.pengguna(id);


--
-- Name: tiket tiket_id_kategori_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket
    ADD CONSTRAINT tiket_id_kategori_fkey FOREIGN KEY (id_kategori) REFERENCES public.kategori_tiket(id);


--
-- Name: tiket tiket_id_pembuat_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket
    ADD CONSTRAINT tiket_id_pembuat_fkey FOREIGN KEY (id_pembuat) REFERENCES public.pengguna(id);


--
-- Name: tiket_riwayat tiket_riwayat_id_pengguna_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket_riwayat
    ADD CONSTRAINT tiket_riwayat_id_pengguna_fkey FOREIGN KEY (id_pengguna) REFERENCES public.pengguna(id);


--
-- Name: tiket_riwayat tiket_riwayat_id_tiket_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tiket_riwayat
    ADD CONSTRAINT tiket_riwayat_id_tiket_fkey FOREIGN KEY (id_tiket) REFERENCES public.tiket(id) ON DELETE CASCADE;


--
-- Name: troubleshooting troubleshooting_id_kategori_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.troubleshooting
    ADD CONSTRAINT troubleshooting_id_kategori_fkey FOREIGN KEY (id_kategori) REFERENCES public.kategori_tiket(id);


--
-- Name: troubleshooting troubleshooting_id_penulis_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.troubleshooting
    ADD CONSTRAINT troubleshooting_id_penulis_fkey FOREIGN KEY (id_penulis) REFERENCES public.pengguna(id);


--
-- Name: troubleshooting troubleshooting_id_tiket_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.troubleshooting
    ADD CONSTRAINT troubleshooting_id_tiket_fkey FOREIGN KEY (id_tiket) REFERENCES public.tiket(id) ON DELETE SET NULL;


--
-- Name: tukar_shift tukar_shift_disetujui_oleh_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tukar_shift
    ADD CONSTRAINT tukar_shift_disetujui_oleh_fkey FOREIGN KEY (disetujui_oleh) REFERENCES public.pengguna(id);


--
-- Name: tukar_shift tukar_shift_id_jadwal_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tukar_shift
    ADD CONSTRAINT tukar_shift_id_jadwal_fkey FOREIGN KEY (id_jadwal) REFERENCES public.jadwal_shift(id) ON DELETE CASCADE;


--
-- Name: tukar_shift tukar_shift_id_pemohon_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tukar_shift
    ADD CONSTRAINT tukar_shift_id_pemohon_fkey FOREIGN KEY (id_pemohon) REFERENCES public.pengguna(id);


--
-- Name: tukar_shift tukar_shift_id_pengganti_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tukar_shift
    ADD CONSTRAINT tukar_shift_id_pengganti_fkey FOREIGN KEY (id_pengganti) REFERENCES public.pengguna(id);


--
-- PostgreSQL database dump complete
--

\unrestrict VquomtxY2ElKgj6ByaRRhEgzwur6kbKEm83RvUJwQlkbRx8is5IxxuyLRQcaAqx

