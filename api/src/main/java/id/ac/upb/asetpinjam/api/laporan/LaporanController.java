package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.model.Aset;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minggu 13: laporan memakai stream. */
@Tag(name = "Laporan", description = "Agregasi aset dan peminjaman untuk pelaporan.")
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;

    public LaporanController(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Jumlah aset per jenis, misalnya {@code {"RUANG":2,"LAPTOP":1}}.
     *
     * @return peta nama jenis ke jumlah aset
     */
    @Operation(summary = "Aset per jenis", description = "Menghitung jumlah aset untuk setiap jenis.")
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(a -> a.getJenis().name(), Collectors.counting()));
    }
}
