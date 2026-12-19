package id.ac.upb.asetpinjam.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Titik masuk aplikasi Spring Boot Aset-Pinjam.
 *
 * <p>Jalankan dengan {@code mvn -pl api spring-boot:run}. Secara default aplikasi memakai
 * repository memori; profil {@code jdbc} memakai PostgreSQL. Dokumentasi Swagger tersedia di
 * {@code http://localhost:8080/swagger-ui.html}.
 */
@SpringBootApplication
public class AsetPinjamApplication {

    /**
     * Memulai aplikasi Spring Boot.
     *
     * @param args argumen baris perintah Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(AsetPinjamApplication.class, args);
    }
}
