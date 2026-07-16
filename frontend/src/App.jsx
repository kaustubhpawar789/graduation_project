import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import WorkflowDemo from './pages/WorkflowDemo';
import ReviewDashboard from './pages/ReviewDashboard';
import DiscoverFeed from './pages/DiscoverFeed';
import ChatDiscovery from './pages/ChatDiscovery';
import ResearchHub from './pages/ResearchHub';

function Navbar() {
  return (
    <nav className="bg-white shadow p-4 flex justify-between items-center">
      <div className="font-bold text-xl text-swiggy-primary flex items-center gap-2">
        <span>🍔</span> SwiggyDiscover
      </div>
      <div className="flex gap-4">
        <Link to="/" className="text-gray-600 hover:text-swiggy-primary">Home</Link>
        <Link to="/workflow" className="text-gray-600 hover:text-swiggy-primary font-bold">AI Workflow</Link>
        <Link to="/dashboard" className="text-gray-600 hover:text-swiggy-primary font-bold">Dashboard</Link>
        <Link to="/discover" className="text-gray-600 hover:text-swiggy-primary font-bold">Discover Feed</Link>
        <Link to="/chat" className="text-gray-600 hover:text-swiggy-primary font-bold">AI Chat</Link>
        <Link to="/research" className="text-gray-600 hover:text-swiggy-primary font-bold">Research Hub</Link>
      </div>
    </nav>
  );
}

function Landing() {
  return (
    <div className="p-8 text-center mt-20">
      <h1 className="text-5xl font-bold mb-4">Welcome to SwiggyDiscover AI</h1>
      <p className="text-gray-600 text-lg">Navigate to the AI Workflow to see the discovery engine in action.</p>
    </div>
  );
}

function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<Landing />} />
        <Route path="/workflow" element={<WorkflowDemo />} />
        <Route path="/dashboard" element={<ReviewDashboard />} />
        <Route path="/discover" element={<DiscoverFeed />} />
        <Route path="/chat" element={<ChatDiscovery />} />
        <Route path="/research" element={<ResearchHub />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
