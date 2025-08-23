import React from 'react';
import { Link } from 'react-router-dom';

const HomeLanding = () => {
  return (
    <div className="landing-wrapper fade-in">
      <section className="hero-block hover-lift">
        <div className="hero-content">
          <h1 className="display-title">
            <span className="accent-leaf"/>Welcome to <span className="text-gradient">Annadatha</span>
          </h1>
          <p className="lead-intro">A unified digital bridge connecting <strong>Farmers</strong>, <strong>Retailers</strong>, and <strong>Agricultural Intelligence</strong> to streamline crop lifecycle, market transparency, and secure transactions.</p>
          <div className="cta-row">
            <Link to="/farmer-portal" className="btn btn-primary btn-lg">Farmer Portal</Link>
            <Link to="/farmers" className="btn btn-outline-secondary btn-lg">View Farmers</Link>
            <Link to="/crops" className="btn btn-success btn-lg">Explore Crops</Link>
          </div>
          <div className="metrics-row">
            <div className="metric-card">
              <h4>Real-time</h4>
              <p>Instant crop sale requests & buyer matching.</p>
            </div>
            <div className="metric-card">
              <h4>Secure</h4>
              <p>BCrypt-backed FID identity & controlled access.</p>
            </div>
            <div className="metric-card">
              <h4>Insightful</h4>
              <p>Structured crop & transaction data for decisions.</p>
            </div>
          </div>
        </div>
      </section>

      <section className="info-grid">
        <div className="info-card hover-lift gradient-border">
          <h3>Why Annadatha?</h3>
          <p>Legacy supply chains suffer from fragmented data and low transparency. Annadatha centralizes farmer profiles, crop metadata, and retailer intents so value moves faster and fairly.</p>
          <ul className="list-check">
            <li>Unified crop catalog & farmer mapping</li>
            <li>Retailer purchase intent alignment</li>
            <li>Reduced negotiation friction</li>
          </ul>
        </div>
        <div className="info-card hover-lift gradient-border">
          <h3>Core Features</h3>
          <ul className="feature-list">
            <li><span>FID-based onboarding & password initialization</span></li>
            <li><span>Secure farmer to retailer crop offer workflow</span></li>
            <li><span>Batch crop & user registration APIs</span></li>
            <li><span>Transaction status lifecycle (Pending → Accepted/Rejected)</span></li>
          </ul>
        </div>
        <div className="info-card hover-lift gradient-border">
          <h3>Trust & Security</h3>
          <p>Spring Security + BCrypt encoding ensures stored credentials remain protected. Only authenticated users can initiate or accept transactions.</p>
          <p className="small text-muted mb-0">Future roadmap: role-based access, activity audit trail, analytics dashboard.</p>
        </div>
      </section>

      <section className="roadmap-section hover-lift">
        <h3 className="section-sub">Roadmap Highlights</h3>
        <div className="roadmap-grid">
          <div className="road-item"><h5>Analytics</h5><p>Yield vs. region dashboards & pricing insights.</p></div>
          <div className="road-item"><h5>Notifications</h5><p>Live acceptance / counter offers in real-time.</p></div>
          <div className="road-item"><h5>Smart Matching</h5><p>Recommend buyers based on crop inventory & history.</p></div>
          <div className="road-item"><h5>Localization</h5><p>Multi-language UI & offline-ready field modes.</p></div>
        </div>
      </section>

      <footer className="landing-footer">
        <p className="mb-1">© {new Date().getFullYear()} Annadatha Platform</p>
        <small className="text-muted">Empowering sustainable agriculture through connected data systems.</small>
      </footer>
    </div>
  );
};

export default HomeLanding;
