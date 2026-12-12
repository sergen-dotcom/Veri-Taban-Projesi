package org.track.data_base_project.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.sql.SQLException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Trigger/prosedür SIGNAL'i (SQLSTATE 45000) ve kısıt ihlalleri (23xxx) iş kuralı hatasıdır:
    // 500 yerine 409 ve veritabanının kendi mesajı döner (örn. "HATA: Seçilen tarihlerde oda rezerve edilmiştir.")
    @ExceptionHandler(DataAccessException.class)
    public void veritabaniHatasi(DataAccessException e, HttpServletResponse yanit) throws IOException {
        if (NestedExceptionUtils.getMostSpecificCause(e) instanceof SQLException sql && sql.getSQLState() != null
                && (sql.getSQLState().equals("45000") || sql.getSQLState().startsWith("23"))) {
            String mesaj = switch (sql.getErrorCode()) {
                case 1451 -> "Bu kayıt başka kayıtlarda kullanıldığı için silinemez"; // foreign key
                case 1062 -> "Bu değerle bir kayıt zaten var"; // unique
                default -> sql.getMessage();
            };
            yanit.sendError(HttpStatus.CONFLICT.value(), mesaj);
            return;
        }
        throw e; // beklenmeyen veritabanı hataları 500 olarak kalır
    }
}
