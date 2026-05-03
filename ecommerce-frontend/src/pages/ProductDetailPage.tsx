import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { productsApi } from '../api/products';
import { cartApi } from '../api/cart';
import type { Product } from '../api/types';
import { useAuthStore } from '../store/authStore';
import { useCartStore } from '../store/cartStore';
import { formatPrice } from '../lib/utils';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { ShoppingCart, ArrowLeft, Minus, Plus } from 'lucide-react';
import toast from 'react-hot-toast';

const PLACEHOLDER = 'https://placehold.co/600x400/e2e8f0/64748b?text=Product';

export function ProductDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { username, isAuthenticated } = useAuthStore();
  const setItemCount = useCartStore((s) => s.setItemCount);
  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);
  const [quantity, setQuantity] = useState<number>(1);
  const [imgSrc, setImgSrc] = useState(PLACEHOLDER);
  const [adding, setAdding] = useState(false);

  useEffect(() => {
    if (!id) return;
    setLoading(true);
    productsApi.getById(Number(id))
      .then((res) => {
        setProduct(res.data);
        setImgSrc(res.data.imageUrl || PLACEHOLDER);
      })
      .catch(() => toast.error('Ürün yüklenemedi'))
      .finally(() => setLoading(false));
  }, [id]);

  const incrementQty = () => setQuantity((q) => q + 1);
  const decrementQty = () => setQuantity((q) => Math.max(1, q - 1));

  const handleAddToCart = async () => {
    if (!product) return;
    if (!isAuthenticated || !username) {
      toast.error('Sepete eklemek için giriş yapın');
      navigate('/login');
      return;
    }
    setAdding(true);
    try {
      const res = await cartApi.addItem({
        username,
        productId: product.id,
        quantity,
      });
      setItemCount(res.data.totalItemCount);
      toast.custom((t) => (
        <div className={`${t.visible ? 'animate-enter' : 'animate-leave'} max-w-md w-full bg-white shadow-lg rounded-lg pointer-events-auto flex ring-1 ring-black ring-opacity-5`}>
          <div className="flex-1 p-4">
            <p className="text-sm font-medium">Sepete Eklendi ✓</p>
            <p className="text-sm text-gray-500">{product.name} ({quantity} adet)</p>
          </div>
          <button
            onClick={() => { toast.dismiss(t.id); navigate('/cart'); }}
            className="px-4 border-l text-sm font-medium text-primary-600 hover:bg-primary-50"
          >
            Sepete Git
          </button>
        </div>
      ), { duration: 3000 });
    } catch (err: any) {
      toast.error(err?.response?.data?.error || 'Sepete eklenemedi');
    } finally {
      setAdding(false);
    }
  };

  if (loading) return <div className="flex justify-center py-20"><LoadingSpinner /></div>;
  if (!product) return <p className="text-center py-20">Ürün bulunamadı</p>;

  const totalPrice = product.price * quantity;

  return (
    <div className="space-y-6">
      <button onClick={() => navigate(-1)} className="flex items-center gap-2 text-gray-600 hover:text-gray-900">
        <ArrowLeft size={18} /> Geri
      </button>

      <div className="grid md:grid-cols-2 gap-8 bg-white rounded-lg p-6 shadow-sm">
        <div className="aspect-square bg-gray-100 rounded-lg overflow-hidden">
          <img
            src={imgSrc}
            alt={product.name}
            onError={() => setImgSrc(PLACEHOLDER)}
            className="w-full h-full object-cover"
          />
        </div>

        <div className="flex flex-col">
          <span className="inline-block text-xs px-2 py-1 bg-primary-50 text-primary-700 rounded mb-2 self-start">
            {product.category}
          </span>
          <h1 className="text-2xl md:text-3xl font-bold mb-2">{product.name}</h1>
          <p className="text-gray-500 mb-4">{product.brand}</p>
          <p className="text-gray-700 mb-6 leading-relaxed">{product.description}</p>

          <div className="space-y-4 mt-auto">
            <div className="flex items-center justify-between text-gray-600">
              <span>Birim Fiyat:</span>
              <span className="text-lg font-semibold">{formatPrice(product.price)}</span>
            </div>

            <div className="flex items-center justify-between py-3 border-y">
              <span className="font-medium">Adet:</span>
              <div className="flex items-center gap-1 border rounded-lg">
                <button
                  type="button"
                  onClick={decrementQty}
                  disabled={quantity <= 1}
                  className="p-2 hover:bg-gray-100 disabled:opacity-50"
                >
                  <Minus size={16} />
                </button>
                <span className="w-12 text-center font-semibold">{quantity}</span>
                <button
                  type="button"
                  onClick={incrementQty}
                  className="p-2 hover:bg-gray-100"
                >
                  <Plus size={16} />
                </button>
              </div>
            </div>

            <div className="flex items-center justify-between text-lg bg-primary-50 -mx-2 px-4 py-3 rounded">
              <span className="font-medium">Toplam:</span>
              <span className="text-2xl font-bold text-primary-600">{formatPrice(totalPrice)}</span>
            </div>

            <button
              onClick={handleAddToCart}
              disabled={adding}
              className="w-full bg-primary-600 hover:bg-primary-700 text-white py-3 rounded-lg font-medium flex items-center justify-center gap-2 disabled:opacity-50 transition"
            >
              <ShoppingCart size={18} />
              {adding ? 'Ekleniyor...' : `Sepete Ekle (${quantity} adet)`}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
