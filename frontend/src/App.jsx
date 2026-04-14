import { Suspense, lazy } from "react";
import { Navigate, NavLink, Route, Routes } from "react-router-dom";

const DashboardPage = lazy(() => import("./pages/DashboardPage"));
const CodeGenerationPage = lazy(() => import("./pages/CodeGenerationPage"));
const BugDetectionPage = lazy(() => import("./pages/BugDetectionPage"));
const OptimizationPage = lazy(() => import("./pages/OptimizationPage"));
const TestCasesPage = lazy(() => import("./pages/TestCasesPage"));
const QualityPage = lazy(() => import("./pages/QualityPage"));
const TrackerPage = lazy(() => import("./pages/TrackerPage"));

const navigation = [
  {
    to: "/dashboard",
    label: "Dashboard",
    caption: "Platform status"
  },
  {
    to: "/code-generation",
    label: "Code Generation",
    caption: "Problem to source code"
  },
  {
    to: "/bug-detection",
    label: "Bug Detection",
    caption: "Find issues and fixes"
  },
  {
    to: "/optimization",
    label: "Optimization",
    caption: "Improve readability and speed"
  },
  {
    to: "/test-cases",
    label: "Test Cases",
    caption: "Unit and edge scenarios"
  },
  {
    to: "/quality",
    label: "Code Quality",
    caption: "Readability efficiency score"
  },
  {
    to: "/tracker",
    label: "Developer Tracker",
    caption: "Progress and activity"
  }
];

function App() {
  return (
    <div className="app-shell">
      <div className="ambient ambient-warm" />
      <div className="ambient ambient-cool" />

      <aside className="sidebar">
        <div className="brand-card">
          <p className="brand-kicker">DevMind</p>
          <h1>AI Engineering Studio</h1>
          <p>
            Full-stack software engineering workflow with AI-assisted generation,
            analysis, and progress tracking.
          </p>
        </div>

        <nav className="nav-grid" aria-label="Primary navigation">
          {navigation.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `nav-tile${isActive ? " nav-tile-active" : ""}`
              }
            >
              <span className="nav-title">{item.label}</span>
              <span className="nav-caption">{item.caption}</span>
            </NavLink>
          ))}
        </nav>

        <div className="phase-chip">Phase 4 Frontend Active</div>
      </aside>

      <main className="workspace-panel">
        <Suspense
          fallback={
            <div className="page-root">
              <p className="status-chip status-loading">Loading module...</p>
            </div>
          }
        >
          <Routes>
            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/code-generation" element={<CodeGenerationPage />} />
            <Route path="/bug-detection" element={<BugDetectionPage />} />
            <Route path="/optimization" element={<OptimizationPage />} />
            <Route path="/test-cases" element={<TestCasesPage />} />
            <Route path="/quality" element={<QualityPage />} />
            <Route path="/tracker" element={<TrackerPage />} />
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </Suspense>
      </main>
    </div>
  );
}

export default App;
