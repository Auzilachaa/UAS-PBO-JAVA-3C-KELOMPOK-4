package GYMAPP;

import java.sql.Connection;  // Interface yang mewakili satu sesi koneksi aktif ke database
import java.sql.DriverManager;  //Class pengelola driver JDBC
import java.sql.SQLException; // Exception yang dilempar saat terjadi kesalahan database

public class Koneksi { 
    //Class ini khusus mengurus koneksi, jadi logika koneksi tidak perlu ditulis berulang di setiap form.
    private static final String URL =
        "jdbc:mysql://localhost:3306/gymfit?serverTimezone=Asia/Jakarta";
    //Alamat tujuan koneksi
    private static final String USER = "root"; //Username untuk login ke MySQL
    private static final String PASS = ""; //Password untuk login ke MySQL

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}