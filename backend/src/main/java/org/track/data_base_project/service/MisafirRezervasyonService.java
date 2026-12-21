package org.track.data_base_project.service;

import lombok.RequiredArgsConstructor;//final için oto constructor üretir
import org.springframework.http.HttpStatus;//HTTP hata kodları için kullanılır
import org.springframework.stereotype.Service;//spring service anotasyonudur
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;//kayıt bulunamadığında http hatası fırlatır
import org.track.data_base_project.dto.MisafirBilgileri;
import org.track.data_base_project.dto.RezervasyonIstegi;//Rezervasyon oluşturma dtosu
import org.track.data_base_project.dto.RezervasyonYaniti;
import org.track.data_base_project.entity.Misafir;//misafir entity sınıfıdr
import org.track.data_base_project.entity.Rezervasyon;//rezervasyon entity sınıfıdır
import org.track.data_base_project.repository.MisafirRepository;//kullanıcı id misafir profiline ulaşırız
import org.track.data_base_project.repository.RezervasyonRepository;//misafirin rezervasyon geçmişini listeler
import org.track.data_base_project.repository.StoredProcedureRepository;//saklı prosedür çağrıları için
import java.time.LocalDate;
import java.util.List;
import java.util.Map;//prosedür sonuçlarını döndürür

@Service//misafir tarafındaki arama , fiyat , rezervasyon işlemleri
@RequiredArgsConstructor//bağımlılıkları constructor üzerinden classa ekler
public class MisafirRezervasyonService {
    private final StoredProcedureRepository storedProcedureRepository;//saklı prosedür yürütücüsü
    private final MisafirRepository misafirRepository;//giriş yapan kullanıcının kaydını bulur
    private final RezervasyonRepository rezervasyonRepository;//rezervasyon sorguları için
    private final EpostaService epostaService;//rezervasyon bilgisi e-postası

    private Misafir misafirGetir(Integer kullaniciId){//tokendeki kullanıcı idsinden başlı misafiri getirir
        return misafirRepository.findByKullanici_Id(kullaniciId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Misafir Profili Bulunamadı"));
    }

    public List< Map< String, Object >>bosOdalariAra(LocalDate girisTarihi , LocalDate cikisTarihi , Integer odaTipiId , String olanaklar){//istenen tarih aralığında , oda tipi ve olanakları listeler
        return storedProcedureRepository.bosOdalariListele(girisTarihi , cikisTarihi , odaTipiId , olanaklar);
    }

    public Map<String , Object>fiyatTeklifiHesapla(Integer kullaniciId , Integer odaId , LocalDate girisTarihi , LocalDate cikisTarihi , String kampanyaKodu){//seçilen oda ve tarihleri için indirimli fiyat teklşifi hesaplar
        Misafir misafir = misafirGetir(kullaniciId);//giriş yapan müşterinin sadakat indirimi için ID alır
        return storedProcedureRepository.fiyatTeklifiAl(odaId , girisTarihi , cikisTarihi , misafir.getId() , kampanyaKodu);
    }

    public Map<String , Object>rezervasyonOlustur(Integer kullaniciId, RezervasyonIstegi istek){//çakışma , kapasite aşımı veya geçersiz kampanya durumunda SQL den gelen 45000 hatası 409 olarak döner
        Misafir misafir = misafirGetir(kullaniciId);//giriş yapan misafiri bulur
        Map<String, Object> sonuc = storedProcedureRepository.rezervasyonOlustur(
            misafir.getId(), //rezervasyon sahibi misafir id
            istek.odaId(), // seçilen oda ID
            istek.girisTarihi(), //giriş tarihi
            istek.cikisTarihi(), //çıkış tarihi
            istek.kisiSayisi(), // kişi sayısı
            istek.kampanyaKodu() // varsa kampanya kodu
        );
        epostaService.rezervasyonBilgisi(sonuc); // prosedür commit ettikten sonra misafire rezervasyon bilgisi gider
        return sonuc;
    }

    public Map<String , Object>rezervasyonIptalEt(Integer kullaniciId, Integer rezervasyonId){//Misafirin kendi rezervasyonunu iptal etmesini sağlar
        Misafir misafir = misafirGetir(kullaniciId);
        Rezervasyon rezervasyon = rezervasyonRepository.findById(rezervasyonId)//iptal edilmek istenen rezervasyon
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadı"));
        
        if (!rezervasyon.getMisafir().getId().equals(misafir.getId())){//başka bir müşterinin rezervasyonu iptal etmesini önler
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu rezervasyonu iptal etme yetkiniz yok");
        }
        return storedProcedureRepository.rezervasyonIptalEt(rezervasyonId);//iptal prosedürünü çalıştırır
    }

    @Transactional(readOnly = true)//DTO'ya çevirirken lazy oda bilgisi okunabilsin
    public List<RezervasyonYaniti> kendiRezervasyonlarim(Integer kullaniciId){//giriş yapan misafirin geçmiş ve aktif tüm rezervasyonlarını listeler
        Misafir misafir = misafirGetir(kullaniciId);
        return rezervasyonRepository.findByMisafir_Id(misafir.getId()).stream().map(RezervasyonYaniti::from).toList();//entity yerine DTO: şifre hash'i JSON'a sızmaz
    }

    @Transactional(readOnly = true) // e-posta için Kullanici (lazy) okunur
    public MisafirBilgileri bilgilerim(Integer kullaniciId){//KVKK: misafirin kendi kişisel verileri
        return MisafirBilgileri.from(misafirGetir(kullaniciId));
    }

    public Map<String, Object> puanBilgisi(Integer kullaniciId){//misafirin toplam puanı, sadakat seviyesi ve seviyenin rezervasyon indirimi
        return storedProcedureRepository.misafirPuanBilgisi(misafirGetir(kullaniciId).getId());
    }
}
