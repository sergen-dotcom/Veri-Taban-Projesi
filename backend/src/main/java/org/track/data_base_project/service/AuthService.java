package org.track.data_base_project.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.track.data_base_project.dto.*;
import org.track.data_base_project.entity.*;
import org.track.data_base_project.repository.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final EpostaService epostaService;

    public TokenYaniti giris(GirisIstegi istek) {
        Kullanici kullanici = kullaniciRepository.findByEposta(istek.eposta())
                .filter(k -> bcryptSiniriIcinde(istek.sifre()) && passwordEncoder.matches(istek.sifre(), k.getSifre()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-posta veya şifre hatalı"));
        if (!kullanici.getEpostaOnayli()) { // şifre doğru ama e-postadaki onay linkine henüz tıklanmamış
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "E-posta adresinizi onaylamadan giriş yapamazsınız");
        }
        return tokenUret(kullanici);
    }

    // kayıtta token verilmez: misafir önce e-postadaki linkle hesabını onaylar, sonra giriş yapar
    @Transactional // misafirKaydet aynı sınıftan çağrıldığı için transaction burada açılır
    public Map<String, String> kayit(KayitIstegi istek) {
        misafirKaydet(istek);
        return Map.of("mesaj", "Hesabınız oluşturuldu. E-postanıza gelen linke tıklayarak hesabınızı onaylayın.");
    }

    @Transactional
    public String epostaOnayla(String kod) { // linke bir kez tıklanır, kod silinir ve hesap kalıcı onaylı olur
        Kullanici kullanici = kullaniciRepository.findByOnayKodu(kod)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Onay linki geçersiz veya daha önce kullanılmış"));
        kullanici.setEpostaOnayli(true);
        kullanici.setOnayKodu(null);
        return "Hesabınız onaylandı, giriş yapabilirsiniz.";
    }

    // misafirin kendi kaydı ve resepsiyonun yüz yüze gelen misafiri kaydetmesi bunu kullanır
    @Transactional // Kullanici + Misafir birlikte eklenir ya da hiçbiri eklenmez
    public Misafir misafirKaydet(KayitIstegi istek) {
        if (!bcryptSiniriIcinde(istek.sifre())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Şifre çok uzun (en fazla 72 bayt)");
        }
        if (kullaniciRepository.existsByEposta(istek.eposta())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu e-posta zaten kayıtlı");
        }
        Kullanici yeni = new Kullanici(istek.eposta(), passwordEncoder.encode(istek.sifre()), Kullanici.Rol.misafir);
        yeni.setEpostaOnayli(false); // e-postadaki linke tıklanınca onaylanır
        yeni.setOnayKodu(UUID.randomUUID().toString());
        Kullanici kullanici = kullaniciRepository.save(yeni);
        Misafir yeniMisafir = new Misafir(kullanici, istek.tcPasaport(), istek.telefon(),
                istek.dogumTarihi(), istek.ad(), istek.soyad(), 0);
        yeniMisafir.setKvkkOnayZamani(LocalDateTime.now()); // açık rızanın ne zaman verildiği saklanır
        Misafir misafir = misafirRepository.save(yeniMisafir);
        epostaService.hesapOnayi(kullanici, istek.ad()); // "hesabınız oluşturuldu" + onay linki
        return misafir;
    }

    // BCrypt 72 bayttan uzun şifrede hata fırlatır (500); Türkçe harf 2 bayt olduğu için karakter değil bayt sayılır
    static boolean bcryptSiniriIcinde(String sifre) {
        return sifre.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private TokenYaniti tokenUret(Kullanici kullanici) {
        Instant simdi = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(kullanici.getId().toString()) // kullanici id
                .claim("eposta", kullanici.getEposta())
                .claim("rol", kullanici.getRol().name())
                .issuedAt(simdi)
                .expiresAt(simdi.plus(8, ChronoUnit.HOURS))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenYaniti(token, kullanici.getRol().name());
    }
}
