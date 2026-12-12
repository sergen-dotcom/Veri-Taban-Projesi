package org.track.data_base_project.dto;

import org.track.data_base_project.entity.EkHizmet;

import java.math.BigDecimal;

public record EkHizmetYaniti(Integer id, String hizmetAdi, BigDecimal birimFiyat, Integer stokMiktari) {

    public static EkHizmetYaniti from(EkHizmet h, Integer stokMiktari) {
        return new EkHizmetYaniti(h.getId(), h.getHizmetAdi(), h.getBirimFiyat(), stokMiktari);
    }
}
