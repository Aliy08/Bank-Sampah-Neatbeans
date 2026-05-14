package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class koneksi {

    private static Connection mysqlconfig;

    public static Connection configDB() throws SQLException {
        try {
            if (mysqlconfig != null && !mysqlconfig.isClosed()) {
                return mysqlconfig;
            }

            String url = "jdbc:mysql://localhost:3307/aplikasi_bank_sampah"
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
            String user = "root";
            String pass = "";

            Class.forName("com.mysql.cj.jdbc.Driver");
            mysqlconfig = DriverManager.getConnection(url, user, pass);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Koneksi Gagal : " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return mysqlconfig;
    }
}
