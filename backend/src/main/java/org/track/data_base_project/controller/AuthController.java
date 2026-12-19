package org.track.data_base_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.track.data_base_project.dto.*;
import org.track.data_base_project.service.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/giris")
    public TokenYaniti giris(@Valid @RequestBody GirisIstegi istek) {
        return authService.giris(istek);
    }

    @PostMapping("/kayit")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> kayit(@Valid @RequestBody KayitIstegi istek) {
        return authService.kayit(istek);
    }

    @GetMapping("/onay") // e-postadaki linke tıklanınca hesap onaylanır (token gerekmez)
    public String epostaOnayla(@RequestParam String kod) {
        return authService.epostaOnayla(kod);
    }

    // token geçerli mi, kim olarak giriş yapılmış
    @GetMapping("/ben")
    public Map<String, Object> ben(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("id", jwt.getSubject(), "eposta", jwt.getClaimAsString("eposta"), "rol", jwt.getClaimAsString("rol"));
    }
}
