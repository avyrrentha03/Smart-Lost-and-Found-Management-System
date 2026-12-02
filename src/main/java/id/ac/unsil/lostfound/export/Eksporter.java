package id.ac.unsil.lostfound.export;

import id.ac.unsil.lostfound.model.Laporan;
import java.io.File;
import java.util.List;

public interface Eksporter {
    void ekspor(List<Laporan> data, File tujuan);
}
