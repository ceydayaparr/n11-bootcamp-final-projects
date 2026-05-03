import { useState } from 'react';
import { ShoppingCart } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import type { Product } from '../api/types';
import { formatPrice } from '../lib/utils';
import { cartApi } from '../api/cart';
import { useAuthStore } from '../store/authStore';
import { useCartStore } from '../store/cartStore';
import toast from 'react-hot-toast';

const CATEGORY_LABELS: Record<string, string> = {
  ELECTRONICS: 'Elektronik',
  CLOTHING: 'Giyim',
  BOOKS: 'Kitap',
  HOME: 'Ev & Yaşam',
  SPORTS: 'Spor',
  OTHER: 'Diğer',
};

const PLACEHOLDER_IMG = 'https://placehold.co/400x300/e2e8f0/64748b?text=Product';

interface ProductCardProps {
  product: Product;
  onAddToCart?: (product: Product) => void;
}

export function ProductCard({ product }: ProductCardProps) {
  const navigate = useNavigate();
  const { username, isAuthenticated } = useAuthStore();
  const setItemCount = useCartStore((s) => s.setItemCount);
  const [imgSrc, setImgSrc] = useState(product.imageUrl || PLACEHOLDER_IMG);
  const [adding, setAdding] = useState(false);

  const handleAddToCart = async (e: React.MouseEvent) => {
    e.stopPropagation();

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
        productName: product.name,
        unitPrice: product.price,
        quantity: 1,
      });
      setItemCount(res.data.totalItemCount);
      toast.success(`${product.name} sepete eklendi`);
    } catch (err: any) {
      const msg = err?.response?.data?.error || err?.message || 'Sepete eklenemedi';
      toast.error(msg);
    } finally {
      setAdding(false);
    }
  };

  return (
    <div
      className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden hover:shadow-lg transition-shadow duration-200 cursor-pointer flex flex-col"
      onClick={() => navigate(`/products/${product.id}`)}
    >
      <div className="relative h-48 bg-gray-100">
        <img
          src={imgSrc}
          alt={product.name}
          onError={() => setImgSrc(PLACEHOLDER_IMG)}
          className="w-full h-full object-cover"
        />
        <span className="absolute top-2 left-2 bg-primary-100 text-primary-700 text-xs font-medium px-2 py-0.5 rounded-full">
          {CATEGORY_LABELS[product.category] ?? product.category}
        </span>
      </div>

      <div className="p-4 flex flex-col flex-1">
        <p className="text-xs text-gray-500 mb-1">{product.brand}</p>
        <h3 className="font-semibold text-gray-900 text-sm leading-snug line-clamp-2 flex-1">
          {product.name}
        </h3>
        <div className="flex items-center justify-between mt-3">
          <span className="text-lg font-bold text-primary-600">{formatPrice(product.price)}</span>
          <button
            onClick={handleAddToCart}
            disabled={adding}
            className="p-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition disabled:opacity-50"
            title="Sepete Ekle"
          >
            <ShoppingCart className="h-4 w-4" />
          </button>
        </div>
      </div>
    </div>
  );
}
