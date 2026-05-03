import type { OrderStatus } from '../api/types';

const statusConfig: Record<OrderStatus, { label: string; className: string }> = {
  CREATED: { label: 'Oluşturuldu', className: 'bg-blue-100 text-blue-800' },
  STOCK_RESERVED: { label: 'Stok Rezerve', className: 'bg-blue-100 text-blue-800' },
  PAID: { label: 'Ödendi', className: 'bg-blue-100 text-blue-800' },
  COMPLETED: { label: 'Tamamlandı', className: 'bg-green-100 text-green-800' },
  STOCK_REJECTED: { label: 'Stok Yetersiz', className: 'bg-red-100 text-red-800' },
  PAYMENT_FAILED: { label: 'Ödeme Başarısız', className: 'bg-red-100 text-red-800' },
  CANCELLED: { label: 'İptal Edildi', className: 'bg-red-100 text-red-800' },
};

export function OrderStatusBadge({ status }: { status: OrderStatus }) {
  const config = statusConfig[status] ?? { label: status, className: 'bg-yellow-100 text-yellow-800' };
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${config.className}`}>
      {config.label}
    </span>
  );
}
