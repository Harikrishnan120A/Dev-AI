import { useState } from "react";
import { generateTestCases } from "../api/devmindApi";
import { extractErrorMessage } from "../api/httpClient";
import AsyncState from "../components/AsyncState";
import ResultViewer from "../components/ResultViewer";

function TestCasesPage() {
  const [form, setForm] = useState({
    problemDescription: "Validate if a string is a palindrome",
    methodSignature: "boolean isPalindrome(String input)",
    expectedOutputFormat: "boolean"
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
      const response = await generateTestCases(form);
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
        <h2>Test Case Generator</h2>
        <p>Generate unit tests, edge cases, and sample outputs from a problem statement.</p>
      </header>

      <div className="content-grid two-col">
        <form className="form-card" onSubmit={handleSubmit}>
          <label>
            Problem Description
            <textarea
              name="problemDescription"
              value={form.problemDescription}
              onChange={handleChange}
              rows={7}
              required
            />
          </label>

          <label>
            Method Signature
            <input
              name="methodSignature"
              value={form.methodSignature}
              onChange={handleChange}
            />
          </label>

          <label>
            Expected Output Format
            <input
              name="expectedOutputFormat"
              value={form.expectedOutputFormat}
              onChange={handleChange}
            />
          </label>

          <button type="submit" disabled={loading}>
            {loading ? "Generating..." : "Generate Test Cases"}
          </button>

          <AsyncState loading={loading} error={error} />
        </form>

        <section className="stack-panel">
          <ResultViewer
            title="Unit Tests"
            data={result?.unitTests}
            emptyText="Unit tests appear here."
          />
          <ResultViewer
            title="Edge Cases"
            data={result?.edgeCases}
            emptyText="Edge cases appear here."
          />
          <ResultViewer
            title="Sample Outputs"
            data={result?.sampleOutputs}
            emptyText="Sample outputs appear here."
          />
        </section>
      </div>
    </div>
  );
}

export default TestCasesPage;
