import { useState, useEffect } from 'react';
import { researchApi } from '../services/api';

export default function ResearchHub() {
  const [interviews, setInterviews] = useState([]);
  const [insights, setInsights] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [interviewsRes, matrixRes] = await Promise.all([
          researchApi.getInterviews(),
          researchApi.getValidationMatrix()
        ]);
        setInterviews(interviewsRes.data);
        setInsights(matrixRes.data);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  return (
    <div className="p-8 max-w-6xl mx-auto">
      <h1 className="text-4xl font-bold mb-4 text-swiggy-dark">User Research Hub</h1>
      <p className="text-gray-600 mb-8 text-lg">Primary qualitative research validation matrix.</p>

      {loading ? (
        <p>Loading research data...</p>
      ) : (
        <div className="grid lg:grid-cols-2 gap-8">
          <div>
            <h2 className="text-2xl font-bold mb-6">User Interviews</h2>
            <div className="space-y-4">
              {interviews.map(inv => (
                <div key={inv.id} className="glass-card p-6 border-l-4 border-swiggy-primary">
                  <div className="flex justify-between items-start mb-2">
                    <h3 className="font-bold text-lg">{inv.participantName}</h3>
                    <span className="text-xs bg-gray-100 px-2 py-1 rounded font-bold text-gray-600">{inv.participantSegment}</span>
                  </div>
                  <div className="text-xs text-gray-500 mb-3">{inv.city} • {new Date(inv.interviewDate).toLocaleDateString()}</div>
                  <p className="text-sm text-gray-700 italic">Key Takeaway: {inv.keyTakeaways}</p>
                </div>
              ))}
            </div>
          </div>

          <div>
            <h2 className="text-2xl font-bold mb-6">Validation Matrix (Human vs AI)</h2>
            <div className="space-y-4">
              {insights.map(ins => (
                <div key={ins.id} className="glass-card p-6 bg-orange-50/50">
                  <h3 className="font-bold text-swiggy-primary mb-2">Insight: {ins.insightType}</h3>
                  <p className="text-sm text-gray-800 mb-3">{ins.description}</p>
                  <div className="bg-white p-3 rounded text-sm italic border border-gray-100 shadow-sm text-gray-600">
                    "{ins.quote}"
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
