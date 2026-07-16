import { useState, useEffect } from 'react';
import { discoveryApi } from '../services/api';

export default function DiscoverFeed() {
  const [userId, setUserId] = useState(1);
  const [recommendations, setRecommendations] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const fetchRecommendations = async (id) => {
    setLoading(true);
    setError(null);
    try {
      const response = await discoveryApi.getRecommendations(id);
      setRecommendations(response.data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRecommendations(userId);
  }, [userId]);

  return (
    <div className="p-8 max-w-5xl mx-auto">
      <div className="flex justify-between items-end mb-8">
        <div>
          <h1 className="text-4xl font-bold text-swiggy-dark mb-2">Discover New Favorites</h1>
          <p className="text-gray-600">Personalized category recommendations based on your habits.</p>
        </div>
        <div className="glass-card p-2 px-4 rounded-full flex gap-2 items-center">
          <span className="text-sm font-bold text-gray-500">Demo User:</span>
          <select 
            value={userId} 
            onChange={(e) => setUserId(Number(e.target.value))}
            className="bg-transparent font-bold focus:outline-none"
          >
            <option value={1}>Aarti (Habitual)</option>
            <option value={2}>Rohan (Cautious)</option>
            <option value={3}>Karan (Power Browser)</option>
          </select>
        </div>
      </div>

      {error && <div className="bg-red-100 text-red-700 p-4 rounded mb-6">Error: {error}</div>}

      {loading ? (
        <div className="grid md:grid-cols-3 gap-6">
          {[1,2,3].map(i => <div key={i} className="glass-card h-64 animate-pulse"></div>)}
        </div>
      ) : (
        <div className="grid md:grid-cols-3 gap-6">
          {recommendations.length === 0 ? (
            <div className="col-span-3 text-center p-8 text-gray-500">No new recommendations right now.</div>
          ) : (
            recommendations.map((rec, idx) => (
              <div key={idx} className="glass-card p-6 flex flex-col hover:shadow-xl transition-shadow cursor-pointer relative overflow-hidden group">
                <div className="absolute top-0 left-0 w-1 bg-swiggy-primary h-full"></div>
                <div className="flex justify-between items-start mb-4">
                  <h3 className="text-xl font-bold">Category #{rec.categoryId}</h3>
                  <span className="bg-orange-100 text-swiggy-primary text-xs font-bold px-2 py-1 rounded">
                    {(rec.confidenceScore * 100).toFixed(0)}% Match
                  </span>
                </div>
                
                <p className="text-gray-700 text-sm mb-4 flex-grow">{rec.reasoning}</p>
                
                <div className="bg-gray-50 p-3 rounded mt-auto flex items-center gap-2 text-xs text-gray-600 border border-gray-100">
                  <span>🔥</span> {rec.socialProofText}
                </div>
                
                <button 
                  onClick={() => discoveryApi.acceptRecommendation(rec.categoryId).then(()=>alert("Explored!"))}
                  className="mt-4 w-full py-2 bg-swiggy-dark text-white rounded-lg font-bold opacity-0 group-hover:opacity-100 transition-opacity"
                >
                  Explore Category
                </button>
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}
