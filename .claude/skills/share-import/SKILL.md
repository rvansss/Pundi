---
name: share-import
description: Panduan Share-to-Pundi (ADR-006): intent ACTION_SEND, OCR ML Kit di perangkat, parser per format, tingkat keyakinan, aturan privasi. Gunakan saat mengerjakan impor bukti transaksi.
---

# Share-to-Pundi

Alur: Bagikan dari aplikasi bank/e-wallet → Pundi menerima `ACTION_SEND` → baca di perangkat → Konfirmasi 1 ketukan → tersimpan.

Manifest:
```xml
<activity android:name=".importer.ShareReceiverActivity" android:exported="true"
    android:theme="@style/Theme.Pundi.Translucent">
    <intent-filter>
        <action android:name="android.intent.action.SEND" />
        <category android:name="android.intent.category.DEFAULT" />
        <data android:mimeType="text/plain" />
        <data android:mimeType="image/*" />
    </intent-filter>
</activity>
```

Keyakinan: ≥ 90% boleh simpan otomatis (jika pengguna mengaktifkan); 50–89% → Konfirmasi; < 50% atau gagal → "Bukti Tidak Terbaca" (isi manual).

Larangan: SMS, notifikasi, accessibility, kredensial, unggah gambar ke server, menyimpan nomor rekening/kartu/referensi. Data uji hanya sintetis.

Golden test: tiap format punya file teks sintetis di `app/src/test/resources/receipts/<format>.txt` dan hasil yang diharapkan di test.
