import { useState } from "react";
import { analyzeQuality } from "../api/devmindApi";
import { extractErrorMessage } from "../api/httpClient";
import AsyncState from "../components/AsyncState";

function QualityPage() {
  const [form, setForm] = useState({
    code: "public class Billing {\n  public double total(double[] values) {\n    double sum = 0;\n    for (double value : values) {\n      sum += value;\n    }\n    return sum;\n  }\n}"
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [result, setResult] = useState(null);

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError("");

    try {
      const response = await analyzeQuality(form);
      setResult(response);
    } catch (requestError) {
      setError(extractErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page-root">
      <header className="page-header">
        <p className="eyebrow">Module</p>
        <h2>Code Quality Analyzer</h2>
        <p>Measure readability, efficiency, and maintainability with practical improvement notes.</p>
      </header>

      <div className="content-grid two-col">
        <form className="form-card" onSubmit={handleSubmit}>
          <label>
            Code Input
            <textarea
              name="code"
              value={form.code}
              onChange={handleChange}
              rows={14}
              required
            />
          </label>

          <button type="submit" disabled={loading}>
            {loading ? "Scoring..." : "Analyze Quality"}
          </button>

          <AsyncState loading={loading} error={error} />
        </form>

        <section className="stack-panel">
          <article className="score-card">
            <h3>Scores</h3>
            {result ? (
              <div className="score-grid">
                <div>
                  <p>Readability</p>
                  <strong>{result.readability}/10</strong>
                </div>
                <div>
                  <p>Efficiency</p>
                  <strong>{result.efficiency}/10</strong>
                </div>
                <div>
                  <p>Maintainability</p>
                  <strong>{result.maintainability}/10</strong>
                </div>
              </div>
            ) : (
              <p className="placeholder-text">Score values appear here after analysis.</p>
            )}
          </article>

          <article className="result-card">
            <h3>Improvement Suggestions</h3>
            {result?.improvementSuggestions?.length ? (
              <ul className="bullet-list">
                {result.improvementSuggestions.map((item) => (
                  <li key={item}>{item}</li>
                ))}
              </ul>
            ) : (
              <p className="placeholder-text">Suggestions will appear here.</p>
            )}
          </article>
        </section>
      </div>
    </div>
  );
}

export default QualityPage;
