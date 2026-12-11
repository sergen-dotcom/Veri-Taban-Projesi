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
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public TokenYaniti giris(GirisIstegi istek) {
        Kullanici kullanici = kullaniciRepository.findByEposta(istek.eposta())
                .filter(k -> bcryptSiniriIcinde(istek.sifre()) && passwordEncoder.matches(istek.sifre(), k.getSifre()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-posta veya şifre hatalı"));
        return tokenUret(kullanici);
    }

    @Transactional // Kullanici + Misafir birlikte eklenir ya da hiçbiri eklenmez
    public TokenYaniti kayit(KayitIstegi istek) {
        if (!bcryptSiniriIcinde(istek.sifre())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Şifre çok uzun (en fazla 72 bayt)");
        }
        if (kullaniciRepository.existsByEposta(istek.eposta())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu e-posta zaten kayıtlı");
        }
        Kullanici kullanici = kullaniciRepository.save(
                new Kullanici(istek.eposta(), passwordEncoder.encode(istek.sifre()), Kullanici.Rol.misafir));
        misafirRepository.save(new Misafir(kullanici, istek.tcPasaport(), istek.telefon(),
                istek.dogumTarihi(), istek.ad(), istek.soyad(), 0));
        return tokenUret(kullanici);
    }

    // BCrypt 72 bayttan uzun şifrede hata fırlatır (500); Türkçe harf 2 bayt olduğu için karakter değil bayt sayılır
    private static boolean bcryptSiniriIcinde(String sifre) {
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
