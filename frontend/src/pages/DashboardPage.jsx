import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getAiStatus } from "../api/devmindApi";
import { extractErrorMessage } from "../api/httpClient";

const moduleCards = [
  {
    title: "Code Generation",
    description: "Convert software requirements into clean Java classes and methods.",
    path: "/code-generation"
  },
  {
    title: "Bug Detection",
    description: "Analyze code for syntax, runtime, and logical issues.",
    path: "/bug-detection"
  },
  {
    title: "Optimization",
    description: "Get complexity hints and refactoring opportunities.",
    path: "/optimization"
  },
  {
    title: "Test Cases",
    description: "Generate unit, edge, and sample output scenarios.",
    path: "/test-cases"
  },
  {
    title: "Code Quality",
    description: "Score readability, efficiency, and maintainability.",
    path: "/quality"
  },
  {
    title: "Developer Tracker",
    description: "Track activity, score trends, and skill progression.",
    path: "/tracker"
  }
];

function DashboardPage() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [aiStatus, setAiStatus] = useState(null);

  useEffect(() => {
    let mounted = true;

    async function loadStatus() {
      setLoading(true);
      setError("");

      try {
        const status = await getAiStatus();
        if (mounted) {
          setAiStatus(status);
        }
      } catch (requestError) {
        if (mounted) {
          setError(extractErrorMessage(requestError));
        }
      } finally {
        if (mounted) {
          setLoading(false);
        }
      }
    }

    loadStatus();

    return () => {
      mounted = false;
    };
  }, []);

  return (
    <div className="page-root">
      <header className="page-header">
        <p className="eyebrow">DevMind Dashboard</p>
        <h2>AI-Powered Engineering Workflow</h2>
        <p>
          Every module is wired to the backend API. If AI credentials are
          missing, DevMind gracefully falls back to heuristic logic.
        </p>
      </header>

      <section className="dashboard-grid">
        <article className="info-card">
          <h3>AI Provider Status</h3>
          {loading && <p className="placeholder-text">Checking provider status...</p>}

          {!loading && aiStatus && (
            <div className="status-list">
              <p>
                <strong>Configured:</strong> {aiStatus.configured ? "Yes" : "No"}
              </p>
              <p>
                <strong>Provider:</strong> {aiStatus.provider || "N/A"}
              </p>
              <p>
                <strong>Model:</strong> {aiStatus.model || "N/A"}
              </p>
            </div>
          )}

          {!loading && error && <p className="status-chip status-error">{error}</p>}
        </article>

        <article className="info-card">
          <h3>Quick Flow</h3>
          <ol className="flow-list">
            <li>Generate or paste code.</li>
            <li>Analyze bugs and optimize.</li>
            <li>Generate test cases.</li>
            <li>Score quality and save tracker metrics.</li>
          </ol>
        </article>
      </section>

      <section className="module-card-grid">
        {moduleCards.map((module, index) => (
          <Link
            className="module-card"
            style={{ animationDelay: `${index * 80}ms` }}
            key={module.title}
            to={module.path}
          >
            <h3>{module.title}</h3>
            <p>{module.description}</p>
            <span>Open module</span>
          </Link>
        ))}
      </section>
    </div>
  );
}

export default DashboardPage;
