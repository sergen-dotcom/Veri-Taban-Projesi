package org.track.data_base_project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "TemizlikGorevleri")
@Getter
@Setter
@NoArgsConstructor

public class TemizlikGorevleri {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Setter(AccessLevel.NONE) 
    private Integer id;

    @ManyToOne(fetch= FetchType.LAZY)//hangi oda temizlenicek
    @JoinColumn(name = "oda_id" , nullable = false)
    private Oda oda;

    @ManyToOne(fetch = FetchType.LAZY)//temizliğin hangi personelin yapıcağını belirtiyor.
    @JoinColumn(name = "personel_id" , nullable = true)
    private Personel personel;

    @Enumerated(EnumType.STRING)//schema.sql de düşük , normal , acil. default değer olarak normal
    @Column(name = "oncelik", nullable=false)
    private Oncelik oncelik = Oncelik.Normal;

    @Enumerated(EnumType.STRING)//burda da schema.sql durum enumu bekliyor , devam_ediyor ve tamamlandı default değer olarak bekliyor.
    @Column(name = "durum", nullable = false)
    private Durum durum = Durum.Beklemede;

    @Column(name="atama_zamani",updatable = false)//görev sisteme düştü
    private LocalDateTime atamaZamani;

    @Column(name="tamamlanma_zamani")//temizlik bittiğinde doldurulur bitene kadar null dur.
    private LocalDateTime tamamlanmaZamani;

    @PrePersist//yeni görev olduğunda atama zamanı boşsa sistem oto. atar.
    protected void onCreate(){
        if(this.atamaZamani==null){
            this.atamaZamani=LocalDateTime.now();
        }

    }

    public TemizlikGorevleri(Oda oda, Personel personel , Oncelik oncelik, Durum durum) {
        this.oda = oda;
        this.personel = personel;
        this.oncelik = (oncelik != null) ? oncelik : Oncelik.Normal;
        this.durum = (durum != null) ? durum : Durum.Beklemede;
    }

    public enum Oncelik {
        Düşük,
        Normal,
        Acil
    }

    public enum Durum {
        Beklemede,
        Yapılıyor,
        Tamamlandı
    }
}
