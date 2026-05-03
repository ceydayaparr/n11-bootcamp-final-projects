import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { CreditCard, AlertCircle } from 'lucide-react';
import toast from 'react-hot-toast';
import { cartApi } from '../api/cart';
import type { Cart } from '../api/types';
import { formatPrice } from '../lib/utils';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { useAuthStore } from '../store/authStore';
import { useCartStore } from '../store/cartStore';

const schema = z.object({
  cardNumber: z.string().regex(/^\d{16}$/, '16 haneli kart numarası girin'),
  cardHolder: z.string().min(3, 'Kart sahibi adı gerekli'),
  expiryMonth: z.string().regex(/^(0[1-9]|1[0-2])$/, 'Geçerli ay girin (01-12)'),
  expiryYear: z.string().regex(/^20[2-9]\d$/, 'Geçerli yıl girin'),
  cvc: z.string().regex(/^\d{3}$/, '3 haneli CVC girin'),
});

type FormData = z.infer<typeof schema>;

export function CheckoutPage() {
  const navigate = useNavigate();
  const { username } = useAuthStore();
  const setItemCount = useCartStore((s) => s.setItemCount);
  const [cart, setCart] = useState<Cart | null>(null);
  const [loading, setLoading] = useState(true);

  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormData>({
    resolver: zodResolver(schema),
  });

  useEffect(() => {
    if (!username) return;
    cartApi.get(username)
      .then((res) => setCart(res.data))
      .catch(() => navigate('/cart'))
      .finally(() => setLoading(false));
  }, [username]);

  const onSubmit = async (data: FormData) => {
    if (!username) return;
    try {
      const res = await cartApi.checkout({ username, ...data });
      setItemCount(0);
      toast.success('Siparişiniz alındı! Durum izleniyor...');
      navigate(`/orders/${res.data.orderId}`);
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Ödeme işlemi başarısız');
    }
  };

  if (loading) return <LoadingSpinner size="lg" />;
  if (!cart || cart.items.length === 0) {
    navigate('/cart');
    return null;
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Ödeme</h1>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border border-gray-200 p-6">
          <div className="flex items-center gap-2 mb-5">
            <CreditCard className="h-5 w-5 text-primary-600" />
            <h2 className="font-bold text-gray-900">Kart Bilgileri</h2>
          </div>

          <div className="bg-amber-50 border border-amber-200 rounded-xl p-4 mb-5">
            <div className="flex gap-2">
              <AlertCircle className="h-4 w-4 text-amber-600 flex-shrink-0 mt-0.5" />
              <div className="text-sm text-amber-800">
                <p className="font-medium mb-1">Test Kartları</p>
                <p>Başarılı: <code className="bg-amber-100 px-1 rounded">5528790000000008</code></p>
                <p>Başarısız: <code className="bg-amber-100 px-1 rounded">4111111111111114</code></p>
              </div>
            </div>
          </div>

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Kart Numarası</label>
              <input
                {...register('cardNumber')}
                placeholder="1234567890123456"
                maxLength={16}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 text-sm font-mono"
              />
              {errors.cardNumber && <p className="text-red-500 text-xs mt-1">{errors.cardNumber.message}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Kart Sahibi</label>
              <input
                {...register('cardHolder')}
                placeholder="AD SOYAD"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 text-sm"
              />
              {errors.cardHolder && <p className="text-red-500 text-xs mt-1">{errors.cardHolder.message}</p>}
            </div>

            <div className="grid grid-cols-3 gap-3">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Ay</label>
                <input
                  {...register('expiryMonth')}
                  placeholder="01"
                  maxLength={2}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 text-sm"
                />
                {errors.expiryMonth && <p className="text-red-500 text-xs mt-1">{errors.expiryMonth.message}</p>}
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Yıl</label>
                <input
                  {...register('expiryYear')}
                  placeholder="2027"
                  maxLength={4}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 text-sm"
                />
                {errors.expiryYear && <p className="text-red-500 text-xs mt-1">{errors.expiryYear.message}</p>}
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">CVC</label>
                <input
                  {...register('cvc')}
                  placeholder="123"
                  maxLength={3}
                  type="password"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 text-sm"
                />
                {errors.cvc && <p className="text-red-500 text-xs mt-1">{errors.cvc.message}</p>}
              </div>
            </div>

            <button
              type="submit"
              disabled={isSubmitting}
              className="w-full bg-primary-600 text-white py-3 rounded-xl font-medium hover:bg-primary-700 transition disabled:opacity-50 mt-2"
            >
              {isSubmitting ? 'Ödeme işleniyor...' : `${formatPrice(cart.grandTotal)} Öde`}
            </button>
          </form>
        </div>

        <div className="bg-white rounded-2xl border border-gray-200 p-6 h-fit">
          <h2 className="font-bold text-gray-900 mb-4">Sipariş Özeti</h2>
          <div className="space-y-3 mb-4">
            {cart.items.map((item) => (
              <div key={item.id} className="flex justify-between text-sm">
                <span className="text-gray-700 truncate mr-2">
                  {item.productName} <span className="text-gray-400">x{item.quantity}</span>
                </span>
                <span className="font-medium flex-shrink-0">{formatPrice(item.totalPrice)}</span>
              </div>
            ))}
          </div>
          <div className="border-t border-gray-200 pt-4">
            <div className="flex justify-between font-bold text-lg">
              <span>Toplam</span>
              <span className="text-primary-600">{formatPrice(cart.grandTotal)}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
