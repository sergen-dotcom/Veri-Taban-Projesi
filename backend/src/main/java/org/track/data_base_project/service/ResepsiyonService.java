package org.track.data_base_project.service;

import lombok.RequiredArgsConstructor;//final bağımlılıklar için otomatik constructor üretir
import org.springframework.http.HttpStatus;// HTTP durum kodları için kullanılır
import org.springframework.stereotype.Service;//Spring servis bileşeni anotasyonu
import org.springframework.transaction.annotation.Transactional;//veritabanı işlemlerini transaction bütünlüğünde çalıştırır
import org.springframework.web.server.ResponseStatusException;//kayıt bulunamadığında HTTP 404 fırlatır
import org.track.data_base_project.dto.CheckInIstegi;// Check-in istek DTO
import org.track.data_base_project.dto.CheckoutIstegi;// Check-out istek DTO
import org.track.data_base_project.dto.KonaklamaHizmetIstegi;// Ek hizmet istek DTO
import org.track.data_base_project.dto.KonaklamaHizmetYaniti;// yanıt DTO'ları: entity yerine döner, şifre hash'i sızmaz
import org.track.data_base_project.dto.KonaklamaYaniti;
import org.track.data_base_project.dto.RezervasyonYaniti;
import org.track.data_base_project.dto.TemizlikGoreviYaniti;
import org.track.data_base_project.entity.*;//Konaklama , Rezervasyon , EkHizmet , KonaklamaHizmeti , TemizlikGorevleri , Kullanici
import org.track.data_base_project.repository.*;//İlgili JPA repositoryleri ve StoredProcedureRepository
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ResepsiyonService {
    private final StoredProcedureRepository storedProcedureRepository; // Saklı prosedür ve View çağrıları
    private final RezervasyonRepository rezervasyonRepository;
    private final KonaklamaRepository konaklamaRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final KonaklamaHizmetiRepository konaklamaHizmetiRepository;
    private final TemizlikGorevleriRepository temizlikGorevleriRepository;
    private final PersonelRepository personelRepository;

    @Transactional(readOnly = true)
    public List<RezervasyonYaniti> bekleyenRezervasyonlar() {// resepsiyonun onaylaması gereken rezervasyonlar
        return rezervasyonRepository.findByDurum(Rezervasyon.Durum.beklemede).stream().map(RezervasyonYaniti::from).toList();
    }

    @Transactional
    public RezervasyonYaniti rezervasyonOnayla(Integer rezervasyonId) {// beklemedeki rezervasyonu onaylar; değişiklik trg_rezervasyon_islem_log ile loglanır
        Rezervasyon rezervasyon = rezervasyonRepository.findById(rezervasyonId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadı"));
        if (rezervasyon.getDurum() != Rezervasyon.Durum.beklemede) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sadece beklemedeki rezervasyon onaylanabilir");
        }
        rezervasyon.setDurum(Rezervasyon.Durum.onaylı);
        return RezervasyonYaniti.from(rezervasyon);// transaction bitince UPDATE yazılır
    }

    @Transactional//Rezervasyon için Check-in kaydı açar.
    public KonaklamaYaniti checkInYap(Integer personelKullaniciId, CheckInIstegi istek) {
        Rezervasyon rezervasyon = rezervasyonRepository.findById(istek.rezervasyonId())// rezervasyonu bulur
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadı"));

        Personel personel = personelRepository.findByKullanici_Id(personelKullaniciId)// token'daki kullanıcı id'sine bağlı personeli bulur
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Personel kaydı bulunamadı"));

        Konaklama konaklama = new Konaklama();// yeni konaklama kaydı oluşturur
        konaklama.setRezervasyon(rezervasyon);// İlgili rezervasyonu bağlar
        konaklama.setIslemYapanPersonel(personel);// Check-in işlemini onaylayan personeli kaydeder.
        konaklama.setGercekGiris(LocalDateTime.now());// gerçekleşen check-in saatini yazar.

        return KonaklamaYaniti.from(konaklamaRepository.save(konaklama));// Kayıt sırasında trigger kontrolleri devreye girer
    }

    @Transactional
    public KonaklamaHizmetYaniti ekHizmetEkle(Integer konaklamaId, KonaklamaHizmetIstegi istek) {
        Konaklama konaklama = konaklamaRepository.findById(konaklamaId)//konaklama kaydını bulur
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Konaklama bulunamadı"));

        EkHizmet ekHizmet = ekHizmetRepository.findById(istek.hizmetId())//Eklenmek istenen hizmeti bulur
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ek hizmet bulunamadı"));

        KonaklamaHizmeti kayit = new KonaklamaHizmeti();//yeni konaklama hizmeti 
        kayit.setKonaklama(konaklama);// konaklamaya bağlar
        kayit.setEkHizmet(ekHizmet);// hizmet türünü bağlar
        kayit.setAdet(istek.adet());//Tüketilen adedi yazar
        kayit.setTarih(LocalDateTime.now());// Hizmetin eklendiği zamanı yazar

        return KonaklamaHizmetYaniti.from(konaklamaHizmetiRepository.save(kayit));// Trigger stok kontrolü yapar ve envanterden düşer
    }

    public Map<String, Object> konaklamaTutariGetir(Integer konaklamaId){//Aktif konaklamanın anlık oda + ek hizmet toplam tutarını hesaplar
        return storedProcedureRepository.konaklamaTutariHesapla(konaklamaId);
    }

    public Map<String, Object> checkOutYap(Integer konaklamaId, CheckoutIstegi istek) {//konaklama ID ve ödeme bilgilerini alarak çıkış  işlemini başlatır
        return storedProcedureRepository.checkoutYap(konaklamaId, istek.odemeTuru(), istek.kullanilacakPuan());//veri tabanındaki stored procedure çağırıp ödeme ve puan düşümüyle çıkışı tamamlar
    }

    public List< Map< String, Object >> bugunGirisCikisListesi() {// gün içinde giriş ve çıkış yapacak misafirlerin listesini getirir
        return storedProcedureRepository.bugunGirisCikisListesi();
    }

    public List< Map< String, Object >> odaGuncelDurumlari() {//Oteldeki tüm odaların anlık doluluk , temizlik veya bakım durumlarını getirir
        return storedProcedureRepository.odaGuncelDurumListesi();
    }

    @Transactional(readOnly = true)//DTO'ya çevirirken lazy oda/personel bilgisi okunabilsin
    public List<TemizlikGoreviYaniti> temizlikGorevleriListele() {// Sistemdeki tüm oda temizlik görevlerini listeler
        return temizlikGorevleriRepository.findAll().stream().map(TemizlikGoreviYaniti::from).toList();
    }

    @Transactional
    public TemizlikGoreviYaniti temizlikGoreviTamamla(Integer gorevId) {
        TemizlikGorevleri gorev = temizlikGorevleriRepository.findById(gorevId)// Temizlik görevini bulur
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Temizlik görevi bulunamadı"));

        gorev.setDurum(TemizlikGorevleri.Durum.Tamamlandı);// Görev durumunu tamamlandı yapar trigger odayı 'bos' durumuna çeker
        gorev.setTamamlanmaZamani(LocalDateTime.now());// Temizliğin bittiği zamanı kaydeder

        return TemizlikGoreviYaniti.from(temizlikGorevleriRepository.save(gorev));// Güncellenmiş görevi döndürür
    }
}
