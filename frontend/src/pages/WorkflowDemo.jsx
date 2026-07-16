import { useState } from 'react';
import { reviewApi } from '../services/api';

export default function WorkflowDemo() {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);

  const startWorkflow = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await reviewApi.runDemoWorkflow();
      setResult(response.data);
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Workflow failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="p-8 max-w-4xl mx-auto">
      <h1 className="text-3xl font-bold mb-6 text-swiggy-dark">AI Discovery Engine Workflow</h1>
      
      <div className="glass-card p-6 mb-8">
        <h2 className="text-xl font-bold mb-4">Pipeline Execution</h2>
        <p className="text-gray-600 mb-4">This demo will run the 5-step analysis pipeline: Ingestion → Agent Analysis → Validation → Insight Generation.</p>
        
        <button 
          onClick={startWorkflow}
          disabled={loading}
          className="bg-swiggy-primary text-white px-6 py-2 rounded-lg font-bold hover:opacity-90 disabled:opacity-50"
        >
          {loading ? 'Running AI Pipeline...' : 'Start Demo Workflow'}
        </button>
      </div>

      {error && (
        <div className="bg-red-100 text-red-700 p-4 rounded-lg mb-8">
          Error: {error}
        </div>
      )}

      {result && (
        <div className="space-y-6">
          <div className="glass-card p-6 border-l-4 border-green-500">
            <h3 className="font-bold text-lg text-green-700">Success!</h3>
            <p>Ingested {result.ingestedCount} reviews.</p>
            <p>Analysis Report: {result.report.title} (Status: {result.report.status})</p>
          </div>

          <h2 className="text-2xl font-bold mt-8 mb-4">Extracted Themes & Insights</h2>
          <div className="grid gap-4 md:grid-cols-2">
            {result.insights.map((insight, idx) => (
              <div key={idx} className="glass-card p-6">
                <div className="flex justify-between items-start mb-2">
                  <h4 className="font-bold text-lg">{insight.theme}</h4>
                  <span className={`px-2 py-1 text-xs font-bold rounded ${
                    insight.sentiment === 'POSITIVE' ? 'bg-green-100 text-green-700' :
                    insight.sentiment === 'NEGATIVE' ? 'bg-red-100 text-red-700' :
                    'bg-gray-100 text-gray-700'
                  }`}>
                    {insight.sentiment}
                  </span>
                </div>
                <p className="text-sm text-gray-600 mb-4">{insight.insightText}</p>
                <div className="bg-gray-50 p-3 rounded text-sm italic border-l-2 border-swiggy-primary">
                  {insight.supportingQuotes.split('||').map((q, i) => (
                    <div key={i} className="mb-1">"{q}"</div>
                  ))}
                </div>
                <div className="mt-4 text-xs font-semibold text-gray-500">
                  Confidence: {(insight.confidence * 100).toFixed(0)}%
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
