package org.track.data_base_project.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SezonFiyatiIstegi(
        @NotNull Integer odaTipiId,
        @NotNull LocalDate baslangicTarihi,
        @NotNull LocalDate bitisTarihi,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal gecelikFiyat) {
}
