package com.crypto_exchange.order_service.entity;

public enum OrderStatus {
    PENDING,            // Order yaratıldı, orderbook'a gönderildi, eşleşme bekleniyor
    PARTIALLY_FILLED,   // Bir kısmı eşleşti, kalan bekliyor
    FILLED,             // Tamamen eşleşti
    CANCELLED,          // İptal edildi
    REJECTED            // Validation/risk hatası
}