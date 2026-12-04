package org.track.data_base_project.dto;

import jakarta.validation.constraints.*;

public record GirisIstegi(
        @NotBlank @Email String eposta,
        @NotBlank String sifre) {
}
