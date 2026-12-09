package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.IslemLog;
import java.util.List;

@Repository 
public interface IslemLogRepository extends JpaRepository<IslemLog , Integer> {
    List<IslemLog>findAllByOrderByZamanDamgasiDesc();//sistem olaylarını  yeniden - eskiye doğru listeler

    List<IslemLog>findByTabloAdiOrderByZamanDamgasiDesc(String tabloAdi);//istenen tablonun ait log kayıtlarını filtreler orn : rezervasyon , misafir , odeme vb..
}
