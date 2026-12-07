package com.mycompany.praktikum_13;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Praktikum_13 extends Application {

    private Perpustakaan perpusUnila;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        perpusUnila = new Perpustakaan("Smart Library Unila");
        perpusUnila.bukaPerpustakaan();
        perpusUnila.muatDataDariFile();

        if (perpusUnila.getJumlahKoleksi() == 0) {
            try {
                perpusUnila.tambahKoleksi(new BukuCetak("Pembelajaran Java", "Suryani", 2023, 250));
                perpusUnila.tambahKoleksi(new EBook("Struktur Data", "Khatimah", 2022, 15));
                perpusUnila.tambahKoleksi(new Majalah("Tech Trends", "Admin", 2026, "Edisi Januari"));
            } catch (Exception e) {
                System.out.println("Gagal memuat koleksi awal: " + e.getMessage());
            }
        }

        if (perpusUnila.getJumlahAnggota() == 0) {
            perpusUnila.tambahAnggota(new Anggota("2517051006", "Riska Febriani", "riska@unila.ac.id"));
            perpusUnila.tambahAnggota(new Anggota("2517051057", "Khairun Nisa", "khairun@unila.ac.id"));
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboardFXML();

        primaryStage.setTitle("Smart Library - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            boolean tutup = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar",
                    "Menutup Aplikasi Smart Library",
                    "Simpan seluruh perubahan data sebelum keluar dari aplikasi?");
            if (tutup) {
                perpusUnila.simpanDataKeFile();
            } else {
                event.consume();
            }
        });

        primaryStage.show();
    }

    private Scene buatSceneDashboardFXML() {
        try {
            java.net.URL fxmlUrl = Praktikum_13.class.getResource("DashboardView.fxml");
            if (fxmlUrl == null) {
                fxmlUrl = Praktikum_13.class.getResource("/com/mycompany/praktikum_13/DashboardView.fxml");
            }
            if (fxmlUrl == null) {
                throw new IllegalStateException("File DashboardView.fxml tidak ditemukan di classpath.");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            dashboardController = loader.getController();

            Scene scene = new Scene(root);
            scene.setOnKeyPressed(event -> {
                if (event.isControlDown() && event.getCode() == KeyCode.S) {
                    dashboardController.handleSimpanData();
                }
            });
            return scene;
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Fatal Error FXML",
                    "Gagal Memuat DashboardView.fxml", e.getMessage());
            e.printStackTrace();
            return new Scene(new VBox(new Label("Gagal memuat FXML: " + e.getMessage())), 600, 400);
        }
    }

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

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol);
        Scene scene = new Scene(rootLogin, 420, 300);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                Runnable kembaliKeLogin = () -> {
                    primaryStage.setTitle("Smart Library - Login Petugas");
                    primaryStage.setScene(sceneLogin);
                    primaryStage.setResizable(false);
                    primaryStage.setMinWidth(420);
                    primaryStage.setMinHeight(320);
                    primaryStage.setWidth(420);
                    primaryStage.setHeight(330);
                    primaryStage.centerOnScreen();
                };

                dashboardController.initData(perpusUnila, user, kembaliKeLogin);

                primaryStage.setTitle("Smart Library - Dashboard Utama (FXML)");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(960);
                primaryStage.setMinHeight(660);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
            } else {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Username atau password salah! Gunakan 'admin' dan '1234'.");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
        });

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
            }
        });

        return scene;
    }

    public static void main(String[] args) {
        launch(args);
    }
}