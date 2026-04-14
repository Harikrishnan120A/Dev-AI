function AsyncState({ loading, error }) {
  if (loading) {
    return <p className="status-chip status-loading">Processing request...</p>;
  }

  if (error) {
    return <p className="status-chip status-error">{error}</p>;
  }

  return null;
}

export default AsyncState;
