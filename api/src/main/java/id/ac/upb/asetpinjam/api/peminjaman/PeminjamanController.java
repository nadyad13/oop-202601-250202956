package id.ac.upb.asetpinjam.api.peminjaman;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kontrak HTTP peminjaman. Controller hanya meneruskan ke service: tidak ada SQL dan tidak ada
 * aturan bisnis di sini.
 *
 * POST   /api/peminjaman              ajukan (alias: /ajukan)      -> 201
 * POST   /api/peminjaman/{id}/setujui | tolak | batalkan | pinjam | terlambat | kembalikan -> 200
 * GET    /api/peminjaman/{id}         -> 200 atau 404
 * GET    /api/peminjaman              -> 200
 */
@Tag(name = "Peminjaman", description = "Alur pengajuan dan perubahan status peminjaman aset.")
@RestController
@RequestMapping("/api/peminjaman")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @Operation(summary = "Ajukan peminjaman", description = "Membuat pengajuan dengan status DIAJUKAN. "
            + "Bentrok, kuota laptop, dan batas durasi ruang diperiksa di service.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pengajuan berhasil dibuat"),
            @ApiResponse(responseCode = "400", description = "Data atau durasi tidak valid"),
            @ApiResponse(responseCode = "409", description = "Aset tidak tersedia, bentrok, atau kuota habis")
    })
    @PostMapping({"", "/ajukan"})
    public ResponseEntity<PeminjamanResponse> ajukan(@Valid @RequestBody PeminjamanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(request));
    }

    @Operation(summary = "Setujui pengajuan", description = "DIAJUKAN -> DISETUJUI; alat lab risiko tinggi "
            + "hanya boleh disetujui bila kondisinya BAIK.")
    @PostMapping("/{id}/setujui")
    public PeminjamanResponse setujui(@Parameter(description = "ID peminjaman") @PathVariable String id) {
        return service.setujui(id);
    }

    @Operation(summary = "Tolak pengajuan", description = "DIAJUKAN -> DITOLAK.")
    @PostMapping("/{id}/tolak")
    public PeminjamanResponse tolak(@Parameter(description = "ID peminjaman") @PathVariable String id) {
        return service.tolak(id);
    }

    @Operation(summary = "Batalkan peminjaman", description = "DISETUJUI -> DIBATALKAN. "
            + "DIAJUKAN tidak bisa langsung dibatalkan (lihat docs/asumsi.md A-10).")
    @PostMapping("/{id}/batalkan")
    public PeminjamanResponse batalkan(@Parameter(description = "ID peminjaman") @PathVariable String id) {
        return service.batalkan(id);
    }

    @Operation(summary = "Serahkan aset", description = "DISETUJUI -> DIPINJAM dan status aset menjadi DIPINJAM.")
    @PostMapping("/{id}/pinjam")
    public PeminjamanResponse pinjam(@Parameter(description = "ID peminjaman") @PathVariable String id) {
        return service.pinjam(id);
    }

    @Operation(summary = "Tandai terlambat", description = "DIPINJAM -> TERLAMBAT.")
    @PostMapping("/{id}/terlambat")
    public PeminjamanResponse terlambat(@Parameter(description = "ID peminjaman") @PathVariable String id) {
        return service.terlambat(id);
    }

    @Operation(summary = "Kembalikan aset", description = "Mencatat pengembalian, kondisi akhir, hari keterlambatan, "
            + "dan denda. Badan request boleh kosong.")
    @PostMapping("/{id}/kembalikan")
    public PeminjamanResponse kembalikan(@Parameter(description = "ID peminjaman") @PathVariable String id,
            @RequestBody(required = false) KembalikanRequest request) {
        return service.kembalikan(id, request == null ? new KembalikanRequest(null, null) : request);
    }

    @Operation(summary = "Detail peminjaman", description = "Mencari satu peminjaman berdasarkan ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Peminjaman ditemukan"),
            @ApiResponse(responseCode = "404", description = "ID tidak ditemukan")
    })
    @GetMapping("/{id}")
    public PeminjamanResponse cari(@Parameter(description = "ID peminjaman") @PathVariable String id) {
        return service.cariById(id);
    }

    @Operation(summary = "Daftar peminjaman", description = "Mengembalikan semua peminjaman yang tersimpan.")
    @GetMapping
    public List<PeminjamanResponse> semua() {
        return service.semua();
    }
}
