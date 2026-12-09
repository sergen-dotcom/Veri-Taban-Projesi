package org.track.data_base_project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;//Ödeme türünün boş gönderilmesini engeller

public record CheckoutIstegi(//ödeme ve puan kullanım isteği
        @NotBlank String odemeTuru,//Ödeme yöntemi nakit , kart vb...
        @Min(0) Integer kullanilacakPuan//Misafirin faturadan düşmek istediği sadakat puanı (boşsa 0 kabul edilir)
) {
}