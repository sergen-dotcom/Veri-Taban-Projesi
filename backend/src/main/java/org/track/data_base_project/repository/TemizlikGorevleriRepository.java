package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.TemizlikGorevleri;
import java.util.List;

@Repository//TemizlikGorevleri tablosu için veritabanı erişimidir.
public interface TemizlikGorevleriRepository extends JpaRepository<TemizlikGorevleri , Integer>{
    List<TemizlikGorevleri>findByDurum(TemizlikGorevleri.Durum durum);//temizliklerin beklemede , yapılıyor , tamamlandı listeler

    List<TemizlikGorevleri>findByPersonel_Id(Integer personelId);//kat hizmetleri personelinin atanan görevlerini getirir

    List<TemizlikGorevleri>findByOda_Id(Integer odaId);//odanın geçmiş ve şimdiki temizlik kayıtlarını getirir
}
