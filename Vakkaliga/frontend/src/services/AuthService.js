import axios from 'axios';

class AuthService {
  setAuth(username, password) {
    const token = btoa(`${username}:${password}`);
    axios.defaults.headers.common['Authorization'] = `Basic ${token}`;
    sessionStorage.setItem('authToken', token);
  }
  loadAuth() {
    const token = sessionStorage.getItem('authToken');
    if (token) axios.defaults.headers.common['Authorization'] = `Basic ${token}`;
  }
  clearAuth() {
    delete axios.defaults.headers.common['Authorization'];
    sessionStorage.removeItem('authToken');
  }
}

const authService = new AuthService();
export default authService;
