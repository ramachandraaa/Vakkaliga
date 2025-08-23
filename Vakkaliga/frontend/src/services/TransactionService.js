import axios from 'axios';

const API_URL = 'http://localhost:8080/api/transactions';

class TransactionService {
  list(params = {}) {
    const query = new URLSearchParams(params).toString();
    return axios.get(query ? `${API_URL}?${query}` : API_URL);
  }
  create(farmerId, retailerId, cropId) {
    return axios.post(API_URL, {
      farmer: { id: farmerId },
      retailer: { id: retailerId },
      crop: { id: cropId }
    });
  }
}

const transactionService = new TransactionService();
export default transactionService;
