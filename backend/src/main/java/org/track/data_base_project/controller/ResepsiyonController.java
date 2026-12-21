package org.track.data_base_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;//JWT token bilgisine doğrudan erişim sağlar
import org.springframework.security.oauth2.jwt.Jwt;//Çözümlenmiş JWT token nesnesi
import org.springframework.web.bind.annotation.*;//REST anotasyonları @RestController , @GetMapping , @PostMapping , @PatchMapping
import org.track.data_base_project.dto.CheckInIstegi;
import org.track.data_base_project.dto.CheckoutIstegi;
import org.track.data_base_project.dto.KayitIstegi;
import org.track.data_base_project.dto.KonaklamaHizmetIstegi;
import org.track.data_base_project.dto.KonaklamaHizmetYaniti;
import org.track.data_base_project.dto.KonaklamaYaniti;
import org.track.data_base_project.dto.MisafirYaniti;
import org.track.data_base_project.dto.PersonelYaniti;
import org.track.data_base_project.dto.RezervasyonIstegi;
import org.track.data_base_project.dto.TemizlikGoreviYaniti;
import org.track.data_base_project.service.ResepsiyonService;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;

@RestController//JSON tabanlı REST API uç noktaları
@RequestMapping("/api/resepsiyon")// SecurityConfig'deki "resepsiyon", "yonetici" kuralıyla eşleşir
@RequiredArgsConstructor
public class ResepsiyonController {
    private final ResepsiyonService resepsiyonService;//Resepsiyon operasyon servisi

    @GetMapping("/bilgilerim")//KVKK bilgi alma hakkı: resepsiyon ve yönetici kendi personel bilgilerini görür
    public PersonelYaniti bilgilerim(@AuthenticationPrincipal Jwt jwt) {
        return resepsiyonService.bilgilerim(Integer.parseInt(jwt.getSubject()));
    }

    // yüz yüze gelen misafir için: misafiri bul ya da kaydet, boş oda ara, rezervasyonu aç (direkt 'onaylı')
    @GetMapping("/misafirler")
    public List<MisafirYaniti> misafirleriListele() {
        return resepsiyonService.misafirleriListele();
    }

    @PostMapping("/misafirler")
    @ResponseStatus(HttpStatus.CREATED)
    public MisafirYaniti misafirKaydet(@Valid @RequestBody KayitIstegi istek) {
        return resepsiyonService.misafirKaydet(istek);
    }

    @GetMapping("/odalar/bos")
    public List<Map<String, Object>> bosOdalariAra(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate girisTarihi,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikisTarihi,
        @RequestParam(required = false) Integer odaTipiId
    ) {
        return resepsiyonService.bosOdalariAra(girisTarihi, cikisTarihi, odaTipiId);
    }

    @PostMapping("/misafirler/{misafirId}/rezervasyonlar")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> rezervasyonOlustur(@PathVariable Integer misafirId, @Valid @RequestBody RezervasyonIstegi istek) {
        return resepsiyonService.rezervasyonOlustur(misafirId, istek);
    }

    @PostMapping("/checkin")//"checkin" adresine gelen HTTP POST isteklerini karşılar
    @ResponseStatus(HttpStatus.CREATED)//İşlem başarılı olduğunda Created durum kodu döner
    public KonaklamaYaniti checkInYap(
        @AuthenticationPrincipal Jwt jwt,//oturum açmış kullanıcının JWT token bilgilerini alır
        @Valid @RequestBody CheckInIstegi istek//istek gövdesinden (JSON) gelen veriyi doğrular ve nesneye dönüştürür
    ){
        Integer personelId = Integer.parseInt(jwt.getSubject());//JWT subject = kullanıcı id; servis bunu personel kaydına çevirir
        return resepsiyonService.checkInYap(personelId, istek);//Personel Id ve istek verilerini servis katmanına gönderip sonucu döner
    }

    @PostMapping("/konaklamalar/{id}/hizmetler")
    @ResponseStatus(HttpStatus.CREATED)
    public KonaklamaHizmetYaniti ekHizmetEkle(
        @PathVariable("id") Integer konaklamaId,//Hizmet eklenecek konaklamanın IDsi
        @Valid @RequestBody KonaklamaHizmetIstegi istek// Hizmet ID ve adet bilgisi
    ){
        return resepsiyonService.ekHizmetEkle(konaklamaId, istek);
    }

    @GetMapping("/konaklamalar/{id}/tutar")//"/konaklamalar/{id}/tutar" adresine gelen HTTP GET isteklerini karşılar
    public Map<String, Object> konaklamaTutariGetir(@PathVariable("id") Integer konaklamaId) {
        return resepsiyonService.konaklamaTutariGetir(konaklamaId);
    }

    @PostMapping("/konaklamalar/{id}/checkout")
    public Map<String, Object> checkOutYap(
            @PathVariable("id") Integer konaklamaId,// Çıkışı yapılacak konaklamanın ID'si.
            @Valid @RequestBody CheckoutIstegi istek// Ödeme türü ve kullanılacak puan bilgisi.
    ) {
        return resepsiyonService.checkOutYap(konaklamaId, istek);
    }

    @GetMapping("/bugun-giris-cikis")//Günlük giriş ve çıkış listesi ucu
    public List< Map< String, Object >> bugunGirisCikisListesi() {
        return resepsiyonService.bugunGirisCikisListesi();
    }

    @GetMapping("/odalar/durum")//Odaların güncel durumu ve son temizlik tarihi ucu
    public List< Map< String, Object >> odaGuncelDurumlari() {
        return resepsiyonService.odaGuncelDurumlari();
    }

    @GetMapping("/temizlik")//tüm temizlik görevlerini listeleme ucu
    public List<TemizlikGoreviYaniti> temizlikGorevleriListele() {
        return resepsiyonService.temizlikGorevleriListele();
    }

    @PatchMapping("/temizlik/{id}/tamamla")//Temizlik görevini tamamlama ucu
    public TemizlikGoreviYaniti temizlikGoreviTamamla(@PathVariable("id") Integer gorevId) {
        return resepsiyonService.temizlikGoreviTamamla(gorevId);
    }
}
