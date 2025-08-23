import React from 'react';
import './App.css';
import { BrowserRouter as Router, Route, Routes, Link, useLocation } from 'react-router-dom';
import FarmerComponent from './components/FarmerComponent';
import RetailerComponent from './components/RetailerComponent';
import CropComponent from './components/CropComponent';
import TransactionComponent from './components/TransactionComponent';
import FarmerPortal from './components/FarmerPortal';
import HomeLanding from './components/HomeLanding';

// Helper to add active class
const NavBar = () => {
  const location = useLocation();
  const isActive = (path) => location.pathname === path;
  return (
    <nav className="navbar navbar-expand-lg">
      <div className="container-fluid">
        <Link to="/" className="navbar-brand fw-bold">Annadatha</Link>
        <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#nav" aria-controls="nav" aria-expanded="false" aria-label="Toggle navigation">
          <span className="navbar-toggler-icon"></span>
        </button>
        <div className="collapse navbar-collapse" id="nav">
          <ul className="navbar-nav me-auto mb-2 mb-lg-0">
            <li className="nav-item"><Link to="/farmers" className={`nav-link ${isActive('/farmers') ? 'active' : ''}`}>Farmers</Link></li>
            <li className="nav-item"><Link to="/retailers" className={`nav-link ${isActive('/retailers') ? 'active' : ''}`}>Retailers</Link></li>
            <li className="nav-item"><Link to="/crops" className={`nav-link ${isActive('/crops') ? 'active' : ''}`}>Crops</Link></li>
            <li className="nav-item"><Link to="/transactions" className={`nav-link ${isActive('/transactions') ? 'active' : ''}`}>Transactions</Link></li>
            <li className="nav-item"><Link to="/farmer-portal" className={`nav-link ${isActive('/farmer-portal') ? 'active' : ''}`}>Farmer Portal</Link></li>
          </ul>
        </div>
      </div>
    </nav>
  );
};

function App() {
  return (
    <Router>
      <div className="app-root">
        <NavBar />
        <main>
          <Routes>
            <Route path="/" element={<HomeLanding />} />
            <Route path="/farmers" element={<FarmerComponent />} />
            <Route path="/retailers" element={<RetailerComponent />} />
            <Route path="/crops" element={<CropComponent />} />
            <Route path="/transactions" element={<TransactionComponent />} />
            <Route path="/farmer-portal" element={<FarmerPortal />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;