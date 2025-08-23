import React, { useState, useEffect } from 'react';
import FarmerService from '../services/FarmerService';
import AuthService from '../services/AuthService';
import CropService from '../services/CropService'; // added

const FarmerPortal = () => {
  const [fid, setFid] = useState('');
  const [password, setPassword] = useState('');
  const [farmer, setFarmer] = useState(null);
  const [buyers, setBuyers] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [mode, setMode] = useState('login'); // 'login' | 'register'
  const [reg, setReg] = useState({ name: '', village: '', landSize: '', confirm: '' });
  const [successMsg, setSuccessMsg] = useState('');
  const [crops, setCrops] = useState([]); // first 10 sample crops
  const [selectedCropId, setSelectedCropId] = useState('');
  const [landSizeInput, setLandSizeInput] = useState('');
  const [savingCrop, setSavingCrop] = useState(false);

  useEffect(()=>{
    // Preload crops once (limit to 10 for selection UI)
    CropService.getAllCrops()
      .then(res => {
        const list = Array.isArray(res.data) ? res.data.slice(0,10) : [];
        setCrops(list);
      })
      .catch(()=>{});
  },[]);

  const resetMessages = () => { setError(''); setSuccessMsg(''); };

  const login = () => {
    resetMessages();
    setFarmer(null);
    setBuyers([]);
    if (!fid || !password) { setError('Enter FID and Password'); return; }
    setLoading(true);
    FarmerService.login(fid, password)
      .then(res => {
        const f = res.data;
        console.log('Farmer login response:', f); // Debug log
        if (!f) {
          throw new Error('No farmer data received');
        }
        setFarmer(f);
        AuthService.setAuth(fid, password);
        // Only fetch buyers if farmer has an id
        if (f.id) {
          return FarmerService.listBuyers(f.id);
        } else {
          console.warn('Farmer object missing id field, skipping buyers fetch');
          return Promise.resolve({ data: [] });
        }
      })
      .then(res => setBuyers(res.data || []))
      .catch(e => {
        console.error('Login error:', e); // Debug log
        if (e.response) {
          // Server responded with error status
          setError(e.response?.data?.error || `Server error: ${e.response.status}`);
        } else if (e.request) {
          // Network error
          setError('Network error: Cannot connect to server. Make sure backend is running.');
        } else {
          // Other error
          setError(e.message || 'Login failed');
        }
      })
      .finally(()=> setLoading(false));
  };

  const register = () => {
    resetMessages();
    if (!fid || !password || !reg.confirm) { setError('Fill all required fields'); return; }
    if (password !== reg.confirm) { setError('Passwords do not match'); return; }
    setLoading(true);
    const payload = {
      fid: fid,
      FID: fid,
      password: password,
      name: reg.name || undefined,
      village: reg.village || undefined,
      landSize: reg.landSize ? parseFloat(reg.landSize) : 0
    };
    FarmerService.register(payload)
      .then(() => {
        setSuccessMsg('Registration successful. You can now login.');
        setMode('login');
        setPassword('');
        setReg({ name: '', village: '', landSize: '', confirm: '' });
      })
      .catch(e => setError(e.response?.data?.error || 'Registration failed'))
      .finally(()=> setLoading(false));
  };

  const logout = () => {
    AuthService.clearAuth();
    setFarmer(null);
    setBuyers([]);
    setPassword('');
    setSelectedCropId('');
    setLandSizeInput('');
  };

  const saveCurrentCrop = () => {
    setError(''); setSuccessMsg('');
    if (!farmer) { setError('Please login first'); return; }
    if (!farmer.id) { setError('Farmer ID not available. Please try logging in again.'); return; }
    if (!selectedCropId) { setError('Select a crop'); return; }
    if (!landSizeInput || parseFloat(landSizeInput) <= 0) { setError('Enter valid land size'); return; }
    setSavingCrop(true);
    FarmerService.setCurrentCrop(farmer.id, parseInt(selectedCropId,10), parseFloat(landSizeInput))
      .then(res => {
        setFarmer(res.data);
        setSuccessMsg('Current crop & land size updated');
      })
      .catch(e => setError(e.response?.data?.error || 'Update failed'))
      .finally(()=> setSavingCrop(false));
  };

  return (
    <div className="container py-4">
      <h2 className="fw-semibold mb-3">Farmer Portal</h2>
      <div className="mb-3 d-flex gap-2">
        <button className={`btn btn-sm ${mode==='login'?'btn-primary':'btn-outline-primary'}`} onClick={()=>{setMode('login'); resetMessages();}}>Login</button>
        <button className={`btn btn-sm ${mode==='register'?'btn-primary':'btn-outline-primary'}`} onClick={()=>{setMode('register'); resetMessages();}}>Register / Set Password</button>
      </div>

      <div className="card shadow-sm mb-4">
        <div className="card-body">
          {mode === 'login' && (
            <div className="row g-2 align-items-end">
              <div className="col-sm-3">
                <label className="form-label">FID</label>
                <input className="form-control" value={fid} onChange={e=>setFid(e.target.value)} placeholder="Enter FID" />
              </div>
              <div className="col-sm-3">
                <label className="form-label">Password</label>
                <input type="password" className="form-control" value={password} onChange={e=>setPassword(e.target.value)} placeholder="Password" />
              </div>
              <div className="col-sm-3">
                {farmer ? (
                  <button className="btn btn-outline-secondary w-100" onClick={logout}>Logout</button>
                ) : (
                  <button className="btn btn-primary w-100" onClick={login} disabled={loading}>{loading ? 'Loading...' : 'Login'}</button>
                )}
              </div>
              {error && <div className="col-12"><div className="alert alert-danger py-2 mt-2 mb-0">{error}</div></div>}
              {successMsg && <div className="col-12"><div className="alert alert-success py-2 mt-2 mb-0">{successMsg}</div></div>}
            </div>
          )}
          {mode === 'register' && (
            <div className="row g-3">
              <div className="col-sm-3">
                <label className="form-label">FID *</label>
                <input className="form-control" value={fid} onChange={e=>setFid(e.target.value)} placeholder="Unique FID" />
              </div>
              <div className="col-sm-3">
                <label className="form-label">Password *</label>
                <input type="password" className="form-control" value={password} onChange={e=>setPassword(e.target.value)} placeholder="Create password" />
              </div>
              <div className="col-sm-3">
                <label className="form-label">Confirm Password *</label>
                <input type="password" className="form-control" value={reg.confirm} onChange={e=>setReg({...reg, confirm:e.target.value})} placeholder="Repeat password" />
              </div>
              <div className="col-sm-3">
                <label className="form-label">Name</label>
                <input className="form-control" value={reg.name} onChange={e=>setReg({...reg, name:e.target.value})} placeholder="Farmer name" />
              </div>
              <div className="col-sm-3">
                <label className="form-label">Village</label>
                <input className="form-control" value={reg.village} onChange={e=>setReg({...reg, village:e.target.value})} placeholder="Village" />
              </div>
              <div className="col-sm-3">
                <label className="form-label">Land Size (acre)</label>
                <input className="form-control" value={reg.landSize} onChange={e=>setReg({...reg, landSize:e.target.value})} placeholder="0" />
              </div>
              <div className="col-sm-3 d-flex align-items-end">
                <button className="btn btn-success w-100" onClick={register} disabled={loading}>{loading ? 'Saving...' : 'Register / Set Password'}</button>
              </div>
              {error && <div className="col-12"><div className="alert alert-danger py-2 mt-2 mb-0">{error}</div></div>}
              {successMsg && <div className="col-12"><div className="alert alert-success py-2 mt-2 mb-0">{successMsg}</div></div>}
              <div className="col-12 small text-muted">If the FID already exists with a password you must use Login.</div>
            </div>
          )}
        </div>
      </div>

      {farmer && mode === 'login' && (
        <>
          <div className="row g-4 mb-4">
            <div className="col-md-6">
              <div className="card h-100 shadow-sm">
                <div className="card-body">
                  <h5 className="card-title mb-3">Farmer Profile</h5>
                  <dl className="row mb-0 small">
                    <dt className="col-5">Name</dt><dd className="col-7">{farmer.name}</dd>
                    <dt className="col-5">FID</dt><dd className="col-7">{farmer.fid || farmer.FID}</dd>
                    <dt className="col-5">Village</dt><dd className="col-7">{farmer.village || '-'}</dd>
                    <dt className="col-5">Land Size</dt><dd className="col-7">{farmer.landSize || '-'}</dd>
                    <dt className="col-5">Current Crop</dt><dd className="col-7">{farmer.currentCrop ? farmer.currentCrop.name : '-'}</dd>
                    <dt className="col-5">Selling Crop</dt><dd className="col-7">{farmer.sellingCrop ? farmer.sellingCrop.name : '-'}</dd>
                  </dl>
                  <hr />
                  <h6 className="fw-semibold mb-2">Set / Update Current Crop</h6>
                  <div className="row g-2 align-items-end mb-2">
                    <div className="col-sm-6">
                      <label className="form-label">Select Crop</label>
                      <select className="form-select" value={selectedCropId} onChange={e=>setSelectedCropId(e.target.value)}>
                        <option value="">-- choose crop --</option>
                        {crops.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                      </select>
                    </div>
                    <div className="col-sm-4">
                      <label className="form-label">Land Size (acre)</label>
                      <input className="form-control" value={landSizeInput} onChange={e=>setLandSizeInput(e.target.value)} placeholder="e.g. 2.5" />
                    </div>
                    <div className="col-sm-2 d-grid">
                      <button className="btn btn-primary" disabled={savingCrop} onClick={saveCurrentCrop}>{savingCrop ? 'Saving...' : 'Save'}</button>
                    </div>
                  </div>
                  <small className="text-muted">Select one of the sample crops (first 10) and specify land size to record your current cultivation.</small>
                </div>
              </div>
            </div>
            <div className="col-md-6">
              <div className="card h-100 shadow-sm">
                <div className="card-body d-flex flex-column">
                  <h5 className="card-title mb-3">Potential Buyers</h5>
                  <div className="table-responsive flex-grow-1">
                    <table className="table table-sm align-middle mb-0">
                      <thead className="table-light">
                        <tr>
                          <th>Name</th>
                          <th>Contact</th>
                          <th>Phone</th>
                        </tr>
                      </thead>
                      <tbody>
                        {buyers.map(b => (
                          <tr key={b.id}>
                            <td>{b.businessName}</td>
                            <td>{b.contactPerson}</td>
                            <td>{b.phoneNumber}</td>
                          </tr>
                        ))}
                        {buyers.length === 0 && <tr><td colSpan="3" className="text-center text-muted">No buyers found</td></tr>}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default FarmerPortal;
//