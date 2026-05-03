import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Trash2, Plus, Minus, ShoppingBag, ArrowRight } from 'lucide-react';
import toast from 'react-hot-toast';
import { cartApi } from '../api/cart';
import type { Cart } from '../api/types';
import { formatPrice } from '../lib/utils';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { useAuthStore } from '../store/authStore';
import { useCartStore } from '../store/cartStore';

export function CartPage() {
  const navigate = useNavigate();
  const { username } = useAuthStore();
  const setItemCount = useCartStore((s) => s.setItemCount);
  const [cart, setCart] = useState<Cart | null>(null);
  const [loading, setLoading] = useState(true);
  const [updating, setUpdating] = useState<number | null>(null);

  const fetchCart = async () => {
    if (!username) return;
    try {
      const res = await cartApi.get(username);
      setCart(res.data);
      setItemCount(res.data.totalItemCount);
    } catch {
      setCart(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchCart(); }, [username]);

  const handleUpdateQty = async (productId: number, newQty: number) => {
    if (!username) return;
    if (newQty < 1) return;
    setUpdating(productId);
    try {
      const res = await cartApi.updateItem(username, productId, newQty);
      setCart(res.data);
      setItemCount(res.data.totalItemCount);
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Güncelleme başarısız');
    } finally {
      setUpdating(null);
    }
  };

  const handleRemove = async (productId: number) => {
    if (!username) return;
    setUpdating(productId);
    try {
      const res = await cartApi.removeItem(username, productId);
      setCart(res.data);
      setItemCount(res.data.totalItemCount);
      toast.success('Ürün sepetten kaldırıldı');
    } catch {
      toast.error('Kaldırma işlemi başarısız');
    } finally {
      setUpdating(null);
    }
  };

  if (loading) return <LoadingSpinner size="lg" />;

  const isEmpty = !cart || cart.items.length === 0;

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Sepetim</h1>

      {isEmpty ? (
        <div className="text-center py-16 bg-white rounded-2xl border border-gray-200">
          <ShoppingBag className="h-16 w-16 mx-auto text-gray-300 mb-4" />
          <p className="text-lg font-medium text-gray-700">Sepetin boş</p>
          <p className="text-gray-500 text-sm mt-1">Alışverişe başlamak için ürünleri keşfet</p>
          <button
            onClick={() => navigate('/')}
            className="mt-6 bg-primary-600 text-white px-6 py-2.5 rounded-xl font-medium hover:bg-primary-700 transition"
          >
            Alışverişe Başla
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-3">
            {cart.items.map((item) => (
              <div key={item.id} className="bg-white rounded-xl border border-gray-200 p-4 flex items-center gap-4">
                <div className="w-16 h-16 bg-gray-100 rounded-lg flex-shrink-0 flex items-center justify-center text-gray-400 text-xs">
                  Ürün
                </div>
                <div className="flex-1 min-w-0">
                  <p className="font-medium text-gray-900 text-sm truncate">{item.productName}</p>
                  <p className="text-primary-600 font-semibold text-sm">{formatPrice(item.unitPrice)}</p>
                </div>
                <div className="flex items-center border border-gray-300 rounded-lg">
                  <button
                    onClick={() => handleUpdateQty(item.productId, item.quantity - 1)}
                    disabled={updating === item.productId || item.quantity <= 1}
                    className="p-1.5 hover:bg-gray-100 transition rounded-l-lg disabled:opacity-40"
                  >
                    <Minus className="h-3 w-3" />
                  </button>
                  <span className="px-3 py-1.5 text-sm font-medium min-w-[2rem] text-center">
                    {updating === item.productId ? '...' : item.quantity}
                  </span>
                  <button
                    onClick={() => handleUpdateQty(item.productId, item.quantity + 1)}
                    disabled={updating === item.productId}
                    className="p-1.5 hover:bg-gray-100 transition rounded-r-lg disabled:opacity-40"
                  >
                    <Plus className="h-3 w-3" />
                  </button>
                </div>
                <div className="text-right min-w-[80px]">
                  <p className="font-bold text-gray-900 text-sm">{formatPrice(item.totalPrice)}</p>
                </div>
                <button
                  onClick={() => handleRemove(item.productId)}
                  disabled={updating === item.productId}
                  className="text-red-400 hover:text-red-600 transition p-1 disabled:opacity-40"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>

          <div className="lg:col-span-1">
            <div className="bg-white rounded-xl border border-gray-200 p-6 sticky top-24">
              <h2 className="font-bold text-gray-900 text-lg mb-4">Sipariş Özeti</h2>
              <div className="space-y-2 mb-4">
                <div className="flex justify-between text-sm text-gray-600">
                  <span>Toplam ürün ({cart.totalItemCount} adet)</span>
                  <span>{formatPrice(cart.grandTotal)}</span>
                </div>
                <div className="flex justify-between text-sm text-gray-600">
                  <span>Kargo</span>
                  <span className="text-green-600 font-medium">Ücretsiz</span>
                </div>
              </div>
              <div className="border-t border-gray-200 pt-4 mb-6">
                <div className="flex justify-between font-bold text-lg">
                  <span>Toplam</span>
                  <span className="text-primary-600">{formatPrice(cart.grandTotal)}</span>
                </div>
              </div>
              <button
                onClick={() => navigate('/checkout')}
                className="w-full bg-primary-600 text-white py-3 rounded-xl font-medium hover:bg-primary-700 transition flex items-center justify-center gap-2"
              >
                Ödeme Adımına Geç
                <ArrowRight className="h-4 w-4" />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
