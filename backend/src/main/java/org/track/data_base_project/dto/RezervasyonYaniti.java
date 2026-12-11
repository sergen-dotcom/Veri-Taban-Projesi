package org.track.data_base_project.dto;

import org.track.data_base_project.entity.Rezervasyon;

import java.math.BigDecimal;
import java.time.LocalDate;

// Entity yerine döndürülür: misafir -> kullanici -> sifre zinciri JSON'a sızmaz
public record RezervasyonYaniti(Integer id, String odaNo, LocalDate girisTarihi, LocalDate cikisTarihi,
                                Integer kisiSayisi, BigDecimal anlasilanFiyat, BigDecimal indirimOrani,
                                BigDecimal iptalUcreti, Rezervasyon.Durum durum) {

    public static RezervasyonYaniti from(Rezervasyon r) {
        return new RezervasyonYaniti(r.getId(), r.getOda().getOdaNo(), r.getGirisTarihi(), r.getCikisTarihi(),
                r.getKisiSayisi(), r.getAnlasilanFiyat(), r.getIndirimOrani(), r.getIptalUcreti(), r.getDurum());
    }
}
