package org.track.data_base_project.dto;

import org.track.data_base_project.entity.Konaklama;

import java.time.LocalDateTime;

public record KonaklamaYaniti(Integer id, Integer rezervasyonId, String odaNo,
                              LocalDateTime gercekGiris, LocalDateTime gercekCikis) {

    public static KonaklamaYaniti from(Konaklama k) {
        return new KonaklamaYaniti(k.getId(), k.getRezervasyon().getId(), k.getRezervasyon().getOda().getOdaNo(),
                k.getGercekGiris(), k.getGercekCikis());
    }
}
