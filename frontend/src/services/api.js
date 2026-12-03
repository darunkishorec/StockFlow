import axios from 'axios';

// Use environment variable for API URL, fallback to /api for development
const API_BASE_URL = import.meta.env.VITE_API_URL 
  ? `${import.meta.env.VITE_API_URL}/api` 
  : '/api';

const getAuthHeader = () => {
  const auth = localStorage.getItem('stockflow_auth');
  return auth ? { 'Authorization': `Basic ${auth}` } : {};
};

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: false, // Set to false for CORS in production
});

// Add auth header to every request
api.interceptors.request.use(config => {
  const authHeaders = getAuthHeader();
  config.headers = { ...config.headers, ...authHeaders };
  return config;
});

// Handle errors globally
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('stockflow_auth');
      localStorage.removeItem('stockflow_user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Dashboard
export const getDashboard = () => api.get('/dashboard');

// Products
export const getProducts = (search = '') => 
  api.get('/products', { params: search ? { search } : {} });
export const getProduct = (id) => api.get(`/products/${id}`);
export const createProduct = (data) => api.post('/products', data);
export const updateProduct = (id, data) => api.put(`/products/${id}`, data);
export const deleteProduct = (id) => api.delete(`/products/${id}`);
export const getLowStockProducts = () => api.get('/products/low-stock');
export const addStock = (id, quantity) => 
  api.put(`/products/${id}/stock/add`, { quantity });
export const reduceStock = (id, quantity) => 
  api.put(`/products/${id}/stock/reduce`, { quantity });

// Suppliers
export const getSuppliers = () => api.get('/suppliers');
export const getSupplier = (id) => api.get(`/suppliers/${id}`);
export const createSupplier = (data) => api.post('/suppliers', data);
export const updateSupplier = (id, data) => api.put(`/suppliers/${id}`, data);
export const deleteSupplier = (id) => api.delete(`/suppliers/${id}`);

// Sales
export const getSales = () => api.get('/sales');
export const getSale = (id) => api.get(`/sales/${id}`);
export const recordSale = (data) => api.post('/sales', data);
export const deleteSale = (id) => api.delete(`/sales/${id}`);

// Auth
export const login = (username, password) => 
  api.post('/auth/login', { username, password });

export default api;
