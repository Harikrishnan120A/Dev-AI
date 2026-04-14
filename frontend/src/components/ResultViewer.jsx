function ResultViewer({ title, data, emptyText = "Run an action to see results." }) {
  return (
    <section className="result-card">
      <h3>{title}</h3>
      {data ? (
        <pre>{JSON.stringify(data, null, 2)}</pre>
      ) : (
        <p className="placeholder-text">{emptyText}</p>
      )}
    </section>
  );
}

export default ResultViewer;