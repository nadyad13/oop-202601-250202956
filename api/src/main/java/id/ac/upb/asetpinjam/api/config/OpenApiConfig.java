package id.ac.upb.asetpinjam.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * Konfigurasi metadata OpenAPI untuk dokumentasi Swagger UI.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Aset-Pinjam API",
                version = "1.0",
                description = "API peminjaman aset kampus (ruang, laptop, alat lab). "
                        + "Dokumentasi ini mencakup endpoint aset, peminjaman, dan laporan."))
public class OpenApiConfig {
}
