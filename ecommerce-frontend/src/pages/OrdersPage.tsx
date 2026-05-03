import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Package, ChevronRight } from 'lucide-react';
import toast from 'react-hot-toast';
import { ordersApi } from '../api/orders';
import type { Order } from '../api/types';
import { formatPrice, formatDate } from '../lib/utils';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { OrderStatusBadge } from '../components/OrderStatusBadge';
import { useAuthStore } from '../store/authStore';

export function OrdersPage() {
  const navigate = useNavigate();
  const { username } = useAuthStore();
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!username) return;
    ordersApi.list(username)
      .then((res) => {
        const sorted = [...res.data].sort(
          (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
        );
        setOrders(sorted);
      })
      .catch(() => toast.error('Siparişler yüklenemedi'))
      .finally(() => setLoading(false));
  }, [username]);

  if (loading) return <LoadingSpinner size="lg" />;

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Siparişlerim</h1>

      {orders.length === 0 ? (
        <div className="text-center py-16 bg-white rounded-2xl border border-gray-200">
          <Package className="h-16 w-16 mx-auto text-gray-300 mb-4" />
          <p className="text-lg font-medium text-gray-700">Henüz siparişin yok</p>
          <p className="text-gray-500 text-sm mt-1">Alışveriş yaptıktan sonra siparişlerin burada görünecek</p>
          <button
            onClick={() => navigate('/')}
            className="mt-6 bg-primary-600 text-white px-6 py-2.5 rounded-xl font-medium hover:bg-primary-700 transition"
          >
            Alışverişe Başla
          </button>
        </div>
      ) : (
        <div className="space-y-3">
          {orders.map((order) => (
            <div
              key={order.id}
              onClick={() => navigate(`/orders/${order.id}`)}
              className="bg-white rounded-xl border border-gray-200 p-5 flex items-center gap-4 cursor-pointer hover:shadow-md transition-shadow"
            >
              <div className="w-10 h-10 bg-primary-100 rounded-xl flex items-center justify-center flex-shrink-0">
                <Package className="h-5 w-5 text-primary-600" />
              </div>
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <span className="font-semibold text-gray-900">Sipariş #{order.id}</span>
                  <OrderStatusBadge status={order.status} />
                </div>
                <p className="text-sm text-gray-500">{formatDate(order.createdAt)}</p>
                <p className="text-xs text-gray-400 mt-0.5">{order.items.length} ürün</p>
              </div>
              <div className="text-right flex-shrink-0">
                <p className="font-bold text-gray-900">{formatPrice(order.totalAmount)}</p>
                <ChevronRight className="h-4 w-4 text-gray-400 ml-auto mt-1" />
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
