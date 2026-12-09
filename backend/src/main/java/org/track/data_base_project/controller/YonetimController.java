package org.track.data_base_project.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.track.data_base_project.entity.IslemLog;
import org.track.data_base_project.service.YonetimService;
import java.util.List; 
import java.util.Map;

@RequiredArgsConstructor
@RequestMapping("/api/yonetim")
@RestController
public class YonetimController {
    private final YonetimService yonetimService;

    @GetMapping("/raporlar/aylik")//Aylık doluluk ve gelir raporu ucu
    public Map<String, Object> aylikDolulukGelirRaporu(
        @RequestParam Integer yil,// Raporlanacak yıl örn 2026
        @RequestParam Integer ay// Raporlanacak ay 1-12 arası
    ) {
        return yonetimService.aylikDolulukGelirRaporu(yil, ay);
    }

    @GetMapping("/loglar")//veritabanı trigger denetim loglarını listeleme ucu
    public List<IslemLog> islemLoglariniGetir() {
        return yonetimService.tumIslemLoglari();
    }

    @GetMapping("/sadakat")
    public List< Map< String, Object >> misafirSadakatRaporu() {
        return yonetimService.misafirSadakatRaporu();
    }
}
