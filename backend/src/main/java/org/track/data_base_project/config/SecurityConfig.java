package org.track.data_base_project.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable()) // token ile çalışıyoruz, cookie yok
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/giris", "/api/auth/kayit", "/api/auth/onay", "/error").permitAll()
                .requestMatchers("/api/yonetim/**").hasRole("yonetici")
                .requestMatchers("/api/resepsiyon/**").hasAnyRole("resepsiyon", "yonetici")
                .requestMatchers("/api/misafir/**").hasRole("misafir")
                .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(rolDonusturucu())));
        return http.build();
    }

    // token'daki "rol" claim'i -> ROLE_misafir / ROLE_resepsiyon / ROLE_yonetici
    private JwtAuthenticationConverter rolDonusturucu() {
        JwtGrantedAuthoritiesConverter roller = new JwtGrantedAuthoritiesConverter();
        roller.setAuthoritiesClaimName("rol");
        roller.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roller);
        return converter;
    }

    @Bean
    SecretKey jwtAnahtari(@Value("${jwt.secret}") String secret) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) { // HS256 en az 32 bayt ister; kısa anahtar ilk girişte değil açılışta fark edilsin
            throw new IllegalStateException("JWT_SECRET en az 32 karakter olmalı");
        }
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey anahtar) {
        return NimbusJwtDecoder.withSecretKey(anahtar).build();
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey anahtar) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(anahtar));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // örnek verideki $2y$ hash'leri de doğrular
    }
}
