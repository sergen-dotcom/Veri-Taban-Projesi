package org.track.data_base_project.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.Odeme;

@Repository 
public interface OdemeRepository extends JpaRepository<Odeme , Integer>{
    List<Odeme>findByKonaklama_Id(Integer konaklamaId);//konaklamada ki tüm ödeme bilgilerini getirir

    List<Odeme>findByOdemeTuru(Odeme.OdemeTuru odemeTuru);//nakit veya kart ödemelerini listeler.
}
