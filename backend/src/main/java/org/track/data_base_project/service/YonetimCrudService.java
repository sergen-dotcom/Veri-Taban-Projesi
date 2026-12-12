package org.track.data_base_project.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.track.data_base_project.dto.*;
import org.track.data_base_project.entity.*;
import org.track.data_base_project.repository.*;

import java.util.List;

// Yöneticinin tanım ekranları. Kullanımdaki kaydı silmeyi foreign key engeller, GlobalExceptionHandler 409'a çevirir
@Service
@RequiredArgsConstructor
@Transactional
public class YonetimCrudService {

    private final OdaTipiRepository odaTipiRepository;
    private final OdaRepository odaRepository;
    private final SezonFiyatiRepository sezonFiyatiRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final HizmetEnvanterRepository hizmetEnvanterRepository;
    private final PersonelRepository personelRepository;
    private final KullaniciRepository kullaniciRepository;
    private final PasswordEncoder passwordEncoder;

    // --- Oda tipi ---

    public List<OdaTipiYaniti> odaTipleri() {
        return odaTipiRepository.findAll().stream().map(OdaTipiYaniti::from).toList();
    }

    public OdaTipiYaniti odaTipiEkle(OdaTipiIstegi istek) {
        return odaTipiKaydet(new OdaTipi(), istek);
    }

    public OdaTipiYaniti odaTipiGuncelle(Integer id, OdaTipiIstegi istek) {
        return odaTipiKaydet(bul(odaTipiRepository, id, "Oda tipi"), istek);
    }

    public void odaTipiSil(Integer id) {
        odaTipiRepository.delete(bul(odaTipiRepository, id, "Oda tipi"));
    }

    private OdaTipiYaniti odaTipiKaydet(OdaTipi tip, OdaTipiIstegi istek) {
        tip.setAd(istek.ad());
        tip.setKapasite(istek.kapasite());
        tip.setAciklama(istek.aciklama());
        tip.setTemelFiyat(istek.temelFiyat());
        return OdaTipiYaniti.from(odaTipiRepository.save(tip));
    }

    // --- Oda ---

    public List<OdaYaniti> odalar() {
        return odaRepository.findAll().stream().map(OdaYaniti::from).toList();
    }

    public OdaYaniti odaEkle(OdaIstegi istek) {
        return odaKaydet(new Oda(), istek);
    }

    public OdaYaniti odaGuncelle(Integer id, OdaIstegi istek) {
        return odaKaydet(bul(odaRepository, id, "Oda"), istek);
    }

    public void odaSil(Integer id) {
        odaRepository.delete(bul(odaRepository, id, "Oda"));
    }

    private OdaYaniti odaKaydet(Oda oda, OdaIstegi istek) {
        if (istek.durum() != null && istek.durum() != oda.getDurum()) {
            if (oda.getDurum() == Oda.Durum.dolu || istek.durum() == Oda.Durum.dolu) { // 'dolu'yu check-in/check-out trigger'ları yönetir
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Odanın 'dolu' durumu sadece check-in ve check-out ile değişir");
            }
            oda.setDurum(istek.durum());
        }
        oda.setOdaNo(istek.odaNo());
        oda.setKat(istek.kat());
        oda.setOdaTipi(bul(odaTipiRepository, istek.odaTipiId(), "Oda tipi"));
        return OdaYaniti.from(odaRepository.save(oda));
    }

    // --- Sezon fiyatı ---

    public List<SezonFiyatiYaniti> sezonFiyatlari() {
        return sezonFiyatiRepository.findAll().stream().map(SezonFiyatiYaniti::from).toList();
    }

    public SezonFiyatiYaniti sezonFiyatiEkle(SezonFiyatiIstegi istek) {
        return sezonFiyatiKaydet(new SezonFiyati(), istek);
    }

    public SezonFiyatiYaniti sezonFiyatiGuncelle(Integer id, SezonFiyatiIstegi istek) {
        return sezonFiyatiKaydet(bul(sezonFiyatiRepository, id, "Sezon fiyatı"), istek);
    }

    public void sezonFiyatiSil(Integer id) {
        sezonFiyatiRepository.delete(bul(sezonFiyatiRepository, id, "Sezon fiyatı"));
    }

    private SezonFiyatiYaniti sezonFiyatiKaydet(SezonFiyati sezon, SezonFiyatiIstegi istek) {
        if (istek.bitisTarihi().isBefore(istek.baslangicTarihi())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bitiş tarihi başlangıçtan önce olamaz");
        }
        // aynı güne iki sezon fiyatı düşerse fiyat hesabının (LIMIT 1) hangisini seçeceği belirsiz olur
        boolean cakisiyor = sezonFiyatiRepository.findByOdaTipi_Id(istek.odaTipiId()).stream()
                .filter(s -> !s.getId().equals(sezon.getId()))
                .anyMatch(s -> !s.getBaslangicTarihi().isAfter(istek.bitisTarihi())
                        && !s.getBitisTarihi().isBefore(istek.baslangicTarihi()));
        if (cakisiyor) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu oda tipinin aynı tarihlerde başka bir sezon fiyatı var");
        }
        sezon.setOdaTipi(bul(odaTipiRepository, istek.odaTipiId(), "Oda tipi"));
        sezon.setBaslangicTarihi(istek.baslangicTarihi());
        sezon.setBitisTarihi(istek.bitisTarihi());
        sezon.setGecelikFiyat(istek.gecelikFiyat());
        return SezonFiyatiYaniti.from(sezonFiyatiRepository.save(sezon));
    }

    // --- Ek hizmet ---

    public List<EkHizmetYaniti> ekHizmetler() {
        return ekHizmetRepository.findAll().stream().map(this::ekHizmetYaniti).toList();
    }

    public EkHizmetYaniti ekHizmetEkle(EkHizmetIstegi istek) {
        return ekHizmetKaydet(new EkHizmet(), istek);
    }

    public EkHizmetYaniti ekHizmetGuncelle(Integer id, EkHizmetIstegi istek) {
        return ekHizmetKaydet(bul(ekHizmetRepository, id, "Ek hizmet"), istek);
    }

    public void ekHizmetSil(Integer id) {
        ekHizmetRepository.delete(bul(ekHizmetRepository, id, "Ek hizmet")); // stok kaydı ON DELETE CASCADE ile silinir
    }

    private EkHizmetYaniti ekHizmetKaydet(EkHizmet hizmet, EkHizmetIstegi istek) {
        hizmet.setHizmetAdi(istek.hizmetAdi());
        hizmet.setBirimFiyat(istek.birimFiyat());
        ekHizmetRepository.save(hizmet);
        if (istek.stokMiktari() != null) {
            hizmetEnvanterRepository.findById(hizmet.getId()).ifPresentOrElse(
                    e -> e.setStokMiktari(istek.stokMiktari()),
                    () -> hizmetEnvanterRepository.save(new HizmetEnvanter(hizmet, istek.stokMiktari())));
        }
        return ekHizmetYaniti(hizmet);
    }

    private EkHizmetYaniti ekHizmetYaniti(EkHizmet hizmet) {
        return EkHizmetYaniti.from(hizmet, hizmetEnvanterRepository.findById(hizmet.getId())
                .map(HizmetEnvanter::getStokMiktari).orElse(null));
    }

    // --- Personel (giriş hesabıyla birlikte) ---

    public List<PersonelYaniti> personeller() {
        return personelRepository.findAll().stream().map(PersonelYaniti::from).toList();
    }

    public PersonelYaniti personelEkle(PersonelIstegi istek) {
        if (istek.sifre() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yeni personel için şifre zorunlu");
        }
        return personelKaydet(new Personel(), new Kullanici(), istek);
    }

    public PersonelYaniti personelGuncelle(Integer id, PersonelIstegi istek) {
        Personel personel = bul(personelRepository, id, "Personel");
        return personelKaydet(personel, personel.getKullanici(), istek);
    }

    public void personelSil(Integer id, Integer silenKullaniciId) {
        Personel personel = bul(personelRepository, id, "Personel");
        if (personel.getKullanici().getId().equals(silenKullaniciId)) { // son yönetici kendini silip sistemi kilitlemesin
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kendi hesabınızı silemezsiniz");
        }
        personelRepository.delete(personel);
        kullaniciRepository.delete(personel.getKullanici());
    }

    private PersonelYaniti personelKaydet(Personel personel, Kullanici kullanici, PersonelIstegi istek) {
        if (istek.rol() == Kullanici.Rol.misafir) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Personel rolü resepsiyon veya yonetici olmalı");
        }
        if (istek.sifre() != null) {
            if (!AuthService.bcryptSiniriIcinde(istek.sifre())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Şifre çok uzun (en fazla 72 bayt)");
            }
            kullanici.setSifre(passwordEncoder.encode(istek.sifre()));
        }
        kullanici.setEposta(istek.eposta());
        kullanici.setRol(istek.rol());
        personel.setKullanici(kullaniciRepository.save(kullanici));
        personel.setAd(istek.ad());
        personel.setSoyad(istek.soyad());
        personel.setGorev(istek.gorev());
        personel.setIseGirisTarihi(istek.iseGirisTarihi());
        return PersonelYaniti.from(personelRepository.save(personel));
    }

    private static <T> T bul(JpaRepository<T, Integer> repository, Integer id, String ad) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, ad + " bulunamadı"));
    }
}
