package org.track.data_base_project.dto;

import org.track.data_base_project.entity.Misafir;

import java.time.LocalDate;
import java.time.LocalDateTime;

// KVKK bilgi alma hakkı: misafir sistemde kendisi hakkında tutulan kişisel verileri görür (şifre dönmez)
public record MisafirBilgileri(String ad, String soyad, String eposta, String telefon, LocalDate dogumTarihi,
                               String tcPasaport, Integer toplamPuan, LocalDateTime kvkkOnayZamani) {

    public static MisafirBilgileri from(Misafir m) {
        return new MisafirBilgileri(m.getAd(), m.getSoyad(), m.getKullanici().getEposta(), m.getTelefon(),
                m.getDogumTarihi(), m.getTcPasaport(), m.getToplamPuan(), m.getKvkkOnayZamani());
    }
}
