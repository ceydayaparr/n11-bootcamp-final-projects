import apiClient from './client';
import type { Page, Product } from './types';

export const productsApi = {
  list: (params: { page?: number; size?: number; sort?: string; category?: string; search?: string } = {}) =>
    apiClient.get<Page<Product>>('/api/products', { params }),
  getById: (id: number) => apiClient.get<Product>(`/api/products/${id}`),
};
