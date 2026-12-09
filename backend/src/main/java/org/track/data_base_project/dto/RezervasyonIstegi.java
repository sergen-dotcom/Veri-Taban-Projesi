package org.track.data_base_project.dto;

import jakarta.validation.constraints.Min;//en az 1 kişi için doğrulama
import jakarta.validation.constraints.NotNull;//zorunlu alanların boş gönderilmesini önler
import java.time.LocalDate;//Giriş ve Çıkış Tarihlerini alır

public record RezervasyonIstegi( //misafirin yeni rezervasyon oluştururken göndereceği JSON isteği
    @NotNull Integer odaId,//rezerve edilmek istenen odanın id
    @NotNull LocalDate girisTarihi,//otele giriş tarihi
    @NotNull LocalDate cikisTarihi,//otelden çıkış tarihi
    @NotNull @Min(1) Integer kisiSayisi,//konaklayacak kişi sayısı
    String kampanyaKodu
){
}
