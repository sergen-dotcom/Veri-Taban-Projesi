package org.track.data_base_project.dto;

import org.track.data_base_project.entity.KonaklamaHizmeti;

import java.time.LocalDateTime;

public record KonaklamaHizmetYaniti(Integer id, Integer konaklamaId, String hizmetAdi, Integer adet, LocalDateTime tarih) {

    public static KonaklamaHizmetYaniti from(KonaklamaHizmeti h) {
        return new KonaklamaHizmetYaniti(h.getId(), h.getKonaklama().getId(), h.getEkHizmet().getHizmetAdi(),
                h.getAdet(), h.getTarih());
    }
}
