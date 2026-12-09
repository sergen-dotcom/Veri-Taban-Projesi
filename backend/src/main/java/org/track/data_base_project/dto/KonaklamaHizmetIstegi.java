package org.track.data_base_project.dto;

import jakarta.validation.constraints.Min;//En az 1 adet hizmet girilmesini zorunlu kılar
import jakarta.validation.constraints.NotNull;//zorunlu alan doğrulaması

public record KonaklamaHizmetIstegi(
        @NotNull Integer hizmetId,//Ek Hizmet tablosundaki hizmetin Id.
        @NotNull @Min(1) Integer adet//Hizmetten kaç adet tüketildiği
) {
}
