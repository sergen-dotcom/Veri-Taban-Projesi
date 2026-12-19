package org.track.data_base_project.dto;

import org.track.data_base_project.entity.Misafir;

// resepsiyonun misafir listesi ve yüz yüze kayıt yanıtı; şifre ve TC/pasaport dönmez
public record MisafirYaniti(Integer id, String ad, String soyad, String eposta, String telefon, Integer toplamPuan) {

    public static MisafirYaniti from(Misafir m) {
        return new MisafirYaniti(m.getId(), m.getAd(), m.getSoyad(), m.getKullanici().getEposta(), m.getTelefon(), m.getToplamPuan());
    }
}
