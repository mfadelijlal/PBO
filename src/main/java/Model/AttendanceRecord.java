package Model;

public class AttendanceRecord {
    private final int idAbsensi;
    private final String nama;
    private final String nim;
    private final String tanggal;
    private final String waktu;
    private final String mataKuliah;
    private final String status;

    public AttendanceRecord(int idAbsensi, String nama, String nim, String tanggal,
            String waktu, String mataKuliah, String status) {
        this.idAbsensi = idAbsensi;
        this.nama = nama;
        this.nim = nim;
        this.tanggal = tanggal;
        this.waktu = waktu;
        this.mataKuliah = mataKuliah;
        this.status = status;
    }

    public int getIdAbsensi() {
        return idAbsensi;
    }

    public String getNama() {
        return nama;
    }

    public String getNim() {
        return nim;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getWaktu() {
        return waktu;
    }

    public String getMataKuliah() {
        return mataKuliah;
    }

    public String getStatus() {
        return status;
    }

    public Object[] toTableRow() {
        return new Object[]{
            idAbsensi, nama, nim, tanggal, waktu, mataKuliah, status
        };
    }
}
