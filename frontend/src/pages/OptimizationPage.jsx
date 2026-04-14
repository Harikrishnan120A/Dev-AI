import { useState } from "react";
import { optimizeCode } from "../api/devmindApi";
import { extractErrorMessage } from "../api/httpClient";
import AsyncState from "../components/AsyncState";
import ResultViewer from "../components/ResultViewer";

function OptimizationPage() {
  const [form, setForm] = useState({
    code: "public class Report {\n  String result = \"\";\n  String build(int n){\n    for(int i=0;i<n;i++){\n      result += i;\n    }\n    return result;\n  }\n}",
    goal: "Improve readability and runtime performance"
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
      const response = await optimizeCode(form);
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
        <h2>Code Optimization</h2>
        <p>Get refactoring suggestions and complexity guidance for production-quality code.</p>
      </header>

      <div className="content-grid two-col">
        <form className="form-card" onSubmit={handleSubmit}>
          <label>
            Optimization Goal
            <input
              name="goal"
              value={form.goal}
              onChange={handleChange}
              placeholder="Improve readability and runtime performance"
            />
          </label>

          <label>
            Code Input
            <textarea
              name="code"
              value={form.code}
              onChange={handleChange}
              rows={12}
              placeholder="Paste source code"
              required
            />
          </label>

          <button type="submit" disabled={loading}>
            {loading ? "Optimizing..." : "Optimize Code"}
          </button>

          <AsyncState loading={loading} error={error} />
        </form>

        <section className="stack-panel">
          <article className="result-card">
            <h3>Complexity Estimate</h3>
            {result ? (
              <div className="status-list">
                <p>
                  <strong>Before:</strong> {result.estimatedComplexityBefore}
                </p>
                <p>
                  <strong>After:</strong> {result.estimatedComplexityAfter}
                </p>
              </div>
            ) : (
              <p className="placeholder-text">Complexity impact appears here after optimization.</p>
            )}
          </article>

          <ResultViewer
            title="Optimization Suggestions"
            data={result?.suggestions}
            emptyText="Suggestions will appear after analysis."
          />

          <article className="result-card">
            <h3>Optimized Code</h3>
            {result?.optimizedCode ? (
              <pre>{result.optimizedCode}</pre>
            ) : (
              <p className="placeholder-text">Optimized code output appears here.</p>
            )}
          </article>
        </section>
      </div>
    </div>
  );
}

export default OptimizationPage;
