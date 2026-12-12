package org.track.data_base_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.track.data_base_project.dto.*;
import org.track.data_base_project.service.YonetimCrudService;

import java.util.List;

// SecurityConfig: /api/yonetim/** sadece yönetici
@RestController
@RequestMapping("/api/yonetim")
@RequiredArgsConstructor
public class YonetimCrudController {

    private final YonetimCrudService service;

    @GetMapping("/oda-tipleri")
    public List<OdaTipiYaniti> odaTipleri() {
        return service.odaTipleri();
    }

    @PostMapping("/oda-tipleri")
    @ResponseStatus(HttpStatus.CREATED)
    public OdaTipiYaniti odaTipiEkle(@Valid @RequestBody OdaTipiIstegi istek) {
        return service.odaTipiEkle(istek);
    }

    @PutMapping("/oda-tipleri/{id}")
    public OdaTipiYaniti odaTipiGuncelle(@PathVariable Integer id, @Valid @RequestBody OdaTipiIstegi istek) {
        return service.odaTipiGuncelle(id, istek);
    }

    @DeleteMapping("/oda-tipleri/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void odaTipiSil(@PathVariable Integer id) {
        service.odaTipiSil(id);
    }

    @GetMapping("/odalar")
    public List<OdaYaniti> odalar() {
        return service.odalar();
    }

    @PostMapping("/odalar")
    @ResponseStatus(HttpStatus.CREATED)
    public OdaYaniti odaEkle(@Valid @RequestBody OdaIstegi istek) {
        return service.odaEkle(istek);
    }

    @PutMapping("/odalar/{id}")
    public OdaYaniti odaGuncelle(@PathVariable Integer id, @Valid @RequestBody OdaIstegi istek) {
        return service.odaGuncelle(id, istek);
    }

    @DeleteMapping("/odalar/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void odaSil(@PathVariable Integer id) {
        service.odaSil(id);
    }

    @GetMapping("/sezon-fiyatlari")
    public List<SezonFiyatiYaniti> sezonFiyatlari() {
        return service.sezonFiyatlari();
    }

    @PostMapping("/sezon-fiyatlari")
    @ResponseStatus(HttpStatus.CREATED)
    public SezonFiyatiYaniti sezonFiyatiEkle(@Valid @RequestBody SezonFiyatiIstegi istek) {
        return service.sezonFiyatiEkle(istek);
    }

    @PutMapping("/sezon-fiyatlari/{id}")
    public SezonFiyatiYaniti sezonFiyatiGuncelle(@PathVariable Integer id, @Valid @RequestBody SezonFiyatiIstegi istek) {
        return service.sezonFiyatiGuncelle(id, istek);
    }

    @DeleteMapping("/sezon-fiyatlari/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sezonFiyatiSil(@PathVariable Integer id) {
        service.sezonFiyatiSil(id);
    }

    @GetMapping("/ek-hizmetler")
    public List<EkHizmetYaniti> ekHizmetler() {
        return service.ekHizmetler();
    }

    @PostMapping("/ek-hizmetler")
    @ResponseStatus(HttpStatus.CREATED)
    public EkHizmetYaniti ekHizmetEkle(@Valid @RequestBody EkHizmetIstegi istek) {
        return service.ekHizmetEkle(istek);
    }

    @PutMapping("/ek-hizmetler/{id}")
    public EkHizmetYaniti ekHizmetGuncelle(@PathVariable Integer id, @Valid @RequestBody EkHizmetIstegi istek) {
        return service.ekHizmetGuncelle(id, istek);
    }

    @DeleteMapping("/ek-hizmetler/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ekHizmetSil(@PathVariable Integer id) {
        service.ekHizmetSil(id);
    }

    @GetMapping("/personeller")
    public List<PersonelYaniti> personeller() {
        return service.personeller();
    }

    @PostMapping("/personeller")
    @ResponseStatus(HttpStatus.CREATED)
    public PersonelYaniti personelEkle(@Valid @RequestBody PersonelIstegi istek) {
        return service.personelEkle(istek);
    }

    @PutMapping("/personeller/{id}")
    public PersonelYaniti personelGuncelle(@PathVariable Integer id, @Valid @RequestBody PersonelIstegi istek) {
        return service.personelGuncelle(id, istek);
    }

    @DeleteMapping("/personeller/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void personelSil(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt) {
        service.personelSil(id, Integer.valueOf(jwt.getSubject()));
    }
}
