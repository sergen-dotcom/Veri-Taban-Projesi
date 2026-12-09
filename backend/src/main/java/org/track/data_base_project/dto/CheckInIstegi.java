package org.track.data_base_project.dto;

import jakarta.validation.constraints.NotNull;//zorunlu alanların boş gönderilmesini engeller

public record CheckInIstegi(//Resepsiyonun bir rezervasyonu otele giriş (check-in) yaptırırken göndereceği JSON isteği
    @NotNull Integer rezervasyonId //Check-in yapılacak onaylı rezervasyonun IDsi
) {
}
