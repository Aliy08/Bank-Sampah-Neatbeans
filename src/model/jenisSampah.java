package model;

public class jenisSampah {

    private int id;
    private String namaSampah;     // kolom: nama_sampah
    private int kategoriId;        // kolom: kategori_id
    private double hargaPerKg;     // kolom: harga_per_kg
    private String kategoriNama;   // dari JOIN (opsional)

    public jenisSampah() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaSampah() {
        return namaSampah;
    }

    public void setNamaSampah(String namaSampah) {
        this.namaSampah = namaSampah;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public double getHargaPerKg() {
        return hargaPerKg;
    }

    public void setHargaPerKg(double hargaPerKg) {
        this.hargaPerKg = hargaPerKg;
    }

    public String getKategoriNama() {
        return kategoriNama;
    }

    public void setKategoriNama(String kategoriNama) {
        this.kategoriNama = kategoriNama;
    }

    @Override
    public String toString() {
        return namaSampah;
    }
}
