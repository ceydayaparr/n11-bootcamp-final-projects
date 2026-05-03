import { useState, useEffect, useCallback } from 'react';
import { Search } from 'lucide-react';
import toast from 'react-hot-toast';
import { productsApi } from '../api/products';
import { cartApi } from '../api/cart';
import type { Product, Page } from '../api/types';
import { ProductCard } from '../components/ProductCard';
import { Pagination } from '../components/Pagination';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { useAuthStore } from '../store/authStore';
import { useCartStore } from '../store/cartStore';

const CATEGORIES = [
  { value: '', label: 'Tüm Kategoriler' },
  { value: 'ELECTRONICS', label: 'Elektronik' },
  { value: 'CLOTHING', label: 'Giyim' },
  { value: 'BOOKS', label: 'Kitap' },
  { value: 'HOME', label: 'Ev & Yaşam' },
  { value: 'SPORTS', label: 'Spor' },
  { value: 'OTHER', label: 'Diğer' },
];

export function HomePage() {
  const { isAuthenticated, username } = useAuthStore();
  const setItemCount = useCartStore((s) => s.setItemCount);

  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [searchInput, setSearchInput] = useState('');
  const [category, setCategory] = useState('');
  const [data, setData] = useState<Page<Product> | null>(null);
  const [loading, setLoading] = useState(true);

  const fetchProducts = useCallback(async () => {
    setLoading(true);
    try {
      const res = await productsApi.list({
        page,
        size: 12,
        ...(category && { category }),
        ...(search && { search }),
      });
      setData(res.data);
    } catch {
      toast.error('Ürünler yüklenemedi');
    } finally {
      setLoading(false);
    }
  }, [page, search, category]);

  useEffect(() => {
    fetchProducts();
  }, [fetchProducts]);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    setSearch(searchInput);
    setPage(0);
  };

  const handleCategoryChange = (cat: string) => {
    setCategory(cat);
    setPage(0);
  };

  const handleAddToCart = async (product: Product) => {
    if (!isAuthenticated || !username) {
      toast.error('Sepete eklemek için giriş yapın');
      return;
    }
    try {
      const res = await cartApi.addItem({ username, productId: product.id, quantity: 1 });
      setItemCount(res.data.totalItemCount);
      toast.success(`${product.name} sepete eklendi!`);
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Sepete eklenemedi');
    }
  };

  return (
    <div>
      <div className="bg-gradient-to-r from-primary-600 to-primary-700 rounded-2xl p-8 mb-8 text-white">
        <h1 className="text-3xl md:text-4xl font-bold mb-2">Tüm İhtiyaçlarınız Tek Bir Yerde</h1>
        <p className="text-primary-100 mb-6">Binlerce ürün, uygun fiyatlar, hızlı teslimat</p>
        <form onSubmit={handleSearch} className="flex gap-2 max-w-lg">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-gray-400" />
            <input
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              placeholder="Ürün ara..."
              className="w-full pl-9 pr-3 py-2.5 rounded-lg text-gray-900 text-sm focus:outline-none focus:ring-2 focus:ring-white"
            />
          </div>
          <button type="submit" className="bg-white text-primary-600 px-4 py-2.5 rounded-lg font-medium text-sm hover:bg-primary-50 transition">
            Ara
          </button>
        </form>
      </div>

      <div className="flex flex-wrap gap-2 mb-6">
        {CATEGORIES.map((cat) => (
          <button
            key={cat.value}
            onClick={() => handleCategoryChange(cat.value)}
            className={`px-4 py-1.5 rounded-full text-sm font-medium transition ${
              category === cat.value
                ? 'bg-primary-600 text-white'
                : 'bg-white border border-gray-300 text-gray-700 hover:border-primary-400'
            }`}
          >
            {cat.label}
          </button>
        ))}
      </div>

      {loading ? (
        <LoadingSpinner size="lg" />
      ) : !data || data.content.length === 0 ? (
        <div className="text-center py-16 text-gray-500">
          <Search className="h-12 w-12 mx-auto mb-4 opacity-30" />
          <p className="text-lg font-medium">Ürün bulunamadı</p>
          <p className="text-sm mt-1">Farklı bir arama terimi veya kategori deneyin</p>
        </div>
      ) : (
        <>
          <p className="text-sm text-gray-500 mb-4">{data.totalElements} ürün bulundu</p>
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
            {data.content.map((product) => (
              <ProductCard key={product.id} product={product} onAddToCart={handleAddToCart} />
            ))}
          </div>
          <Pagination currentPage={page} totalPages={data.totalPages} onPageChange={setPage} />
        </>
      )}
    </div>
  );
}
