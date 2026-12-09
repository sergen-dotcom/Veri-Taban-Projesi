package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.SezonFiyati;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository 
public interface SezonFiyatiRepository extends JpaRepository<SezonFiyati, Integer> {
    List<SezonFiyati>findByOdaTipi_Id(Integer odaTipiId);//belirli bir oda tipine ait tüm sezon fiyatlarını getirir

    @Query("SELECT sf FROM SezonFiyati sf WHERE sf.odaTipi.id = :odaTipiId AND :tarih BETWEEN sf.baslangicTarihi AND sf.bitisTarihi")
    Optional<SezonFiyati>findAktifSezonFiyati(@Param("odaTipiId") Integer odaTipiId , @Param("tarih") LocalDate tarih);//verilen tarih ve oda bilgisi için geçerli olan aktif sezon bilgisidir
}
