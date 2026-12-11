package org.track.data_base_project.dto;

import org.track.data_base_project.entity.TemizlikGorevleri;

import java.time.LocalDateTime;

public record TemizlikGoreviYaniti(Integer id, String odaNo, String personel, TemizlikGorevleri.Oncelik oncelik,
                                   TemizlikGorevleri.Durum durum, LocalDateTime atamaZamani,
                                   LocalDateTime tamamlanmaZamani) {

    public static TemizlikGoreviYaniti from(TemizlikGorevleri g) {
        String personel = g.getPersonel() == null ? null : g.getPersonel().getAd() + " " + g.getPersonel().getSoyad();
        return new TemizlikGoreviYaniti(g.getId(), g.getOda().getOdaNo(), personel, g.getOncelik(), g.getDurum(),
                g.getAtamaZamani(), g.getTamamlanmaZamani());
    }
}
