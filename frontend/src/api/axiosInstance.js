import axios from 'axios';

const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json'
  }
});

axiosInstance.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('campusos.token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosInstance.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    if (error.response?.status === 401 && !originalRequest?._retry && !originalRequest?.url?.includes('/api/auth/')) {
      originalRequest._retry = true;
      try {
        const refresh = await axiosInstance.post('/api/auth/refresh');
        sessionStorage.setItem('campusos.token', refresh.data.data.token);
        sessionStorage.setItem('campusos.user', JSON.stringify(refresh.data.data.user));
        originalRequest.headers.Authorization = `Bearer ${refresh.data.data.token}`;
        return axiosInstance(originalRequest);
      } catch {
        sessionStorage.removeItem('campusos.token');
        sessionStorage.removeItem('campusos.user');
        window.location.assign('/login');
      }
    }
    if (error.response?.status === 403) {
      window.location.assign('/access-denied');
    }
    return Promise.reject(error);
  }
);

export default axiosInstance;
