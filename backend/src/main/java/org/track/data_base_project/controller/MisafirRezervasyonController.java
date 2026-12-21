package org.track.data_base_project.controller;

import jakarta.validation.Valid; //gelen JSON isteğindeki @NotNull , @Min kurallarını doğrular
import lombok.RequiredArgsConstructor; // final servis bağımlılığı için constructor oluşturur
import org.springframework.format.annotation.DateTimeFormat; // URL query parametrelerindeki tarih formatını çözer
import org.springframework.http.HttpStatus; // 201 Created durum kodunu döndürmek için kullanılır
import org.springframework.security.core.annotation.AuthenticationPrincipal; //JWT token bilgisine doğrudan erişim sağlar
import org.springframework.security.oauth2.jwt.Jwt; // çözümlenmiş JWT nesnesi
import org.springframework.web.bind.annotation.*; // @RestController , @GetMapping , @PostMapping vb. anotasyonlar
import org.track.data_base_project.dto.MisafirBilgileri;
import org.track.data_base_project.dto.RezervasyonIstegi; // Rezervasyon oluşturma DTO su
import org.track.data_base_project.dto.RezervasyonYaniti; //Rezervasyon yanıt DTO su
import org.track.data_base_project.service.MisafirRezervasyonService; //İş mantığı servisi
import java.time.LocalDate; 
import java.util.List; 
import java.util.Map; 

@RestController//Rest API uçlarını belirtir
@RequestMapping("/api/misafir")//SecurityConfig'deki hasRole("misafir") kuralıyla birebir eşleşen kök URL
@RequiredArgsConstructor
public class MisafirRezervasyonController {
    private final MisafirRezervasyonService misafirRezervasyonService; //Rezervasyon ve oda arama servisi

    @GetMapping("/odalar/bos")//"/odalar/bos" adresine gelen HTTP GET isteklerini karşılar
    public List< Map< String, Object >> bosOdalariListele(//uygun odaların bilgilerini liste ve anahtar-değer JSON formatında döner
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate girisTarihi,//URL den zorunlu giriş tarihi
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikisTarihi,// URL den zorunlu çıkış tarihi
        @RequestParam(required = false) Integer odaTipiId,// isteğe bağlı oda tipi ID filtresini alır . gönderilmezse null olur
        @RequestParam(required = false) String olanaklar//isteğe bağlı oda olanakları filtresini alır
    ){
        return misafirRezervasyonService.bosOdalariAra(girisTarihi, cikisTarihi, odaTipiId, olanaklar);//Filtreleri servis katmanına gönderip uygun odaları getirir
    }

    @GetMapping("/fiyat-teklifi")//Fiyat teklifi alma ucu
    public Map<String, Object> fiyatTeklifiAl(
        @AuthenticationPrincipal Jwt jwt, // Giriş yapan kullanıcının JWT token
        @RequestParam Integer odaId, //seçilen oda Id
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate girisTarihi,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikisTarihi,
        @RequestParam(required = false) String kampanyaKodu
    ){
        Integer kullaniciId = Integer.parseInt(jwt.getSubject()); //Token subject alanından Kullanici idyi alır
        return misafirRezervasyonService.fiyatTeklifiHesapla(kullaniciId, odaId, girisTarihi, cikisTarihi, kampanyaKodu);
    }

    @PostMapping("/rezervasyonlar")//Yeni rezervasyon oluşturma ucu POST 
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> rezervasyonOlustur(
        @AuthenticationPrincipal Jwt jwt,//giriş yapan kullanıcının JWT token
        @Valid @RequestBody RezervasyonIstegi istek// Doğrulanmış rezervasyon istek
    ){
        Integer kullaniciId = Integer.parseInt(jwt.getSubject()); //tokenden kullanıcı IDsini okur
        return misafirRezervasyonService.rezervasyonOlustur(kullaniciId, istek);
    }

    @PostMapping("/rezervasyonlar/{id}/iptal")//rezervasyon iptal etme ucu
    public Map<String, Object> rezervasyonIptalEt(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable("id") Integer rezervasyonId//URL den gelecek iptal edilecek rezervasyon id
    ){
        Integer kullaniciId = Integer.parseInt(jwt.getSubject());
        return misafirRezervasyonService.rezervasyonIptalEt(kullaniciId, rezervasyonId);
    }

    @GetMapping("/rezervasyonlar")//misafirin kendi rezervasyonlarını listeleme ucu
    public List<RezervasyonYaniti> kendiRezervasyonlarim(@AuthenticationPrincipal Jwt jwt){
        Integer kullaniciId = Integer.parseInt(jwt.getSubject());
        return misafirRezervasyonService.kendiRezervasyonlarim(kullaniciId);
    }

    @GetMapping("/bilgilerim")//KVKK bilgi alma hakkı: misafirin kendi kişisel verileri
    public MisafirBilgileri bilgilerim(@AuthenticationPrincipal Jwt jwt){
        return misafirRezervasyonService.bilgilerim(Integer.parseInt(jwt.getSubject()));
    }

    @GetMapping("/puan")//misafirin kendi puanı, sadakat seviyesi ve indirim oranı
    public Map<String, Object> puanBilgisi(@AuthenticationPrincipal Jwt jwt){
        return misafirRezervasyonService.puanBilgisi(Integer.parseInt(jwt.getSubject()));
    }
}
