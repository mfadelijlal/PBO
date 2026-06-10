package Model;

import View.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DashboardModel {
    public List<AttendanceRecord> loadData(String filterMatkul) throws Exception {
        Connection conn = koneksi.configDB();
        PreparedStatement pst;

        if ("Semua".equals(filterMatkul)) {
            String sql = "SELECT a.ID_absensi, p.nama, a.nim, a.tanggal, a.waktu, mk.nama_mk, a.status "
                    + "FROM absen a "
                    + "JOIN pengguna p ON a.ID_Pengguna = p.ID_Pengguna "
                    + "JOIN mata_kuliah mk ON a.kode_mk = mk.kode_mk "
                    + "ORDER BY a.tanggal DESC";
            pst = conn.prepareStatement(sql);
        } else {
            String sql = "SELECT a.ID_absensi, p.nama, a.nim, a.tanggal, a.waktu, mk.nama_mk, a.status "
                    + "FROM absen a "
                    + "JOIN pengguna p ON a.ID_Pengguna = p.ID_Pengguna "
                    + "JOIN mata_kuliah mk ON a.kode_mk = mk.kode_mk "
                    + "WHERE mk.nama_mk = ? "
                    + "ORDER BY a.tanggal DESC";
            pst = conn.prepareStatement(sql);
            pst.setString(1, filterMatkul);
        }

        ResultSet rs = pst.executeQuery();
        List<AttendanceRecord> records = new ArrayList<>();
        while (rs.next()) {
            records.add(new AttendanceRecord(
                    rs.getInt("ID_absensi"),
                    rs.getString("nama"),
                    rs.getString("nim"),
                    rs.getString("tanggal"),
                    rs.getString("waktu"),
                    rs.getString("nama_mk"),
                    rs.getString("status")
            ));
        }
        return records;
    }

    public void tambahData(String nim, String matkul, String tanggal,
            String waktu, String status) throws Exception {
        Connection conn = koneksi.configDB();
        String kodeMK = cariKodeMataKuliah(conn, matkul);
        int idPengguna = cariIdPenggunaMahasiswa(conn, nim);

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

    public void editData(int idAbsensi, String nama, String nim, String matkul,
            String tanggal, String waktu, String status) throws Exception {
        Connection conn = koneksi.configDB();
        String kodeMK = cariKodeMataKuliah(conn, matkul);
        int idPengguna = cariIdPenggunaAbsensi(conn, idAbsensi);
        pastikanNimBelumDipakai(conn, nim, idPengguna);

        try {
            conn.setAutoCommit(false);

            PreparedStatement pstPengguna = conn.prepareStatement(
                    "UPDATE pengguna SET nama=? WHERE ID_Pengguna=?");
            pstPengguna.setString(1, nama);
            pstPengguna.setInt(2, idPengguna);
            pstPengguna.executeUpdate();

            PreparedStatement pstMahasiswa = conn.prepareStatement(
                    "UPDATE mahasiswa SET nim=? WHERE ID_Pengguna=?");
            pstMahasiswa.setString(1, nim);
            pstMahasiswa.setInt(2, idPengguna);
            pstMahasiswa.executeUpdate();

            PreparedStatement pst = conn.prepareStatement(
                    "UPDATE absen SET nim=?, kode_mk=?, tanggal=?, waktu=?, status=? WHERE ID_absensi=?");
            pst.setString(1, nim);
            pst.setString(2, kodeMK);
            pst.setString(3, tanggal);
            pst.setString(4, waktu);
            pst.setString(5, status);
            pst.setInt(6, idAbsensi);
            pst.executeUpdate();

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public void hapusData(int idAbsensi) throws Exception {
        Connection conn = koneksi.configDB();
        PreparedStatement pst = conn.prepareStatement(
                "DELETE FROM absen WHERE ID_absensi = ?");
        pst.setInt(1, idAbsensi);
        pst.executeUpdate();
    }

    private String cariKodeMataKuliah(Connection conn, String matkul) throws Exception {
        PreparedStatement pst = conn.prepareStatement(
                "SELECT kode_mk FROM mata_kuliah WHERE nama_mk = ?");
        pst.setString(1, matkul);
        ResultSet rs = pst.executeQuery();
        if (!rs.next()) {
            throw new IllegalArgumentException("Matkul tidak ditemukan!");
        }
        return rs.getString("kode_mk");
    }

    private int cariIdPenggunaMahasiswa(Connection conn, String nim) throws Exception {
        PreparedStatement pst = conn.prepareStatement(
                "SELECT ID_Pengguna FROM mahasiswa WHERE nim = ?");
        pst.setString(1, nim);
        ResultSet rs = pst.executeQuery();
        if (!rs.next()) {
            throw new IllegalArgumentException("NIM tidak ditemukan di database!");
        }
        return rs.getInt("ID_Pengguna");
    }

    private int cariIdPenggunaAbsensi(Connection conn, int idAbsensi) throws Exception {
        PreparedStatement pst = conn.prepareStatement(
                "SELECT ID_Pengguna FROM absen WHERE ID_absensi = ?");
        pst.setInt(1, idAbsensi);
        ResultSet rs = pst.executeQuery();
        if (!rs.next()) {
            throw new IllegalArgumentException("Data absensi tidak ditemukan!");
        }
        return rs.getInt("ID_Pengguna");
    }

    private void pastikanNimBelumDipakai(Connection conn, String nim, int idPengguna) throws Exception {
        PreparedStatement pst = conn.prepareStatement(
                "SELECT ID_Pengguna FROM mahasiswa WHERE nim = ? AND ID_Pengguna <> ?");
        pst.setString(1, nim);
        pst.setInt(2, idPengguna);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            throw new IllegalArgumentException("NIM sudah digunakan mahasiswa lain!");
        }
    }
}
