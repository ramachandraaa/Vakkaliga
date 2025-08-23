import React, { Component } from 'react';
import TransactionService from '../services/TransactionService';
import FarmerService from '../services/FarmerService';
import RetailerService from '../services/RetailerService';
import CropService from '../services/CropService';

class TransactionComponent extends Component {
  state = {
    transactions: [],
    farmers: [],
    retailers: [],
    crops: [],
    farmerId: '',
    retailerId: '',
    cropId: '',
    filter: 'PENDING',
    loading: false,
    error: ''
  };

  componentDidMount() {
    this.loadAll();
  }

  loadAll = () => {
    this.loadTransactions();
    FarmerService.getAllFarmers().then(r => this.setState({ farmers: r.data || [] }));
    RetailerService.getAllRetailers().then(r => this.setState({ retailers: r.data || [] }));
    CropService.getAllCrops().then(r => this.setState({ crops: r.data || [] }));
  }

  loadTransactions = () => {
    this.setState({ loading: true });
    const params = this.state.filter ? { status: this.state.filter } : {};
    TransactionService.list(params).then(r => {
      this.setState({ transactions: r.data || [], loading: false });
    }).catch(e => this.setState({ error: e.message, loading: false }));
  }

  handleChange = e => {
    this.setState({ [e.target.name]: e.target.value });
  }

  createTransaction = () => {
    const { farmerId, retailerId, cropId } = this.state;
    if (!farmerId || !retailerId || !cropId) return;
    TransactionService.create(parseInt(farmerId,10), parseInt(retailerId,10), parseInt(cropId,10))
      .then(() => {
        this.setState({ farmerId: '', retailerId: '', cropId: '' });
        this.loadTransactions();
      }).catch(e => this.setState({ error: e.response?.data?.error || e.message }));
  }

  accept = (id) => {
    RetailerService.acceptCropTransaction(id).then(this.loadTransactions);
  }

  reject = (id) => {
    RetailerService.rejectCropTransaction(id).then(this.loadTransactions);
  }

  render() {
    const { transactions, farmers, retailers, crops, farmerId, retailerId, cropId, filter, loading, error } = this.state;
    return (
      <div className="container py-4 fade-in">
        <h2 className="section-title"><span className="accent-dot"/>Transactions</h2>
        <div className="row g-4">
          <div className="col-lg-4 d-flex flex-column gap-4">
            <div className="form-panel hover-lift">
              <h5 className="card-title mb-3">New Transaction</h5>
              <div className="mb-2">
                <label className="form-label">Farmer</label>
                <select name="farmerId" value={farmerId} onChange={this.handleChange} className="form-select">
                  <option value="">-- Select Farmer --</option>
                  {farmers.map(f => <option key={f.id} value={f.id}>{f.name}</option>)}
                </select>
              </div>
              <div className="mb-2">
                <label className="form-label">Retailer</label>
                <select name="retailerId" value={retailerId} onChange={this.handleChange} className="form-select">
                  <option value="">-- Select Retailer --</option>
                  {retailers.map(r => <option key={r.id} value={r.id}>{r.businessName}</option>)}
                </select>
              </div>
              <div className="mb-3">
                <label className="form-label">Crop</label>
                <select name="cropId" value={cropId} onChange={this.handleChange} className="form-select">
                  <option value="">-- Select Crop --</option>
                  {crops.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </div>
              <button className="btn btn-success w-100" onClick={this.createTransaction}>Create</button>
            </div>
            <div className="form-panel hover-lift">
              <h6 className="card-title mb-2">Filter</h6>
              <select name="filter" value={filter} onChange={(e)=> this.setState({ filter: e.target.value }, this.loadTransactions)} className="form-select mb-2">
                <option value="">All</option>
                <option value="PENDING">Pending</option>
                <option value="ACCEPTED">Accepted</option>
                <option value="REJECTED">Rejected</option>
              </select>
              <button className="btn btn-outline-secondary w-100" onClick={this.loadTransactions}>Refresh</button>
            </div>
          </div>
          <div className="col-lg-8 d-flex flex-column">
            <div className="table-wrapper hover-lift flex-grow-1 d-flex flex-column">
              <h5 className="mb-3">Transaction List</h5>
              {error && <div className="alert alert-danger py-2">{error}</div>}
              <div className="table-responsive flex-grow-1">
                <table className="table table-sm align-middle mb-0">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Farmer</th>
                      <th>Retailer</th>
                      <th>Crop</th>
                      <th>Status</th>
                      <th>Time</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {transactions.map(t => (
                      <tr key={t.id}>
                        <td>{t.id}</td>
                        <td>{t.farmer?.name}</td>
                        <td>{t.retailer?.businessName}</td>
                        <td>{t.crop?.name}</td>
                        <td>
                          <span className={`status-badge ${t.status?.toLowerCase()}`}>{t.status}</span>
                        </td>
                        <td>{t.timestamp?.replace('T',' ')}</td>
                        <td>
                          {t.status === 'PENDING' && (
                            <>
                              <button className="btn btn-sm btn-outline-success me-1" onClick={()=>this.accept(t.id)}>Accept</button>
                              <button className="btn btn-sm btn-outline-danger" onClick={()=>this.reject(t.id)}>Reject</button>
                            </>
                          )}
                        </td>
                      </tr>
                    ))}
                    {transactions.length === 0 && !loading && <tr><td colSpan="7" className="text-center text-muted">No transactions</td></tr>}
                    {loading && <tr><td colSpan="7" className="text-center">Loading...</td></tr>}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }
}

export default TransactionComponent;

