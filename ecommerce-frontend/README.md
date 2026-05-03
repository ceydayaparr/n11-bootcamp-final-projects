# E-Commerce Frontend

Bootcamp bitirme projesi - React + TypeScript + Tailwind frontend.

## Stack
- Vite + React 18 + TypeScript
- Tailwind CSS
- React Router v6
- Axios (API)
- Zustand (state)
- React Hook Form + Zod (form validation)
- React Hot Toast (notifications)

## Çalıştırma
```bash
npm install
npm run dev
```

Backend'in ayakta olması gerekir (api-gateway: http://localhost:8763).

## Build
```bash
npm run build
```

dist/ klasörüne static build üretir.

## Özellikler
- JWT auth (login/signup)
- Ürün listesi + pagination + search + category filter
- Ürün detay + sepete ekleme
- Sepet yönetimi (qty güncelle, sil)
- Checkout + ödeme
- Sipariş geçmişi
- Saga durumu canlı takip (polling)
