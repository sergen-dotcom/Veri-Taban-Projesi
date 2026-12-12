package org.track.data_base_project.dto;

import org.track.data_base_project.entity.Kullanici;
import org.track.data_base_project.entity.Personel;

import java.time.LocalDate;

public record PersonelYaniti(Integer id, String eposta, Kullanici.Rol rol, String ad, String soyad,
                             String gorev, LocalDate iseGirisTarihi) {

    public static PersonelYaniti from(Personel p) {
        return new PersonelYaniti(p.getId(), p.getKullanici().getEposta(), p.getKullanici().getRol(),
                p.getAd(), p.getSoyad(), p.getGorev(), p.getIseGirisTarihi());
    }
}
