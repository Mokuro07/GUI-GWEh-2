package rentalconsole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Utility DB untuk operasi stok konsol.
 *
 * - table: rental_konsol
 * - columns used: id_konsol, jenis_konsol, kategori, stok
 *
 * Pastikan ConnectorDB.configDB() mengembalikan Connection yang valid.
 */
public class ConsoleStockDB {

    /**
     * Ambil stok (sisa unit) untuk kombinasi jenis + kategori.
     * @param jenis misal "PS5", "XBOX", "NITENDO"
     * @param kategori misal "REGULER", "VIP"
     * @return stok (>=0). Jika error atau tidak ditemukan -> 0.
     */
    public static int getStock(String jenis, String kategori) {
        String sql = "SELECT stok FROM rental_konsol WHERE jenis_konsol = ? AND kategori = ? LIMIT 1";
        try (Connection con = ConnectorDB.configDB();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jenis);
            ps.setString(2, kategori);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stok");
                }
            }
        } catch (SQLException e) {
            System.err.println("getStock error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Ambil id_konsol berdasarkan jenis + kategori.
     * @param jenis misal "PS5"
     * @param kategori misal "REGULER"
     * @return id_konsol (Integer) atau null jika tidak ditemukan / error
     */
    public static Integer getIdKonsol(String jenis, String kategori) {
        String sql = "SELECT id_konsol FROM rental_konsol WHERE jenis_konsol = ? AND kategori = ? LIMIT 1";
        try (Connection con = ConnectorDB.configDB();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jenis);
            ps.setString(2, kategori);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_konsol");
                }
            }
        } catch (SQLException e) {
            System.err.println("getIdKonsol error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Kurangi stok dengan aman — hanya jika stok mencukupi.
     * Menggunakan single UPDATE dengan kondisi stok >= qty untuk atomicity.
     *
     * @param jenis jenis konsol (PS5/XBOX/NITENDO)
     * @param kategori REGULER/VIP
     * @param qty jumlah unit yang ingin dikurangi (biasanya 1)
     * @return true jika berhasil mengurangi (updated rows == 1), false bila gagal
     */
    public static boolean kurangiStok(String jenis, String kategori, int qty) {
        if (qty <= 0) return false;

        String sql = "UPDATE rental_konsol "
                   + "SET stok = stok - ? "
                   + "WHERE jenis_konsol = ? AND kategori = ? AND stok >= ?";

        try (Connection con = ConnectorDB.configDB();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, qty);
            ps.setString(2, jenis);
            ps.setString(3, kategori);
            ps.setInt(4, qty);

            int updated = ps.executeUpdate();
            return updated == 1;

        } catch (SQLException e) {
            System.err.println("kurangiStok error: " + e.getMessage());
            return false;
        }
    }

    /**
     * (Opsional) Tambahan helper untuk menambah stok — berguna untuk testing.
     */
    public static boolean tambahStok(String jenis, String kategori, int qty) {
        if (qty <= 0) return false;
        String sql = "UPDATE rental_konsol SET stok = stok + ? WHERE jenis_konsol = ? AND kategori = ?";
        try (Connection con = ConnectorDB.configDB();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setString(2, jenis);
            ps.setString(3, kategori);
            int updated = ps.executeUpdate();
            return updated >= 1;
        } catch (SQLException e) {
            System.err.println("tambahStok error: " + e.getMessage());
            return false;
        }
    }
}
