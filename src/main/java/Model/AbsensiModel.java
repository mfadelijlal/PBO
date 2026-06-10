package Model;

import View.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AbsensiModel {
    public void tambahAbsensi(int idPengguna, String nim, String matkul,
            String tanggal, String waktu, String status) throws Exception {
        Connection conn = koneksi.configDB();
        String kodeMK = cariKodeMataKuliah(conn, matkul);

        PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO absen (ID_Pengguna, nim, kode_mk, tanggal, waktu, status) "
                + "VALUES (?,?,?,?,?,?)");
        pst.setInt(1, idPengguna);
        pst.setString(2, nim);
        pst.setString(3, kodeMK);
        pst.setString(4, tanggal);
        pst.setString(5, waktu);
        pst.setString(6, status);
        pst.executeUpdate();
    }

    private String cariKodeMataKuliah(Connection conn, String matkul) throws Exception {
        PreparedStatement pst = conn.prepareStatement(
                "SELECT kode_mk FROM mata_kuliah WHERE nama_mk = ?");
        pst.setString(1, matkul);

        ResultSet rs = pst.executeQuery();
        if (!rs.next()) {
            throw new IllegalArgumentException("Mata Kuliah tidak terdaftar di database!");
        }

        return rs.getString("kode_mk");
    }
}
