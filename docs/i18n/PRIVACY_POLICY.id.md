# Kebijakan Privasi — Coupesmith

**Terakhir Diperbarui:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Paket:** `com.northfield.coupesmith`

## 1. Privasi Berbasis-Lokal
Coupesmith bekerja 100% offline untuk penyeimbangan koktail, pencocokan botol bar rumahan, penskalaan batch, dan perhitungan Super-Juice. Semua resep, spesifikasi kustom, dan inventaris botol disimpan secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Coupesmith berisi **tidak ada SDK periklanan pihak ketiga** dan **tidak ada pelacak analitik perilaku**.

## 2. Sinkronisasi Cloud Opsional & Pemindai Rak AI (Pro)
- **Masuk Google & Sinkronisasi Cloud Firestore (Opsional):** Hanya diaktifkan jika Anda memilih untuk masuk dari Hub Sinkronisasi & AI. Inventaris bar dan spesifikasi kustom Anda disimpan di ruang kerja Firestore terisolasi penyewa Anda (`fleet-04-maani` / `coupe-smith`) semata-mata untuk disinkronkan di seluruh perangkat Anda.
- **Pemindai Foto Rak Bar Belakang AI (Opsional):** Saat Anda memilih foto rak melalui Pemilih Foto Android tanpa-izin dan memicu pemindaian, gambar yang dipilih dikirimkan dengan aman ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengidentifikasi botol dan mengembalikan spesifikasi koktail terstruktur. Gambar tidak disimpan secara permanen oleh Coupesmith.
- **Penagihan Google Play:** Langganan dan pembukaan seumur hidup diproses langsung oleh Google Play. Coupesmith tidak pernah mengakses atau menyimpan detail kartu pembayaran Anda.

## 3. Izin
Coupesmith meminta nol izin runtime sensitif (tanpa akses kamera, kontak, atau lokasi).

## 4. Penghapusan Data & Kontak
Anda dapat keluar dan menghapus data aplikasi lokal kapan saja dari Pengaturan Android, atau meminta penghapusan catatan cloud yang disinkronkan dengan mengirim email ke `maanindersinghsidhu@gmail.com`.
