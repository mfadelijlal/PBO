package Model;

public class User {
    private final int idPengguna;
    private final String nama;
    private final String nim;

    public User(int idPengguna, String nama, String nim) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.nim = nim;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public String getNim() {
        return nim;
    }

    public boolean isMahasiswa() {
        return nim != null;
    }
}
