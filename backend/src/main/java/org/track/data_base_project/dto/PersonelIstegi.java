package org.track.data_base_project.dto;

import jakarta.validation.constraints.*;
import org.track.data_base_project.entity.Kullanici;

import java.time.LocalDate;

public record PersonelIstegi(
        @NotBlank @Email @Size(max = 100) String eposta,
        @Size(min = 6) String sifre, // eklerken zorunlu; güncellerken boş bırakılırsa eski şifre kalır
        @NotNull Kullanici.Rol rol,
        @NotBlank @Size(max = 50) String ad,
        @NotBlank @Size(max = 50) String soyad,
        @NotBlank @Size(max = 50) String gorev,
        @NotNull LocalDate iseGirisTarihi) {
}
