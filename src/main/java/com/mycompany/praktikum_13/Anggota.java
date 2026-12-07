package com.mycompany.praktikum_13;

import java.io.Serializable;

public class Anggota implements Serializable {
    private static final long serialVersionUID = 1L;
    private String npm;
    private String nama;
    private String email;

    public Anggota(String npm, String nama) {
        this(npm, nama, "-");
    }

    public Anggota(String npm, String nama, String email) {
        this.npm = npm;
        this.nama = nama;
        this.email = email;
    }

    public String getNpm() { return npm; }
    public String getNama() { return nama; }
    public String getEmail() { return (email == null || email.isBlank()) ? "-" : email; }
}