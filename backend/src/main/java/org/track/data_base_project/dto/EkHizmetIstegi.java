package org.track.data_base_project.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record EkHizmetIstegi(
        @NotBlank @Size(max = 100) String hizmetAdi,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal birimFiyat,
        @Min(0) Integer stokMiktari) { // sadece stoklu ürünlerde (kola, su); masaj gibi hizmetlerde boş
}
