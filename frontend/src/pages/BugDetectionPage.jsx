import { useState } from "react";
import { analyzeBugs } from "../api/devmindApi";
import { extractErrorMessage } from "../api/httpClient";
import AsyncState from "../components/AsyncState";
import ResultViewer from "../components/ResultViewer";

function BugDetectionPage() {
  const [form, setForm] = useState({
    language: "java",
    code: "public class Demo {\n  public static void main(String[] args) {\n    while(true) {\n      System.out.println(\"loop\");\n    }\n  }\n"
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
      const response = await analyzeBugs(form);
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
        <h2>Bug Detection</h2>
        <p>Analyze source code and review detected issues with corrected output suggestions.</p>
      </header>

      <div className="content-grid two-col">
        <form className="form-card" onSubmit={handleSubmit}>
          <label>
            Language
            <select name="language" value={form.language} onChange={handleChange}>
              <option value="java">Java</option>
              <option value="python">Python</option>
              <option value="javascript">JavaScript</option>
            </select>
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
            {loading ? "Analyzing..." : "Analyze Bugs"}
          </button>

          <AsyncState loading={loading} error={error} />
        </form>

        <section className="stack-panel">
          <ResultViewer
            title="Detected Issues"
            data={result?.issues}
            emptyText="Issue list will appear after analysis."
          />

          <article className="result-card">
            <h3>Corrected Code</h3>
            {result?.correctedCode ? (
              <pre>{result.correctedCode}</pre>
            ) : (
              <p className="placeholder-text">Corrected code suggestions will appear here.</p>
            )}
          </article>
        </section>
      </div>
    </div>
  );
}

export default BugDetectionPage;
