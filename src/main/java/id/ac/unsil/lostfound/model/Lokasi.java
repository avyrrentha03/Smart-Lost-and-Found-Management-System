package id.ac.unsil.lostfound.model;

public class Lokasi {
    private final int id;
    private final String nama;
    private final String area;

    public Lokasi(int id, String nama, String area) {
        this.id = id;
        this.nama = nama;
        this.area = area;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getArea() { return area; }

    public boolean sama(Lokasi o) {
        return o != null && nama.equalsIgnoreCase(o.nama) && area.equalsIgnoreCase(o.area);
    }

    public boolean sesamaArea(Lokasi o) {
        return o != null && area.equalsIgnoreCase(o.area);
    }

    @Override public String toString() { return nama; }
}
