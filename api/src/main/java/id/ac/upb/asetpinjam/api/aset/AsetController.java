package id.ac.upb.asetpinjam.api.aset;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Minggu 12. Kontrak HTTP:
 * POST   /api/aset         -> 201 + AsetResponse
 * GET    /api/aset         -> 200 + daftar AsetResponse
 * GET    /api/aset/{kode}  -> 200 + AsetResponse, atau 404
 * DELETE /api/aset/{kode}  -> 204, atau 404
 * Controller TIDAK berisi logika bisnis; panggil AsetService.
 */
@Tag(name = "Aset", description = "Kelola aset kampus: ruang, laptop, dan alat laboratorium.")
@RestController
@RequestMapping("/api/aset")
public class AsetController {

    private final AsetService service;

    public AsetController(AsetService service) {
        this.service = service;
    }

    @Operation(summary = "Buat aset", description = "Menyimpan aset baru; kode yang sudah ada menghasilkan 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Aset berhasil dibuat"),
            @ApiResponse(responseCode = "400", description = "Data tidak valid"),
            @ApiResponse(responseCode = "409", description = "Kode aset sudah ada")
    })
    @PostMapping
    public ResponseEntity<AsetResponse> buat(@Valid @RequestBody AsetRequest permintaan) {
        AsetResponse hasil = service.buat(permintaan);
        return ResponseEntity.status(HttpStatus.CREATED).body(hasil);
    }

    @Operation(summary = "Daftar aset", description = "Mengembalikan semua aset yang tersimpan.")
    @GetMapping
    public List<AsetResponse> semua() {
        return service.semua();
    }

    @Operation(summary = "Detail aset", description = "Mencari aset berdasarkan kode.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aset ditemukan"),
            @ApiResponse(responseCode = "404", description = "Kode tidak ditemukan")
    })
    @GetMapping("/{kode}")
    public AsetResponse cari(@Parameter(description = "Kode aset") @PathVariable String kode) {
        return service.cari(kode);
    }

    /**
     * FR-1: ubah data aset yang sudah ada.
     *
     * @param kode kode aset yang diubah
     * @param permintaan field yang diubah; field kosong berarti tidak diubah
     * @return data aset setelah perubahan
     */
    @Operation(summary = "Ubah aset", description = "Mengubah nama, status, dan/atau kondisi aset.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aset berhasil diubah"),
            @ApiResponse(responseCode = "404", description = "Kode tidak ditemukan")
    })
    @PatchMapping("/{kode}")
    public AsetResponse ubah(@Parameter(description = "Kode aset") @PathVariable String kode,
            @Valid @RequestBody AsetUbahRequest permintaan) {
        return service.ubah(kode, permintaan);
    }

    @Operation(summary = "Hapus aset", description = "Menghapus aset berdasarkan kode.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Aset berhasil dihapus"),
            @ApiResponse(responseCode = "404", description = "Kode tidak ditemukan")
    })
    @DeleteMapping("/{kode}")
    public ResponseEntity<Void> hapus(@Parameter(description = "Kode aset") @PathVariable String kode) {
        service.hapus(kode);
        return ResponseEntity.noContent().build();
    }
}
