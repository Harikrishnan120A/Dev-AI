import { useState } from "react";
import { generateCode } from "../api/devmindApi";
import { extractErrorMessage } from "../api/httpClient";
import AsyncState from "../components/AsyncState";
import ResultViewer from "../components/ResultViewer";

function CodeGenerationPage() {
  const [form, setForm] = useState({
    problemDescription: "",
    language: "java",
    style: "clean and beginner-friendly"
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
      const response = await generateCode(form);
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
        <h2>Code Generation</h2>
        <p>Provide a problem statement and DevMind will generate implementation-ready code.</p>
      </header>

      <div className="content-grid two-col">
        <form className="form-card" onSubmit={handleSubmit}>
          <label>
            Problem Description
            <textarea
              name="problemDescription"
              value={form.problemDescription}
              onChange={handleChange}
              rows={8}
              placeholder="Example: Build a queue using two stacks with enqueue and dequeue operations"
              required
            />
          </label>

          <label>
            Language
            <select name="language" value={form.language} onChange={handleChange}>
              <option value="java">Java</option>
              <option value="python">Python</option>
              <option value="javascript">JavaScript</option>
            </select>
          </label>

          <label>
            Style
            <input
              name="style"
              value={form.style}
              onChange={handleChange}
              placeholder="clean and beginner-friendly"
            />
          </label>

          <button type="submit" disabled={loading}>
            {loading ? "Generating..." : "Generate Code"}
          </button>

          <AsyncState loading={loading} error={error} />
        </form>

        <section className="stack-panel">
          <article className="result-card">
            <h3>Generated Code</h3>
            {result?.generatedCode ? (
              <pre>{result.generatedCode}</pre>
            ) : (
              <p className="placeholder-text">Generated source code will appear here.</p>
            )}
          </article>

          <ResultViewer
            title="Design Notes"
            data={result?.designNotes}
            emptyText="Code generation notes will appear after execution."
          />
        </section>
      </div>
    </div>
  );
}

export default CodeGenerationPage;
