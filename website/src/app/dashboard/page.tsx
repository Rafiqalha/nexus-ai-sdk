"use client";

import { useEffect, useState } from "react";
import { Eye, EyeOff } from "lucide-react";

interface VerificationEvent {
  id: string;
  credential_id: string;
  session_id: string;
  decision: string;
  risk_score: number;
  latency_ms: number;
  runtime_version: string;
  created_at: string;
}

export default function DashboardPage() {
  const [events, setEvents] = useState<VerificationEvent[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [visibleCredentials, setVisibleCredentials] = useState<Set<string>>(new Set());

  const toggleVisibility = (id: string) => {
    setVisibleCredentials(prev => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const fetchEvents = async () => {
    try {
      const response = await fetch("http://localhost:3001/v1/events");
      if (!response.ok) {
        throw new Error("Failed to fetch events");
      }
      const data = await response.json();
      setEvents(data);
    } catch (err: any) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEvents();
    const interval = setInterval(fetchEvents, 3000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="min-h-screen bg-slate-900 text-slate-100 p-8">
      <div className="max-w-6xl mx-auto">
        <h1 className="text-3xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-cyan-400 to-blue-500 mb-8">
          Verification Dashboard
        </h1>

        <div className="bg-slate-800 rounded-xl border border-slate-700 overflow-hidden shadow-2xl">
          <div className="p-4 bg-slate-800/50 border-b border-slate-700 flex justify-between items-center">
            <h2 className="text-xl font-semibold text-slate-200">Real-time Events</h2>
            <div className="flex items-center space-x-2">
              <div className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></div>
              <span className="text-sm text-slate-400">Live</span>
            </div>
          </div>

          {loading && events.length === 0 ? (
            <div className="p-12 text-center text-slate-500">Loading observability data...</div>
          ) : error ? (
            <div className="p-12 text-center text-red-400 bg-red-950/20">{error}</div>
          ) : events.length === 0 ? (
            <div className="p-12 text-center text-slate-500">No events found. Waiting for activity...</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm text-slate-300">
                <thead className="bg-slate-900/50 text-xs uppercase text-slate-400">
                  <tr>
                    <th className="px-6 py-4 font-medium">Time</th>
                    <th className="px-6 py-4 font-medium">Credential ID</th>
                    <th className="px-6 py-4 font-medium">Session ID</th>
                    <th className="px-6 py-4 font-medium">Decision</th>
                    <th className="px-6 py-4 font-medium">Risk Score</th>
                    <th className="px-6 py-4 font-medium">Latency</th>
                    <th className="px-6 py-4 font-medium">Runtime</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-700/50">
                  {events.map((event) => (
                    <tr key={event.id} className="hover:bg-slate-700/20 transition-colors">
                      <td className="px-6 py-4 whitespace-nowrap text-slate-400">
                        {new Date(event.created_at).toLocaleTimeString()}
                      </td>
                      <td className="px-6 py-4 font-mono text-xs text-blue-400">
                        <div className="flex items-center space-x-2">
                          <span>
                            {visibleCredentials.has(event.id) 
                              ? event.credential_id 
                              : `${event.credential_id.substring(0, 8)}....${event.credential_id.substring(event.credential_id.length - 4)}`}
                          </span>
                          <button 
                            onClick={() => toggleVisibility(event.id)}
                            className="text-slate-500 hover:text-slate-300 transition-colors focus:outline-none"
                            title="Toggle Visibility"
                          >
                            {visibleCredentials.has(event.id) ? <EyeOff size={14} /> : <Eye size={14} />}
                          </button>
                        </div>
                      </td>
                      <td className="px-6 py-4 font-mono text-xs text-slate-500">
                        {event.session_id || "N/A"}
                      </td>
                      <td className="px-6 py-4">
                        <span
                          className={`px-2.5 py-1 rounded-full text-xs font-medium ${
                            event.decision === "ACCEPT"
                              ? "bg-emerald-500/10 text-emerald-400 border border-emerald-500/20"
                              : "bg-red-500/10 text-red-400 border border-red-500/20"
                          }`}
                        >
                          {event.decision}
                        </span>
                      </td>
                      <td className="px-6 py-4">
                        <div className="flex items-center space-x-2">
                          <div className="w-16 h-1.5 bg-slate-700 rounded-full overflow-hidden">
                            <div
                              className={`h-full rounded-full ${
                                event.risk_score < 0.1 ? "bg-emerald-400" : "bg-amber-400"
                              }`}
                              style={{ width: `${Math.min(event.risk_score * 1000, 100)}%` }}
                            ></div>
                          </div>
                          <span className="font-mono text-xs">{event.risk_score.toFixed(4)}</span>
                        </div>
                      </td>
                      <td className="px-6 py-4 font-mono text-xs text-cyan-400">
                        {event.latency_ms.toFixed(2)} ms
                      </td>
                      <td className="px-6 py-4 text-xs text-slate-500">{event.runtime_version}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
