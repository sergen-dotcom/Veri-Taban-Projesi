package org.track.data_base_project.dto;

import jakarta.validation.constraints.*;
import org.track.data_base_project.entity.Oda;

public record OdaIstegi(
        @NotBlank @Size(max = 10) String odaNo,
        @NotNull Integer kat,
        @NotNull Integer odaTipiId,
        Oda.Durum durum) { // boş bırakılırsa mevcut durum korunur (yeni odada 'bos')
}
