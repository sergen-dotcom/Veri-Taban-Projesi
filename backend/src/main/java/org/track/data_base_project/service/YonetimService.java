package org.track.data_base_project.service;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import org.track.data_base_project.repository.StoredProcedureRepository;
import org.track.data_base_project.repository.IslemLogRepository;
import org.track.data_base_project.entity.IslemLog;
import java.util.List; 
import java.util.Map;

@Service 
@RequiredArgsConstructor
public class YonetimService {
    private final StoredProcedureRepository storedProcedureRepository;
    private final IslemLogRepository islemLogRepository;

    public Map<String, Object> aylikDolulukGelirRaporu(Integer yil, Integer ay) {//belirtilen yıl ve ay için doluluk yüzdesi ve toplam gelir
        return storedProcedureRepository.aylikDolulukGelirRaporu(yil, ay);
    }

    public List<IslemLog> tumIslemLoglari() {//Triggerların IslemLog tablosuna otomatik kaydettiği tüm INSERT , UPDATE , DELETE hareketleri
        return islemLogRepository.findAll(Sort.by(Sort.Direction.DESC, "id")); // En son gerçekleşen logu en üstte döner.
    }

    public List< Map< String, Object >>misafirSadakatRaporu() {//misafirlerin toplam puanlarını ve sadakat seviyelerini listeler
        return storedProcedureRepository.misafirSadakatListesi();
    }
}
