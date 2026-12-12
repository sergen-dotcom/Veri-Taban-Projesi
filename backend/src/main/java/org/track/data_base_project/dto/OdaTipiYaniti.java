package org.track.data_base_project.dto;

import org.track.data_base_project.entity.OdaTipi;

import java.math.BigDecimal;

public record OdaTipiYaniti(Integer id, String ad, Integer kapasite, String aciklama, BigDecimal temelFiyat) {

    public static OdaTipiYaniti from(OdaTipi t) {
        return new OdaTipiYaniti(t.getId(), t.getAd(), t.getKapasite(), t.getAciklama(), t.getTemelFiyat());
    }
}
