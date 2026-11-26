# BLACKSMITH WORKSHOP
### RPG Crafting & Fusion System

## 1. Deskripsi Program

Blacksmith Workshop merupakan aplikasi desktop berbasis Java yang mengimplementasikan sistem crafting atau pembuatan item seperti yang terdapat pada game RPG. Aplikasi ini memungkinkan pemain untuk melihat bahan crafting, melihat resep item, serta membuat item baru dengan menggunakan bahan yang tersedia di dalam inventory.

Program ini dibuat untuk menerapkan konsep Java GUI, Database, JDBC, dan Multithreading. Proses crafting menggunakan database transaction sehingga perubahan data bahan dan hasil crafting dapat dilakukan secara konsisten.

## 2. Teknologi yang Digunakan

- **Bahasa Pemrograman:** Java
- **GUI:** Java Swing
- **Database:** MySQL
- **Database Management:** Laragon dan HeidiSQL
- **Database Connector:** MySQL Connector/J (JDBC)
- **IDE:** VS Code

## 3. Fitur Program

1. **Material Inventory**  
   Menampilkan daftar bahan crafting yang dimiliki pemain beserta jumlahnya.

2. **Recipe Catalog**  
   Menampilkan daftar resep item yang dapat dibuat beserta bahan yang dibutuhkan.

3. **Crafting System**  
   Memungkinkan pemain membuat item berdasarkan resep yang tersedia dan jumlah bahan yang dimiliki.

4. **Player Inventory**  
   Menampilkan item yang berhasil dibuat melalui proses crafting.

5. **Database Transaction**  
   Menggunakan COMMIT dan ROLLBACK untuk memastikan perubahan data bahan dan hasil crafting berjalan secara konsisten. Jika proses crafting gagal, perubahan dapat dibatalkan.

6. **Multithreading**  
   Proses crafting dijalankan menggunakan thread terpisah agar GUI tidak mengalami freezing selama proses berlangsung.

7. **Progress Indicator**  
   Menampilkan indikator proses ketika item sedang ditempa.

## 4. Struktur Folder

```text
BlacksmithWorkshop/
│
├── .vscode/
│   └── settings.json
│
├── lib/
│   └── mysql-connector-j.jar
│
├── src/
│   ├── Main.java
│   ├── DBConnection.java
│   ├── Recipe.java
│   ├── BlacksmithDAO.java
│   └── BlacksmithFrame.java
│
├── database.sql
└── README.md
```

## 5. Database

Program menggunakan database MySQL dengan nama `blacksmith_workshop`.

Database terdiri dari lima tabel:

| Nama Tabel | Fungsi |
|---|---|
| materials | Menyimpan data bahan crafting dan jumlahnya |
| recipes | Menyimpan daftar resep item |
| recipe_materials | Menyimpan kebutuhan bahan untuk setiap resep |
| player_inventory | Menyimpan item yang berhasil dibuat |
| crafting_history | Menyimpan riwayat proses crafting |

## 6. Konfigurasi Koneksi Database

Koneksi database diatur melalui file `DBConnection.java`.

Contoh konfigurasi:

```java
private static final String URL =
    "jdbc:mysql://localhost:3306/blacksmith_workshop?useSSL=false&serverTimezone=UTC";

private static final String USER = "root";
private static final String PASSWORD = "";
```

Sesuaikan URL, username, password, dan port dengan konfigurasi MySQL pada Laragon.

Pastikan MySQL Connector/J sudah dimasukkan ke dalam folder `lib` agar Java dapat terhubung dengan database.

## 7. Penerapan Thread dan Database Transaction

### Database Transaction

Pada proses crafting, program menggunakan database transaction untuk mengelola perubahan data.

Contoh proses pembuatan Dragon Sword membutuhkan:
- 3 Iron Ore
- 1 Fire Gem

Jika bahan mencukupi, program akan mengurangi jumlah bahan, menambahkan Dragon Sword ke player inventory, dan menyimpan riwayat crafting.

Jika terjadi kegagalan pada salah satu proses, program menjalankan ROLLBACK agar perubahan yang belum berhasil tidak tersimpan sebagian.

### Multithreading

Multithreading diterapkan agar proses crafting tidak menghambat interaksi pengguna dengan GUI.

Proses database dijalankan pada thread terpisah, sedangkan pembaruan tampilan GUI dilakukan menggunakan `SwingUtilities.invokeLater()`.

Dengan demikian, aplikasi tetap responsif selama proses crafting berlangsung.

## 8. Screenshot

### Tampilan Utama Program
![Tampilan utama Blacksmith Workshop](screenshot/screenshot1.png)

### Tampilan Berhasil Crafting
![Tampilan hasil](screenshot/screenshot2.png)

### Tampilan Hasil Crafting
![Tampilan Hasil Crafting](screenshot/screenshot3.png)

### Tampilan Gagal Crafting
![Tampilan Gagal Crafting](screenshot/screenshot4.png)
