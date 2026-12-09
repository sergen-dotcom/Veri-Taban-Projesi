package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param; 
import org.track.data_base_project.entity.OzelGun;
import java.time.LocalDate;
import java.util.List;

@Repository 
public interface OzelGunRepository extends JpaRepository<OzelGun , Integer> {
    @Query("SELECT oz FROM OzelGun oz WHERE :tarih BETWEEN oz.baslangicTarihi AND oz.bitisTarihi AND (oz.odaTipi IS NULL OR oz.odaTipi.id = :odaTipiId)")
    List<OzelGun> findAktifOzelGunler(@Param("tarih") LocalDate tarih , @Param("odaTipiId")Integer odaTipiId);
}
