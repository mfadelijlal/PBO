package Model;

import View.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginModel {
    public User authenticate(String email, String password) throws Exception {
        Connection conn = koneksi.configDB();
        String sql = "SELECT p.ID_Pengguna, p.nama, m.nim "
                + "FROM pengguna p "
                + "LEFT JOIN mahasiswa m ON p.ID_Pengguna = m.ID_Pengguna "
                + "WHERE p.email = ? AND p.password = ?";

        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, email);
        pst.setString(2, password);

        ResultSet rs = pst.executeQuery();
        if (!rs.next()) {
            return null;
        }

        return new User(
                rs.getInt("ID_Pengguna"),
                rs.getString("nama"),
                rs.getString("nim")
        );
    }
}
