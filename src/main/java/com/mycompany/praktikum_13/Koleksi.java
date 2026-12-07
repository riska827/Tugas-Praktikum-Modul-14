package com.mycompany.praktikum_13;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Koleksi implements Serializable {
    private static final long serialVersionUID = 1L;
    
    protected String judul;
    protected String pengarang;
    protected int tahunTerbit;
    
    public static int totalKoleksiBerhasilDibuat = 0;
    
    public Koleksi(String judul, String pengarang, int tahunTerbit) throws Exception {
        if (tahunTerbit <= 0) {
            throw new Exception("Tahun terbit tidak valid (tidak boleh nol atau negatif)!");
        }
        this.judul = judul;
        this.pengarang = pengarang;
        this.tahunTerbit = tahunTerbit;
        totalKoleksiBerhasilDibuat++;
    }
    
    public String getJudul() { return this.judul; }
    public int getTahunTerbit() { return this.tahunTerbit; }
    
    public void tampilkanInfo() {
        System.out.printf("Judul: %-20s | Pengarang/Penerbit: %-15s | Tahun: %d%n", 
                          this.judul, this.pengarang, this.tahunTerbit);
    }
    
    public void caraPinjam() {
        System.out.println("Barang dipinjam secara fisik ke meja administrasi.");
    }

    public String getInfoTeks() {
        return String.format("Judul: %s | Pengarang/Penerbit: %s | Tahun: %d",
            this.judul, this.pengarang, this.tahunTerbit);
    }
    
    public abstract void hitungDendaKeterlambatan();
    
protected String kategori = "Umum";
protected LocalDate tanggalMasuk;
protected String sinopsis = "-";
protected boolean tersedia = true;

public String getKategori() { return (kategori == null) ? "Umum" : kategori; }
public void setKategori(String kategori) { this.kategori = kategori; }

public LocalDate getTanggalMasuk() { return tanggalMasuk; }
public void setTanggalMasuk(LocalDate tanggalMasuk) { this.tanggalMasuk = tanggalMasuk; }

public String getSinopsis() { return (sinopsis == null || sinopsis.isBlank()) ? "-" : sinopsis; }
public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }

public boolean isTersedia() { return tersedia; }
public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

public String getDetailLengkap() {
    String tgl = (tanggalMasuk != null) ? tanggalMasuk.toString() : "-";
    String status = tersedia ? "Tersedia untuk dipinjam" : "Tidak tersedia / Referensi";
    return getInfoTeks()
            + "\nKategori      : " + getKategori()
            + "\nTanggal Masuk : " + tgl
            + "\nStatus        : " + status
            + "\nSinopsis      : " + getSinopsis();
}
}
