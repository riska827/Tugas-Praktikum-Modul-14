package com.mycompany.praktikum_13;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiPeminjaman {
    public static void prosesPinjam(Anggota anggota, Koleksi koleksi) {
        prosesPinjamGUI(anggota, koleksi, LocalDate.now());
    }

    public static String prosesPinjamGUI(Anggota anggota, Koleksi koleksi, LocalDate tanggalPinjam) {
        StringBuilder struk = new StringBuilder();
        struk.append("Peminjam : ").append(anggota.getNama()).append(" (").append(anggota.getNpm()).append(")\n");
        struk.append("Item     : ").append(koleksi.getJudul()).append("\n");
        struk.append("Tanggal  : ").append(tanggalPinjam).append("\n");
        struk.append("Status   : Berhasil dicatat di sistem.\n");

        if (koleksi instanceof DapatDipinjam) {
            ((DapatDipinjam) koleksi).prosesPinjamFisik();
            struk.append("Catatan  : Koleksi fisik wajib diserahkan di meja administrasi.");
        } else {
            struk.append("Catatan  : Koleksi digital diakses langsung melalui aplikasi.");
        }

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "[" + tanggalPinjam + "] Peminjam: " + anggota.getNama()
                    + " (" + anggota.getNpm() + ") | Item: " + koleksi.getJudul() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }
        return struk.toString();
    }
}