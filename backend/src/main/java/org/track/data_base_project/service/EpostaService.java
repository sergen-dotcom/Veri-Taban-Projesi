package org.track.data_base_project.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.track.data_base_project.entity.Kullanici;
import org.track.data_base_project.entity.Misafir;
import org.track.data_base_project.entity.Rezervasyon;
import org.track.data_base_project.repository.RezervasyonRepository;

import java.util.Map;

// misafire hesap onayı ve rezervasyon bilgisi e-postası gönderir (Gmail SMTP, ayarlar .env'de)
@Slf4j
@Service
@RequiredArgsConstructor
public class EpostaService {

    private final JavaMailSender mailSender;
    private final RezervasyonRepository rezervasyonRepository;

    @Value("${spring.mail.username}")
    private String gonderen;

    @Value("${app.url}")
    private String appUrl;

    public void hesapOnayi(Kullanici kullanici, String ad) {
        gonder(kullanici.getEposta(), "Hesabınız oluşturuldu",
                "Merhaba " + ad + ",\n\n"
                + "Otel hesabınız oluşturuldu. Hesabınızı onaylamak için aşağıdaki linke tıklayın:\n"
                + appUrl + "/api/auth/onay?kod=" + kullanici.getOnayKodu() + "\n\n"
                + "Hesabınızı onaylamadan giriş yapamazsınız.");
    }

    @Transactional(readOnly = true) // misafir ve oda bilgisi lazy okunur
    public void rezervasyonBilgisi(Map<String, Object> sonuc) { // sp_rezervasyon_olustur sonucu
        Rezervasyon r = rezervasyonRepository.findById(((Number) sonuc.get("rezervasyon_id")).intValue()).orElseThrow();
        Misafir m = r.getMisafir();
        gonder(m.getKullanici().getEposta(), "Rezervasyonunuz onaylandı (No: " + r.getId() + ")",
                "Merhaba " + m.getAd() + " " + m.getSoyad() + ",\n\n"
                + "Rezervasyonunuz onaylandı.\n\n"
                + "Rezervasyon no: " + r.getId() + "\n"
                + "Oda: " + r.getOda().getOdaNo() + "\n"
                + "Giriş: " + r.getGirisTarihi() + "\n"
                + "Çıkış: " + r.getCikisTarihi() + "\n"
                + "Kişi sayısı: " + r.getKisiSayisi() + "\n"
                + "İndirim: %" + sonuc.get("indirim_orani") + "\n"
                + "Toplam tutar: " + sonuc.get("toplam_fiyat") + " TL\n\n"
                + "İyi tatiller dileriz.");
    }

    // e-posta gönderilemese de kayıt/rezervasyon iptal olmaz, sadece loga yazılır
    private void gonder(String alici, String konu, String metin) {
        if (gonderen.isBlank()) {
            log.info("MAIL_USERNAME boş, e-posta gönderilmedi. Alıcı: {} | Konu: {}", maskele(alici), konu); // KVKK: adres maskeli, içerik (onay linki) loga yazılmaz
            return;
        }
        try {
            SimpleMailMessage mesaj = new SimpleMailMessage();
            mesaj.setFrom(gonderen);
            mesaj.setTo(alici);
            mesaj.setSubject(konu);
            mesaj.setText(metin);
            mailSender.send(mesaj);
        } catch (MailException e) {
            log.warn("E-posta gönderilemedi. Alıcı: {} | Hata: {}", maskele(alici), e.getMessage());
        }
    }

    // ornek@gmail.com -> o***@gmail.com
    static String maskele(String eposta) {
        int at = eposta.indexOf('@');
        return at < 1 ? "***" : eposta.charAt(0) + "***" + eposta.substring(at);
    }
}
