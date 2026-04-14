import { useMemo, useState } from "react";
import {
  createUser,
  getRecentActivities,
  getUserSummary,
  logActivity,
  saveScore
} from "../api/devmindApi";
import { extractErrorMessage } from "../api/httpClient";
import AsyncState from "../components/AsyncState";
import {
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis
} from "recharts";

function TrackerPage() {
  const [userForm, setUserForm] = useState({ username: "", email: "" });
  const [activityForm, setActivityForm] = useState({
    userId: "",
    moduleName: "Code Generation",
    actionType: "Generate",
    details: "",
    successful: true
  });
  const [scoreForm, setScoreForm] = useState({
    userId: "",
    readability: 7,
    efficiency: 7,
    maintainability: 7
  });
  const [queryForm, setQueryForm] = useState({ userId: "", limit: 20 });

  const [loading, setLoading] = useState({
    user: false,
    activity: false,
    score: false,
    summary: false
  });

  const [error, setError] = useState("");
  const [lastAction, setLastAction] = useState("");
  const [summary, setSummary] = useState(null);
  const [activities, setActivities] = useState([]);
  const [createdUser, setCreatedUser] = useState(null);

  const chartData = useMemo(() => {
    if (!summary?.progressTrend?.length) {
      return [];
    }

    return summary.progressTrend.map((item, index) => ({
      index: index + 1,
      score: Number(item.overallScore?.toFixed?.(2) || item.overallScore || 0)
    }));
  }, [summary]);

  function patchLoading(key, value) {
    setLoading((prev) => ({ ...prev, [key]: value }));
  }

  function handleTextFormChange(setter) {
    return (event) => {
      const { name, value, type, checked } = event.target;
      setter((prev) => ({ ...prev, [name]: type === "checkbox" ? checked : value }));
    };
  }

  async function submitCreateUser(event) {
    event.preventDefault();
    patchLoading("user", true);
    setError("");

    try {
      const response = await createUser(userForm);
      setCreatedUser(response);
      const userId = String(response.id || "");
      setActivityForm((prev) => ({ ...prev, userId }));
      setScoreForm((prev) => ({ ...prev, userId }));
      setQueryForm((prev) => ({ ...prev, userId }));
      setLastAction("User profile created.");
    } catch (requestError) {
      setError(extractErrorMessage(requestError));
    } finally {
      patchLoading("user", false);
    }
  }

  async function submitLogActivity(event) {
    event.preventDefault();
    patchLoading("activity", true);
    setError("");

    try {
      await logActivity({
        ...activityForm,
        userId: Number(activityForm.userId)
      });
      setLastAction("Activity logged successfully.");
    } catch (requestError) {
      setError(extractErrorMessage(requestError));
    } finally {
      patchLoading("activity", false);
    }
  }

  async function submitScore(event) {
    event.preventDefault();
    patchLoading("score", true);
    setError("");

    try {
      await saveScore({
        ...scoreForm,
        userId: Number(scoreForm.userId),
        readability: Number(scoreForm.readability),
        efficiency: Number(scoreForm.efficiency),
        maintainability: Number(scoreForm.maintainability)
      });
      setLastAction("Score snapshot saved.");
    } catch (requestError) {
      setError(extractErrorMessage(requestError));
    } finally {
      patchLoading("score", false);
    }
  }

  async function fetchSummary(event) {
    event.preventDefault();
    patchLoading("summary", true);
    setError("");

    try {
      const userId = Number(queryForm.userId);
      const [summaryResponse, activityResponse] = await Promise.all([
        getUserSummary(userId),
        getRecentActivities(userId, Number(queryForm.limit || 20))
      ]);

      setSummary(summaryResponse);
      setActivities(Array.isArray(activityResponse) ? activityResponse : []);
      setLastAction("Progress summary refreshed.");
    } catch (requestError) {
      setError(extractErrorMessage(requestError));
    } finally {
      patchLoading("summary", false);
    }
  }

  return (
    <div className="page-root">
      <header className="page-header">
        <p className="eyebrow">Module</p>
        <h2>Developer Performance Tracker</h2>
        <p>Create users, log activities, store score snapshots, and visualize progress trends.</p>
      </header>

      <AsyncState loading={false} error={error} />
      {lastAction && <p className="status-chip status-success">{lastAction}</p>}

      <section className="tracker-grid">
        <form className="form-card" onSubmit={submitCreateUser}>
          <h3>Create User</h3>
          <label>
            Username
            <input
              name="username"
              value={userForm.username}
              onChange={handleTextFormChange(setUserForm)}
              required
            />
          </label>
          <label>
            Email
            <input
              type="email"
              name="email"
              value={userForm.email}
              onChange={handleTextFormChange(setUserForm)}
              required
            />
          </label>
          <button type="submit" disabled={loading.user}>
            {loading.user ? "Creating..." : "Create User"}
          </button>

          {createdUser && (
            <p className="placeholder-text">
              Active user: {createdUser.username} (ID {createdUser.id})
            </p>
          )}
        </form>

        <form className="form-card" onSubmit={submitLogActivity}>
          <h3>Log Activity</h3>
          <label>
            User ID
            <input
              name="userId"
              value={activityForm.userId}
              onChange={handleTextFormChange(setActivityForm)}
              required
            />
          </label>
          <label>
            Module Name
            <input
              name="moduleName"
              value={activityForm.moduleName}
              onChange={handleTextFormChange(setActivityForm)}
              required
            />
          </label>
          <label>
            Action Type
            <input
              name="actionType"
              value={activityForm.actionType}
              onChange={handleTextFormChange(setActivityForm)}
              required
            />
          </label>
          <label>
            Details
            <textarea
              name="details"
              value={activityForm.details}
              onChange={handleTextFormChange(setActivityForm)}
              rows={4}
            />
          </label>
          <label className="checkbox-row">
            <input
              type="checkbox"
              name="successful"
              checked={activityForm.successful}
              onChange={handleTextFormChange(setActivityForm)}
            />
            Mark as successful
          </label>
          <button type="submit" disabled={loading.activity}>
            {loading.activity ? "Saving..." : "Log Activity"}
          </button>
        </form>

        <form className="form-card" onSubmit={submitScore}>
          <h3>Save Score Snapshot</h3>
          <label>
            User ID
            <input
              name="userId"
              value={scoreForm.userId}
              onChange={handleTextFormChange(setScoreForm)}
              required
            />
          </label>
          <label>
            Readability (0-10)
            <input
              type="number"
              min="0"
              max="10"
              name="readability"
              value={scoreForm.readability}
              onChange={handleTextFormChange(setScoreForm)}
            />
          </label>
          <label>
            Efficiency (0-10)
            <input
              type="number"
              min="0"
              max="10"
              name="efficiency"
              value={scoreForm.efficiency}
              onChange={handleTextFormChange(setScoreForm)}
            />
          </label>
          <label>
            Maintainability (0-10)
            <input
              type="number"
              min="0"
              max="10"
              name="maintainability"
              value={scoreForm.maintainability}
              onChange={handleTextFormChange(setScoreForm)}
            />
          </label>
          <button type="submit" disabled={loading.score}>
            {loading.score ? "Saving..." : "Save Score"}
          </button>
        </form>
      </section>

      <section className="content-grid tracker-summary">
        <form className="form-card" onSubmit={fetchSummary}>
          <h3>Fetch Summary</h3>
          <label>
            User ID
            <input
              name="userId"
              value={queryForm.userId}
              onChange={handleTextFormChange(setQueryForm)}
              required
            />
          </label>
          <label>
            Recent activity limit
            <input
              type="number"
              min="1"
              max="100"
              name="limit"
              value={queryForm.limit}
              onChange={handleTextFormChange(setQueryForm)}
            />
          </label>
          <button type="submit" disabled={loading.summary}>
            {loading.summary ? "Loading..." : "Load Summary"}
          </button>
        </form>

        <article className="result-card chart-card">
          <h3>Progress Trend</h3>
          {chartData.length ? (
            <div className="chart-wrap">
              <ResponsiveContainer width="100%" height={240}>
                <LineChart data={chartData}>
                  <CartesianGrid strokeDasharray="4 4" />
                  <XAxis dataKey="index" />
                  <YAxis domain={[0, 10]} />
                  <Tooltip />
                  <Line
                    type="monotone"
                    dataKey="score"
                    stroke="#cc5f1d"
                    strokeWidth={3}
                    dot={{ r: 4 }}
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <p className="placeholder-text">Progress chart appears after score snapshots are saved.</p>
          )}
        </article>
      </section>

      <section className="content-grid two-col">
        <article className="result-card">
          <h3>Summary Payload</h3>
          {summary ? (
            <pre>{JSON.stringify(summary, null, 2)}</pre>
          ) : (
            <p className="placeholder-text">User summary response appears here.</p>
          )}
        </article>

        <article className="result-card">
          <h3>Recent Activities</h3>
          {activities.length ? (
            <pre>{JSON.stringify(activities, null, 2)}</pre>
          ) : (
            <p className="placeholder-text">Recent activity list appears here.</p>
          )}
        </article>
      </section>
    </div>
  );
}

export default TrackerPage;