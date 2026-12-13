import java.sql.*;

public class TesKoneksi {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/toko_elektronik";
        String user = "root";
        String password = "";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM produk")) {

            System.out.println("Koneksi berhasil!");
            while (rs.next()) {
                System.out.println("ID_Produk: " + rs.getString("id_produk")
                    + ", Nama_Produk: " + rs.getString("nama_produk")
                    + ", ID_Kategori: " + rs.getString("id_kategori")
                    + ", ID_Supplier: " + rs.getString("id_supplier")
                    + ", Harga: " + rs.getDouble("harga"));
            }
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}