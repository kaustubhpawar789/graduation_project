import { useState, useEffect } from 'react';
import { researchApi } from '../services/api';

export default function ResearchHub() {
  const [interviews, setInterviews] = useState([]);
  const [insights, setInsights] = useState([]);
  const [loading, setLoading] = useState(true);

  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    participantName: '',
    participantSegment: '',
    city: '',
    keyTakeaways: '',
    insights: [{ insightType: '', description: '', quote: '' }]
  });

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

  useEffect(() => {
    fetchData();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await researchApi.addInterview(formData);
      setShowForm(false);
      fetchData(); // reload the page
    } catch (err) {
      alert("Failed to save interview");
    }
  };

  const handleInsightChange = (index, field, value) => {
    const newInsights = [...formData.insights];
    newInsights[index][field] = value;
    setFormData({ ...formData, insights: newInsights });
  };

  return (
    <div className="p-8 max-w-6xl mx-auto">
      <div className="flex justify-between items-center mb-4">
        <h1 className="text-4xl font-bold text-swiggy-dark">User Research Hub</h1>
        <button 
          onClick={() => setShowForm(!showForm)}
          className="bg-swiggy-primary text-white px-4 py-2 rounded font-bold"
        >
          {showForm ? 'Cancel' : '+ Log Interview'}
        </button>
      </div>
      <p className="text-gray-600 mb-8 text-lg">Primary qualitative research validation matrix.</p>

      {showForm && (
        <form onSubmit={handleSubmit} className="glass-card p-6 mb-8 border-t-4 border-swiggy-primary">
          <h2 className="text-xl font-bold mb-4">Log New Interview</h2>
          <div className="grid grid-cols-3 gap-4 mb-4">
            <input required placeholder="Name (e.g. Rahul)" className="border p-2 rounded" value={formData.participantName} onChange={e => setFormData({...formData, participantName: e.target.value})} />
            <input required placeholder="Segment (e.g. Habitual)" className="border p-2 rounded" value={formData.participantSegment} onChange={e => setFormData({...formData, participantSegment: e.target.value})} />
            <input required placeholder="City" className="border p-2 rounded" value={formData.city} onChange={e => setFormData({...formData, city: e.target.value})} />
          </div>
          <textarea required placeholder="Key Takeaways" className="border p-2 rounded w-full mb-4" value={formData.keyTakeaways} onChange={e => setFormData({...formData, keyTakeaways: e.target.value})} />
          
          <h3 className="font-bold mb-2">Insight (Optional)</h3>
          <div className="grid grid-cols-1 gap-2 mb-4">
            <input placeholder="Insight Type (e.g. Trust Deficit)" className="border p-2 rounded" value={formData.insights[0].insightType} onChange={e => handleInsightChange(0, 'insightType', e.target.value)} />
            <input placeholder="Description" className="border p-2 rounded" value={formData.insights[0].description} onChange={e => handleInsightChange(0, 'description', e.target.value)} />
            <textarea placeholder="Exact Quote" className="border p-2 rounded" value={formData.insights[0].quote} onChange={e => handleInsightChange(0, 'quote', e.target.value)} />
          </div>
          <button type="submit" className="bg-black text-white px-4 py-2 rounded font-bold">Save Interview</button>
        </form>
      )}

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
