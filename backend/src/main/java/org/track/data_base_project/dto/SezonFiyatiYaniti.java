package org.track.data_base_project.dto;

import org.track.data_base_project.entity.SezonFiyati;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SezonFiyatiYaniti(Integer id, Integer odaTipiId, String odaTipi, LocalDate baslangicTarihi,
                                LocalDate bitisTarihi, BigDecimal gecelikFiyat) {

    public static SezonFiyatiYaniti from(SezonFiyati s) {
        return new SezonFiyatiYaniti(s.getId(), s.getOdaTipi().getId(), s.getOdaTipi().getAd(),
                s.getBaslangicTarihi(), s.getBitisTarihi(), s.getGecelikFiyat());
    }
}
