package com.mycompany.praktikum_13;

import java.time.LocalDate;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.*;

public class DashboardController {

    private Perpustakaan perpusUnila;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    // TOP & BOTTOM
    @FXML private Label lblJudulPerpus;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // TAB 1: KOLEKSI
    @FXML private ToggleGroup tgJenisKoleksi;
    @FXML private RadioButton rbBukuCetak;
    @FXML private RadioButton rbEBook;
    @FXML private RadioButton rbMajalah;
    @FXML private TextField tfJudul;
    @FXML private Label lblErrorJudul;
    @FXML private TextField tfPengarang;
    @FXML private Label lblErrorPengarang;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private TextField tfTahun;
    @FXML private Label lblErrorTahun;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taSinopsis;
    @FXML private CheckBox chkTersedia;
    @FXML private TextField tfCariKoleksi;
    @FXML private ListView<String> lvKoleksi;

    // TAB 2: ANGGOTA
    @FXML private TextField tfNpm;
    @FXML private Label lblErrorNpm;
    @FXML private TextField tfNamaAnggota;
    @FXML private Label lblErrorNamaAnggota;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvAnggota;

    // TAB 3: PEMINJAMAN & LOG
    @FXML private TextField tfNpmPinjam;
    @FXML private ComboBox<String> cbPilihKoleksi;
    @FXML private DatePicker dpTanggalPinjam;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Teknologi", "Sains", "Sastra", "Bisnis", "Referensi", "Umum");
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalPinjam.setValue(LocalDate.now());
    }

    public void initData(Perpustakaan perpus, String namaPetugas, Runnable onLogout) {
        this.perpusUnila = perpus;
        this.onLogoutCallback = onLogout;
        lblJudulPerpus.setText(perpusUnila.getNamaPerpus().toUpperCase());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbBukuCetak.isSelected()) {
            lblKhusus.setText("Jumlah Halaman:");
            tfKhusus.setPromptText("Contoh: 350");
        } else if (rbEBook.isSelected()) {
            lblKhusus.setText("Ukuran File (MB):");
            tfKhusus.setPromptText("Contoh: 15");
        } else {
            lblKhusus.setText("Edisi Majalah:");
            tfKhusus.setPromptText("Contoh: Edisi Nov 2026");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    @FXML
    private void handleAksiKoleksi(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahKoleksi".equals(sumber.getId())) {
            prosesTambahKoleksi();
        } else if ("btnResetKoleksi".equals(sumber.getId())) {
            resetFormKoleksi();
            lblStatusBar.setText("Form koleksi dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormKoleksi(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahKoleksi();
        }
    }

    private void prosesTambahKoleksi() {
        bersihkanErrorKoleksi();
        boolean isValid = true;

        String judul = tfJudul.getText().trim();
        String pengarang = tfPengarang.getText().trim();
        String kategori = cbKategori.getValue();
        String teksTahun = tfTahun.getText().trim();
        LocalDate tanggalMasuk = dpTanggalMasuk.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        if (judul.isEmpty()) {
            setErrorField(tfJudul, lblErrorJudul, "Judul wajib diisi.");
            isValid = false;
        } else if (judul.length() < 3) {
            setErrorField(tfJudul, lblErrorJudul, "Judul minimal terdiri dari 3 karakter.");
            isValid = false;
        }

        if (pengarang.isEmpty()) {
            setErrorField(tfPengarang, lblErrorPengarang, "Pengarang/penerbit wajib diisi.");
            isValid = false;
        }

        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Silakan pilih salah satu kategori.");
            isValid = false;
        }

        if (tanggalMasuk == null) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tanggalMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksTahun.isEmpty()) {
            setErrorField(tfTahun, lblErrorTahun, "Tahun terbit wajib diisi.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Koleksi Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        try {
            int tahun = Integer.parseInt(teksTahun);
            Koleksi koleksiBaru;

            if (rbBukuCetak.isSelected()) {
                int halaman = Integer.parseInt(teksKhusus);
                koleksiBaru = new BukuCetak(judul, pengarang, tahun, halaman);
            } else if (rbEBook.isSelected()) {
                int ukuranMB = Integer.parseInt(teksKhusus);
                koleksiBaru = new EBook(judul, pengarang, tahun, ukuranMB);
            } else {
                koleksiBaru = new Majalah(judul, pengarang, tahun, teksKhusus);
            }

            koleksiBaru.setKategori(kategori);
            koleksiBaru.setTanggalMasuk(tanggalMasuk);
            koleksiBaru.setSinopsis(taSinopsis.getText().trim());
            koleksiBaru.setTersedia(chkTersedia.isSelected());

            perpusUnila.tambahKoleksi(koleksiBaru);
            resetFormKoleksi();
            refreshSemuaTampilan();

            lblStatusBar.setText("Koleksi \"" + judul + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Koleksi berhasil ditambahkan ke " + perpusUnila.getNamaPerpus() + ".");
        } catch (NumberFormatException e) {
            setErrorField(tfTahun, lblErrorTahun, "Pastikan tahun & nilai numerik berupa angka bulat.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Tahun Terbit / Halaman / Ukuran MB hanya boleh diisi angka bulat.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfTahun, lblErrorTahun, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Nilai Di Luar Rentang", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Koleksi", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListKoleksi(tfCariKoleksi.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariKoleksi.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarKoleksi(MouseEvent event) {
        int idxList = lvKoleksi.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        Koleksi terpilih = perpusUnila.getKoleksiInt(indeksTampil.get(idxList));
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Koleksi",
                    terpilih.getJudul(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f). Gunakan tombol di bawah untuk Rating/Hapus.",
                    terpilih.getJudul(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Koleksi (Exact)", "Pencarian Judul Tepat",
                "Masukkan judul lengkap koleksi:", "");

        hasil.ifPresent(judulCari -> {
            if (judulCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Judul pencarian tidak boleh kosong.");
                return;
            }
            try {
                Koleksi ditemukan = perpusUnila.cariKoleksiObjek(judulCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Koleksi Ditemukan",
                        ditemukan.getJudul(), ditemukan.getDetailLengkap());
            } catch (KoleksiTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        try {
            int idxList = lvKoleksi.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu koleksi pada daftar sebelum memberi rating.");
            }
            Koleksi terpilih = perpusUnila.getKoleksiInt(indeksTampil.get(idxList));
            if (!(terpilih instanceof DapatDinilai)) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                        "Koleksi \"" + terpilih.getJudul() + "\" tidak menerapkan kontrak DapatDinilai (tidak dapat diberi rating).");
                return;
            }

            List<Integer> pilihanBintang = List.of(1, 2, 3, 4, 5);
            Optional<Integer> hasilRating = DialogHelper.tampilkanPilihan(
                    "Beri Rating Koleksi", "Ulasan untuk: " + terpilih.getJudul(),
                    "Pilih jumlah bintang (1-5):", 5, pilihanBintang);

            hasilRating.ifPresent(bintang -> {
                ((DapatDinilai) terpilih).beriRating(bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk \"" + terpilih.getJudul() + "\".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan",
                        "Terima kasih! Anda memberi bintang " + bintang + "/5 untuk \"" + terpilih.getJudul() + "\".");
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusKoleksi(ActionEvent event) {
        int idxList = lvKoleksi.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih koleksi yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        Koleksi target = perpusUnila.getKoleksiInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Koleksi: " + target.getJudul(),
                "Apakah Anda yakin ingin menghapus koleksi ini secara permanen?");

        if (setuju) {
            perpusUnila.hapusKoleksi(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Koleksi \"" + target.getJudul() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data koleksi berhasil dihapus.");
        }
    }

    // TAB 2: ANGGOTA
    @FXML
    private void handleAksiAnggota(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetAnggota".equals(sumber.getId())) {
            resetFormAnggota();
            return;
        }

        bersihkanErrorAnggota();
        boolean isValid = true;

        String npm = tfNpm.getText().trim();
        String nama = tfNamaAnggota.getText().trim();
        String email = tfEmail.getText().trim();

        if (npm.isEmpty()) {
            setErrorField(tfNpm, lblErrorNpm, "NPM wajib diisi.");
            isValid = false;
        } else if (!npm.matches("\\d{10}")) {
            setErrorField(tfNpm, lblErrorNpm, "NPM harus terdiri dari tepat 10 digit angka.");
            isValid = false;
        } else if (perpusUnila.isNpmTerdaftar(npm)) {
            setErrorField(tfNpm, lblErrorNpm, "NPM " + npm + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (cth: nama@unila.ac.id).");
            isValid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui tata tertib perpustakaan.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Anggota Gagal",
                    "Periksa kembali kolom NPM, Nama, Email, dan persetujuan tata tertib.");
            return;
        }

        perpusUnila.tambahAnggota(new Anggota(npm, nama, email));
        resetFormAnggota();
        refreshSemuaTampilan();
        lblStatusBar.setText("Anggota baru terdaftar: " + nama + " (" + npm + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Anggota " + nama + " berhasil didaftarkan ke HashMap perpustakaan.");
    }

    // TAB 3: PEMINJAMAN & LOG
    @FXML
    private void handleProsesPinjam(ActionEvent event) {
        String npm = tfNpmPinjam.getText().trim();
        int idxKoleksi = cbPilihKoleksi.getSelectionModel().getSelectedIndex();
        LocalDate tglPinjam = dpTanggalPinjam.getValue();

        if (npm.isEmpty() || idxKoleksi < 0 || tglPinjam == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi NPM peminjam, pilihan koleksi, dan tanggal peminjaman.");
            return;
        }

        Anggota peminjam = perpusUnila.getAnggota(npm);
        if (peminjam == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Anggota Tidak Ditemukan",
                    "NPM \"" + npm + "\" belum terdaftar. Daftarkan di tab Manajemen Anggota terlebih dahulu.");
            return;
        }

        Koleksi item = perpusUnila.getKoleksiInt(idxKoleksi);
        if (!item.isTersedia()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Koleksi Tidak Tersedia",
                    "Koleksi \"" + item.getJudul() + "\" berstatus tidak tersedia untuk dipinjam.");
            return;
        }

        String struk = TransaksiPeminjaman.prosesPinjamGUI(peminjam, item, tglPinjam);
        taLogTransaksi.setText(perpusUnila.bacaLogTransaksiTeks());
        lblStatusBar.setText("Transaksi peminjaman dicatat untuk " + peminjam.getNama() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Peminjaman",
                "Transaksi Berhasil", struk);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(perpusUnila.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    // TOOLBAR TOP
    @FXML
    private void handleUbahNamaPerpus(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Perpustakaan", "Pembaruan Identitas Sistem",
                "Masukkan nama perpustakaan baru:", perpusUnila.getNamaPerpus());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama perpustakaan minimal 3 karakter.");
            } else {
                perpusUnila.setNamaPerpus(namaBaru.trim());
                lblJudulPerpus.setText(perpusUnila.getNamaPerpus().toUpperCase());
                lblStatusBar.setText("Nama perpustakaan diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        perpusUnila.simpanDataKeFile();
        lblStatusBar.setText("Data perpustakaan berhasil disimpan ke data_perpustakaan.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data koleksi dan anggota telah diserialisasi ke data_perpustakaan.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            perpusUnila.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListKoleksi(tfCariKoleksi.getText());

        lvAnggota.getItems().clear();
        for (Anggota a : perpusUnila.getDaftarAnggota()) {
            lvAnggota.getItems().add(a.getNpm() + " - " + a.getNama() + " (" + a.getEmail() + ")");
        }

        cbPilihKoleksi.getItems().clear();
        for (Koleksi k : perpusUnila.getDaftarKoleksi()) {
            cbPilihKoleksi.getItems().add(k.getJudul() + " (" + k.getKategori() + ")");
        }

        taLogTransaksi.setText(perpusUnila.bacaLogTransaksiTeks());
        lblStatistik.setText("Koleksi: " + perpusUnila.getJumlahKoleksi() + " | Anggota: " + perpusUnila.getJumlahAnggota());
    }

    private void muatListKoleksi(String filter) {
        lvKoleksi.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<Koleksi> semua = perpusUnila.getDaftarKoleksi();

        for (int i = 0; i < semua.size(); i++) {
            Koleksi k = semua.get(i);
            if (kunci.isEmpty() || k.getJudul().toLowerCase().contains(kunci)) {
                lvKoleksi.getItems().add((indeksTampil.size() + 1) + ". " + k.getInfoTeks() + " [" + k.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorKoleksi() {
        tfJudul.setStyle(""); lblErrorJudul.setText("");
        tfPengarang.setStyle(""); lblErrorPengarang.setText("");
        cbKategori.setStyle(""); lblErrorKategori.setText("");
        tfTahun.setStyle(""); lblErrorTahun.setText("");
        dpTanggalMasuk.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus.setStyle(""); lblErrorKhusus.setText("");
    }

    private void resetFormKoleksi() {
        bersihkanErrorKoleksi();
        rbBukuCetak.setSelected(true);
        handlePilihJenis(null);
        tfJudul.clear();
        tfPengarang.clear();
        cbKategori.setValue(null);
        tfTahun.clear();
        dpTanggalMasuk.setValue(LocalDate.now());
        tfKhusus.clear();
        taSinopsis.clear();
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorAnggota() {
        tfNpm.setStyle(""); lblErrorNpm.setText("");
        tfNamaAnggota.setStyle(""); lblErrorNamaAnggota.setText("");
        tfEmail.setStyle(""); lblErrorEmail.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormAnggota() {
        bersihkanErrorAnggota();
        tfNpm.clear();
        tfNamaAnggota.clear();
        tfEmail.clear();
        chkSetujuAturan.setSelected(false);
    }
}