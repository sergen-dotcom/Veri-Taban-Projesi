package org.track.data_base_project.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record OdaTipiIstegi(
        @NotBlank @Size(max = 50) String ad,
        @NotNull @Min(1) Integer kapasite,
        String aciklama,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal temelFiyat) {
}
