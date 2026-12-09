package org.track.data_base_project.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.KonaklamaHizmeti;

@Repository
public interface KonaklamaHizmetiRepository extends JpaRepository<KonaklamaHizmeti , Integer> {
    List<KonaklamaHizmeti>findByKonaklama_IdOrderByTarihAsc(Integer konaklamaId);//konaklamaya ait tüm ek hizmetlerinin harcamalarını kronolojik olarak getirir
}
