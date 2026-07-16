import { useState, useEffect } from 'react';
import { reviewApi } from '../services/api';

export default function ReviewDashboard() {
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    reviewApi.getReports()
      .then(res => setReports(res.data))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="p-8 max-w-6xl mx-auto">
      <h1 className="text-3xl font-bold mb-8">Review Analysis Dashboard</h1>
      
      {loading ? (
        <p>Loading reports...</p>
      ) : (
        <div className="grid gap-6">
          {reports.length === 0 ? (
            <div className="glass-card p-8 text-center text-gray-500">
              No reports generated yet. Go to the AI Workflow to run an analysis.
            </div>
          ) : (
            reports.map(report => (
              <div key={report.id} className="glass-card p-6 flex justify-between items-center">
                <div>
                  <h3 className="text-xl font-bold">{report.title}</h3>
                  <p className="text-sm text-gray-500">{new Date(report.generatedAt).toLocaleString()}</p>
                  <p className="mt-2 text-gray-700">{report.summary}</p>
                </div>
                <div className="text-right">
                  <div className="text-2xl font-bold text-swiggy-primary">{report.totalReviewsAnalyzed}</div>
                  <div className="text-xs text-gray-500 uppercase font-bold">Reviews</div>
                  <div className={`mt-2 text-sm font-bold ${report.status === 'COMPLETED' ? 'text-green-600' : 'text-yellow-600'}`}>
                    {report.status}
                  </div>
                </div>
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}
