package com.mycompany.praktikum_13;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Praktikum_13 extends Application {

    private Perpustakaan perpusUnila;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarKoleksi;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi objek Perpustakaan & muat data lama
        perpusUnila = new Perpustakaan("Smart Library Unila");
        perpusUnila.bukaPerpustakaan();
        perpusUnila.muatDataDariFile();

        // Data awal bawaan jika koleksi masih kosong
        if (perpusUnila.getJumlahKoleksi() == 0) {
            try {
                perpusUnila.tambahKoleksi(new BukuCetak("Pembelajaran Java", "Suryani", 2023, 250));
                perpusUnila.tambahKoleksi(new EBook("Struktur Data", "Khatimah", 2022, 15));
                perpusUnila.tambahKoleksi(new Majalah("Tech Trends", "Admin", 2026, "Edisi Januari"));

                perpusUnila.tambahAnggota(new Anggota("2517051006", "Riska Febriani"));
                perpusUnila.tambahAnggota(new Anggota("2517051057", "Khairun Nisa"));
            } catch (Exception e) {
                System.out.println("Gagal memuat data awal: " + e.getMessage());
            }
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Pengaturan Stage (Window)
        primaryStage.setTitle("Smart Library - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Otomatis simpan data saat window ditutup [X]
        primaryStage.setOnCloseRequest(event -> {
            perpusUnila.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    // SCENE 1: HALAMAN LOGIN (VBox, GridPane, HBox)
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("SMART LIBRARY UNILA");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 300);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanKoleksi();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Smart Library - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(820);
                primaryStage.setMinHeight(540);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // 1. ActionEvent
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        // 2. MouseEvent (Hover)
        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        // 3. KeyEvent (Shortcut ESC)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    // SCENE 2: DASHBOARD UTAMA (BorderPane, HBox, VBox, GridPane)
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // TOP: Navbar
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("SMART LIBRARY - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // LEFT: Sidebar
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar koleksi untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // CENTER: Form & Daftar Koleksi
        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Koleksi Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridKoleksi = new GridPane();
        gridKoleksi.setHgap(10);
        gridKoleksi.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Buku Cetak", "E-Book", "Majalah");
        cbJenis.setValue("Buku Cetak");
        cbJenis.setPrefWidth(220);

        TextField tfJudul = new TextField();
        tfJudul.setPromptText("Contoh: Pemrograman Java");
        tfJudul.setPrefWidth(220);

        TextField tfPengarang = new TextField();
        tfPengarang.setPromptText("Nama pengarang / penerbit");

        TextField tfTahun = new TextField();
        tfTahun.setPromptText("Contoh: 2025");

        Label lblKhusus = new Label("Jumlah Halaman:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 350");

        Button btnTambah = new Button("Tambah Koleksi");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridKoleksi.add(new Label("Jenis Koleksi:"), 0, 0);
        gridKoleksi.add(cbJenis, 1, 0);
        gridKoleksi.add(new Label("Judul:"), 0, 1);
        gridKoleksi.add(tfJudul, 1, 1);
        gridKoleksi.add(new Label("Pengarang/Penerbit:"), 0, 2);
        gridKoleksi.add(tfPengarang, 1, 2);
        gridKoleksi.add(new Label("Tahun Terbit:"), 0, 3);
        gridKoleksi.add(tfTahun, 1, 3);
        gridKoleksi.add(lblKhusus, 0, 4);
        gridKoleksi.add(tfKhusus, 1, 4);
        gridKoleksi.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik judul buku untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Koleksi:"), tfCari);

        taDaftarKoleksi = new TextArea();
        taDaftarKoleksi.setEditable(false);
        taDaftarKoleksi.setPrefRowCount(8);
        taDaftarKoleksi.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarKoleksi, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridKoleksi, barCari, taDaftarKoleksi);
        rootDashboard.setCenter(kontenUtama);

        // BOTTOM: Status Bar
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // Event Handling Dashboard
        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Buku Cetak".equals(jenis)) {
                lblKhusus.setText("Jumlah Halaman:");
                tfKhusus.setPromptText("Contoh: 350");
            } else if ("E-Book".equals(jenis)) {
                lblKhusus.setText("Ukuran File (MB):");
                tfKhusus.setPromptText("Contoh: 15");
            } else {
                lblKhusus.setText("Edisi Majalah:");
                tfKhusus.setPromptText("Contoh: Edisi Nov 2026");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String judul = tfJudul.getText().trim();
                String pengarang = tfPengarang.getText().trim();
                int tahun = Integer.parseInt(tfTahun.getText().trim());

                if (judul.isEmpty() || pengarang.isEmpty() || tfKhusus.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Buku Cetak".equals(jenis)) {
                    int halaman = Integer.parseInt(tfKhusus.getText().trim());
                    perpusUnila.tambahKoleksi(new BukuCetak(judul, pengarang, tahun, halaman));
                } else if ("E-Book".equals(jenis)) {
                    int ukuran = Integer.parseInt(tfKhusus.getText().trim());
                    perpusUnila.tambahKoleksi(new EBook(judul, pengarang, tahun, ukuran));
                } else {
                    String edisi = tfKhusus.getText().trim();
                    perpusUnila.tambahKoleksi(new Majalah(judul, pengarang, tahun, edisi));
                }

                tfJudul.clear();
                tfPengarang.clear();
                tfTahun.clear();
                tfKhusus.clear();
                perbaruiTampilanKoleksi();
                lblStatusBar.setText("Sukses: Koleksi \"" + judul + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Tahun terbit / halaman / ukuran MB harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            perpusUnila.simpanDataKeFile();
            lblStatusBar.setText("Data koleksi & anggota berhasil disimpan ke data_perpustakaan.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanKoleksi();
            lblStatusBar.setText("Daftar koleksi berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            perpusUnila.simpanDataKeFile();
            primaryStage.setTitle("Smart Library - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        // KeyEvent: Live Search
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarKoleksi.setText(perpusUnila.cariKoleksiLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // MouseEvent: Hover & Double-Click
        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan koleksi baru ke perpustakaan.");
        });
        btnTambah.setOnMouseExited(event ->
            btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarKoleksi.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanKoleksi();
                lblStatusBar.setText("Double-click terdeteksi: Daftar koleksi disegarkan.");
            }
        });

        return new Scene(rootDashboard, 860, 560);
    }

    private void perbaruiTampilanKoleksi() {
        taDaftarKoleksi.setText(perpusUnila.getSemuaKoleksiTeks());
        lblStatistik.setText(
            "Nama: " + perpusUnila.getNamaPerpus() + "\n" +
            "Total Koleksi: " + perpusUnila.getJumlahKoleksi() + "\n" +
            "Total Anggota: " + perpusUnila.getJumlahAnggota()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}