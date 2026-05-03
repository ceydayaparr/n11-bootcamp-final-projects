package com.bootcamp.graduation.orderservice.entity;

public enum OrderStatus {
    CREATED,         // Order yaratıldı, stock'tan rezerv bekliyor
    STOCK_RESERVED,  // Stock rezerve edildi, payment bekliyor
    PAID,            // Payment başarılı (henüz commit yapılmadı)
    COMPLETED,       // Tüm akış başarılı (stock commit dahil)
    STOCK_REJECTED,  // Stock yetersiz, iptal edildi
    PAYMENT_FAILED,  // Payment başarısız, stock release edildi, iptal
    CANCELLED        // Manuel iptal
}
