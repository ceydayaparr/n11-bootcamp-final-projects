import { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { CheckCircle, Circle, Loader, XCircle, ArrowLeft, ShoppingBag, AlertTriangle } from 'lucide-react';
import toast from 'react-hot-toast';
import { ordersApi } from '../api/orders';
import type { Order, OrderStatus } from '../api/types';
import { formatPrice, formatDate } from '../lib/utils';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { OrderStatusBadge } from '../components/OrderStatusBadge';

const IN_PROGRESS: OrderStatus[] = ['CREATED', 'STOCK_RESERVED', 'PAID'];
const FAILED: OrderStatus[] = ['STOCK_REJECTED', 'PAYMENT_FAILED', 'CANCELLED'];

interface SagaStep {
  status: OrderStatus;
  label: string;
  description: string;
}

const SAGA_HAPPY_PATH: SagaStep[] = [
  { status: 'CREATED', label: 'Sipariş Oluşturuldu', description: 'Sipariş sisteme alındı' },
  { status: 'STOCK_RESERVED', label: 'Stok Rezerve Edildi', description: 'Ürünler stoktan ayrıldı' },
  { status: 'PAID', label: 'Ödeme İşlendi', description: 'Ödeme başarıyla alındı' },
  { status: 'COMPLETED', label: 'Tamamlandı', description: 'Siparişiniz hazırlanıyor' },
];

const STATUS_ORDER: Record<OrderStatus, number> = {
  CREATED: 0, STOCK_RESERVED: 1, PAID: 2, COMPLETED: 3,
  STOCK_REJECTED: 1, PAYMENT_FAILED: 2, CANCELLED: 4,
};

function StepIcon({ state }: { state: 'done' | 'current' | 'pending' | 'failed' }) {
  if (state === 'done') return <CheckCircle className="h-7 w-7 text-green-500" />;
  if (state === 'current') return <Loader className="h-7 w-7 text-blue-500 animate-spin" />;
  if (state === 'failed') return <XCircle className="h-7 w-7 text-red-500" />;
  return <Circle className="h-7 w-7 text-gray-300" />;
}

export function OrderDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [order, setOrder] = useState<Order | null>(null);
  const [loading, setLoading] = useState(true);
  const pollingRef = useRef<ReturnType<typeof setInterval> | null>(null);

  const fetchOrder = async () => {
    if (!id) return;
    try {
      const res = await ordersApi.getById(Number(id));
      setOrder(res.data);
      return res.data;
    } catch {
      toast.error('Sipariş bulunamadı');
      return null;
    }
  };

  const stopPolling = () => {
    if (pollingRef.current) {
      clearInterval(pollingRef.current);
      pollingRef.current = null;
    }
  };

  useEffect(() => {
    fetchOrder().then((initialOrder) => {
      setLoading(false);
      if (!initialOrder) return;
      if (IN_PROGRESS.includes(initialOrder.status)) {
        pollingRef.current = setInterval(async () => {
          const updated = await fetchOrder();
          if (!updated || !IN_PROGRESS.includes(updated.status)) {
            stopPolling();
          }
        }, 2000);
      }
    });
    return () => stopPolling();
  }, [id]);

  if (loading) return <LoadingSpinner size="lg" />;
  if (!order) return (
    <div className="text-center py-16 text-gray-500">
      <p>Sipariş bulunamadı</p>
      <button onClick={() => navigate('/orders')} className="mt-4 text-primary-600 hover:underline">
        Siparişlere dön
      </button>
    </div>
  );

  const isFailed = FAILED.includes(order.status);
  const isCompleted = order.status === 'COMPLETED';
  const isInProgress = IN_PROGRESS.includes(order.status);
  const currentStatusOrder = STATUS_ORDER[order.status] ?? 0;

  return (
    <div>
      <button
        onClick={() => navigate('/orders')}
        className="flex items-center gap-2 text-gray-600 hover:text-primary-600 mb-6 transition"
      >
        <ArrowLeft className="h-4 w-4" />
        Siparişlerime Dön
      </button>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
          <div className="bg-white rounded-2xl border border-gray-200 p-6">
            <div className="flex items-center justify-between mb-6">
              <div>
                <h1 className="text-xl font-bold text-gray-900">Sipariş #{order.id}</h1>
                <p className="text-gray-500 text-sm mt-1">{formatDate(order.createdAt)}</p>
              </div>
              <OrderStatusBadge status={order.status} />
            </div>

            {isInProgress && (
              <div className="bg-blue-50 border border-blue-200 rounded-xl p-4 mb-6 flex items-center gap-3">
                <Loader className="h-5 w-5 text-blue-500 animate-spin flex-shrink-0" />
                <p className="text-sm text-blue-700 font-medium">
                  Siparişiniz işleniyor... Durum otomatik güncelleniyor.
                </p>
              </div>
            )}

            {isFailed && (
              <div className="bg-red-50 border border-red-200 rounded-xl p-4 mb-6 flex items-center gap-3">
                <AlertTriangle className="h-5 w-5 text-red-500 flex-shrink-0" />
                <div>
                  <p className="text-sm font-medium text-red-700">İşlem Başarısız</p>
                  {order.failureReason && (
                    <p className="text-sm text-red-600 mt-0.5">{order.failureReason}</p>
                  )}
                </div>
              </div>
            )}

            {isCompleted && (
              <div className="bg-green-50 border border-green-200 rounded-xl p-4 mb-6 flex items-center gap-3">
                <CheckCircle className="h-5 w-5 text-green-500 flex-shrink-0" />
                <p className="text-sm text-green-700 font-medium">
                  Siparişiniz başarıyla tamamlandı!
                </p>
              </div>
            )}

            <h2 className="font-semibold text-gray-900 mb-4">Saga Durumu</h2>
            <div className="relative">
              {SAGA_HAPPY_PATH.map((step, idx) => {
                const stepOrder = STATUS_ORDER[step.status];
                let state: 'done' | 'current' | 'pending' | 'failed' = 'pending';

                if (isFailed) {
                  if (stepOrder < currentStatusOrder) state = 'done';
                  else if (stepOrder === currentStatusOrder) state = 'failed';
                  else state = 'pending';
                } else {
                  if (stepOrder < currentStatusOrder) state = 'done';
                  else if (stepOrder === currentStatusOrder) state = isCompleted ? 'done' : 'current';
                  else state = 'pending';
                }

                return (
                  <div key={step.status} className="flex gap-4 mb-1">
                    <div className="flex flex-col items-center">
                      <StepIcon state={state} />
                      {idx < SAGA_HAPPY_PATH.length - 1 && (
                        <div className={`w-0.5 h-8 mt-1 ${state === 'done' ? 'bg-green-300' : 'bg-gray-200'}`} />
                      )}
                    </div>
                    <div className="pb-8">
                      <p className={`font-medium text-sm ${state === 'pending' ? 'text-gray-400' : state === 'failed' ? 'text-red-600' : 'text-gray-900'}`}>
                        {step.label}
                      </p>
                      <p className={`text-xs mt-0.5 ${state === 'pending' ? 'text-gray-300' : 'text-gray-500'}`}>
                        {step.description}
                      </p>
                    </div>
                  </div>
                );
              })}

              {isFailed && (
                <div className="flex gap-4 mb-1">
                  <div className="flex flex-col items-center">
                    <XCircle className="h-7 w-7 text-red-500" />
                  </div>
                  <div>
                    <p className="font-medium text-sm text-red-600">
                      {order.status === 'STOCK_REJECTED' ? 'Stok Yetersiz' :
                       order.status === 'PAYMENT_FAILED' ? 'Ödeme Başarısız' : 'İptal Edildi'}
                    </p>
                    <p className="text-xs text-gray-500 mt-0.5">
                      {order.failureReason || 'İşlem geri alındı (compensation)'}
                    </p>
                  </div>
                </div>
              )}
            </div>

            {(isFailed || isCompleted) && (
              <button
                onClick={() => navigate('/')}
                className="flex items-center gap-2 mt-4 bg-primary-600 text-white px-5 py-2.5 rounded-xl font-medium hover:bg-primary-700 transition"
              >
                <ShoppingBag className="h-4 w-4" />
                Yeni Sipariş Ver
              </button>
            )}
          </div>
        </div>

        <div className="lg:col-span-1">
          <div className="bg-white rounded-2xl border border-gray-200 p-6">
            <h2 className="font-semibold text-gray-900 mb-4">Ürünler</h2>
            <div className="space-y-3 mb-4">
              {order.items.map((item, idx) => (
                <div key={idx} className="flex justify-between text-sm">
                  <div>
                    <p className="text-gray-800 font-medium">{item.productName}</p>
                    <p className="text-gray-400 text-xs">{item.quantity} adet × {formatPrice(item.unitPrice)}</p>
                  </div>
                  <p className="font-semibold text-gray-900">{formatPrice(item.unitPrice * item.quantity)}</p>
                </div>
              ))}
            </div>
            <div className="border-t border-gray-200 pt-4">
              <div className="flex justify-between font-bold">
                <span>Toplam</span>
                <span className="text-primary-600">{formatPrice(order.totalAmount)}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
