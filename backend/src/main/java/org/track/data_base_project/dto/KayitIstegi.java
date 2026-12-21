package org.track.data_base_project.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

// sadece misafir kendi kaydını açar; personel hesabını yönetici açar
public record KayitIstegi(
        @NotBlank @Email @Size(max = 100) String eposta,
        @NotBlank @Size(min = 6) String sifre,
        @NotBlank @Size(max = 50) String ad,
        @NotBlank @Size(max = 50) String soyad,
        @NotNull @Past LocalDate dogumTarihi,
        @Size(max = 20) String telefon,
        @Size(max = 20) String tcPasaport,
        @NotNull(message = "KVKK aydınlatma metnini onaylamanız gerekir")
        @AssertTrue(message = "KVKK aydınlatma metnini onaylamanız gerekir") Boolean kvkkOnay) { // açık rıza olmadan kayıt açılmaz
}
