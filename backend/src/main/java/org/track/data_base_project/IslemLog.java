package org.track.data_base_project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "IslemLog")
@Getter
@Setter
@NoArgsConstructor

public class IslemLog {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Setter(AccessLevel.NONE) 
    private Integer id;

    @Column(name="tablo_adi" , nullable=false , length = 50)//hangi tabloda işlem yapılıcak örneğin rezervasyon , oda , misafir
    private String tabloAdi;

    @Enumerated(EnumType.STRING)//islem_turu enum ekleme , guncelleme , silme
    @Column(name="islem_turu" , nullable = false)
    private IslemTuru islemTuru;

    @Column(name = "eski_deger" , columnDefinition = "TEXT")//değişiklikten önceki eski durumu TEXT nedeni uzun içerikler için kullanılır.
    private String eskiDeger;

    @Column(name="yeni_deger" , columnDefinition ="TEXT")//değişiklikten sonra ki yeni durum
    private String yeniDeger;

    @Column(name = "zaman_damgasi" , updatable = false)//log kaydının düştüğü zaman.
    private LocalDateTime zamanDamgasi;

    
    @PrePersist//kayıt veritabanına ilk kez eklenmeden hemen önce sistem saatini oto. atar.
    protected void onLog() {
        if(this.zamanDamgasi==null){
            this.zamanDamgasi=LocalDateTime.now();
        }

    }

    //özel constructor yeni log kaydı oluştururken kullanmak için
    public IslemLog(String tabloAdi , IslemTuru islemTuru , String eskiDeger , String yeniDeger) {
        this.tabloAdi = tabloAdi;
        this.islemTuru = islemTuru;
        this.eskiDeger = eskiDeger;
        this.yeniDeger = yeniDeger;
    }

    public enum IslemTuru {
        INSERT,
        UPDATE,
        DELETE
    }
}
