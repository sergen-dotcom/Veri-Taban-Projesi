package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;//temel veritabanı işlemlerini örneğin kaydetme, silme , bulma vb. hazır sunar.
import org.springframework.stereotype.Repository;//bu sınıfın bir veritabanı erişim katmanı (Repository) olduğunu Spring'e bildirir.
import org.track.data_base_project.entity.Kullanici;//veri tabanı tablosunu temsil eden Kullanici varlık sınıfını içe aktarır.
import java.util.Optional;//Sorgu sonucunda veri bulunamazsa NullPointerException hatası olmasın diye kullanılan Optional sınıfıdır.

@Repository//Springe bu arayüzün veritabanı işlemleri yapan bir bileşen olduğunu bildirir.
public interface KullaniciRepository extends JpaRepository<Kullanici, Integer> {//Kullanici entity'si ve Integer tipindeki ID için hazır CRUD metotlarını miras alan repository arayüzüdür.

    Optional<Kullanici> findByEposta(String eposta);//eposta adresinden kullanıcıyı bulur (login tarafında kullanılacak)

    boolean existsByEposta(String eposta);//kayıt olurken aynı eposta daha önce alınmış mı diye kontrol eder

    Optional<Kullanici> findByOnayKodu(String onayKodu);//e-posta onay linkindeki koddan kullanıcıyı bulur
}