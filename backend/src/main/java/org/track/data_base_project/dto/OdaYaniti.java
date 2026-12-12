package org.track.data_base_project.dto;

import org.track.data_base_project.entity.Oda;

public record OdaYaniti(Integer id, String odaNo, Integer kat, Integer odaTipiId, String odaTipi, Oda.Durum durum) {

    public static OdaYaniti from(Oda o) {
        return new OdaYaniti(o.getId(), o.getOdaNo(), o.getKat(), o.getOdaTipi().getId(), o.getOdaTipi().getAd(), o.getDurum());
    }
}
