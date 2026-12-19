package id.ac.upb.asetpinjam.api.laporan;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** FR-7: endpoint laporan; semua agregasi ada di service. */
@Tag(name = "Laporan", description = "Agregasi aset dan peminjaman untuk pelaporan.")
@RestController
@RequestMapping("/api/laporan")
public class PeminjamanLaporanController {

    private final PeminjamanLaporanService service;

    public PeminjamanLaporanController(PeminjamanLaporanService service) {
        this.service = service;
    }

    /**
     * Jumlah peminjaman per jenis aset.
     *
     * @return peta nama jenis ke jumlah peminjaman
     */
    @Operation(summary = "Peminjaman per jenis", description = "Menghitung peminjaman untuk setiap jenis aset.")
    @GetMapping("/peminjaman-per-jenis")
    public Map<String, Long> perJenis() {
        return service.perJenis();
    }

    /**
     * Jumlah peminjaman per tanggal mulai, opsional dibatasi dari-sampai.
     *
     * @param dari batas bawah waktu mulai (ISO-8601, opsional)
     * @param sampai batas atas waktu mulai (ISO-8601, opsional)
     * @return peta tanggal (yyyy-MM-dd) ke jumlah peminjaman
     */
    @Operation(summary = "Peminjaman per periode", description = "Menghitung peminjaman per tanggal mulai. "
            + "Filter dari dan sampai memakai format ISO-8601, misalnya 2026-01-01T00:00:00.")
    @GetMapping("/peminjaman-per-periode")
    public Map<String, Long> perPeriode(
            @Parameter(description = "Mulai periode (ISO-8601)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dari,
            @Parameter(description = "Akhir periode (ISO-8601)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime sampai) {
        return service.perPeriode(dari, sampai);
    }
}
