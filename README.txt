PRACNET-NOC
Aplikasi desktop Java Swing untuk pengelolaan tiket dan operasional Network Operations Center.

STRUKTUR PROJECT
- src/model: model domain dan aturan bisnis tiket.
- src/dao: interface dan implementasi DAO per tanggung jawab tabel.
- src/ui: LoginFrame, DashboardFrame, dan tema Swing yang sudah ada.
- src/util: koneksi PostgreSQL dan ekspor PDF tiket.
- src/assets: aset visual aplikasi.
- database/01_schema_dan_seed.sql: dump PostgreSQL sumber yang disediakan untuk project ini.

MODUL YANG TERSEDIA
- Login, registrasi, dan manajemen pengguna.
- Dashboard dan manajemen tiket.
- Master client dan kategori tiket.
- Assignment engineer, riwayat tiket, dan troubleshooting.
- Jadwal shift, pertukaran shift, handover, dan handover tiket.
- Laporan / ekspor PDF tiket.

DATABASE POSTGRESQL
- Aplikasi menggunakan database PostgreSQL dbpracnet secara default.
- Database yang digunakan harus mengikuti tabel dan constraint pada database/01_schema_dan_seed.sql.
- Tabel kategori_tiket hanya menggunakan kolom id dan jenis. Aplikasi mengambil daftar kategori dari database.
- Tabel tiket menyimpan kategori melalui tiket.id_kategori yang berelasi ke kategori_tiket.id.
- Tidak ada migrasi skema, reset data, atau penghapusan data yang dijalankan oleh aplikasi.

PENTING UNTUK DATABASE YANG SUDAH ADA
- Jangan menjalankan ulang dump database/01_schema_dan_seed.sql pada database aktif yang sudah berisi data; dump berisi perintah pembuatan objek dan pemuatan data.
- Aplikasi hanya membaca dan menulis data melalui DAO sesuai struktur database. Aplikasi tidak mengubah definisi tabel atau constraint.
- Konfigurasikan koneksi melalui environment variable PRACNET_DB_URL, PRACNET_DB_USER, dan PRACNET_DB_PASSWORD. Jika tidak diatur, aplikasi memakai default lokal yang sudah ada pada KoneksiDB.java.

MENJALANKAN APLIKASI
- Gunakan Java 17.
- Buka folder yang berisi pom.xml sebagai Maven project di IntelliJ IDEA.
- Muat dependency dari pom.xml: FlatLaf 3.6.2 dan PostgreSQL JDBC 42.7.8.
- Jalankan kelas ui.LoginFrame.
- Pastikan PostgreSQL aktif dan konfigurasi koneksi mengarah ke database yang benar.
