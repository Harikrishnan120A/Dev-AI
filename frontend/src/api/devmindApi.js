import httpClient from "./httpClient";

function unwrap(response) {
  return response?.data?.data ?? response?.data;
}

export async function getAiStatus() {
  const response = await httpClient.get("/ai/status");
  return unwrap(response);
}

export async function generateCode(payload) {
  const response = await httpClient.post("/code-generation/generate", payload);
  return unwrap(response);
}

export async function analyzeBugs(payload) {
  const response = await httpClient.post("/bug-detection/analyze", payload);
  return unwrap(response);
}

export async function optimizeCode(payload) {
  const response = await httpClient.post("/code-optimization/optimize", payload);
  return unwrap(response);
}

export async function generateTestCases(payload) {
  const response = await httpClient.post("/test-cases/generate", payload);
  return unwrap(response);
}

export async function analyzeQuality(payload) {
  const response = await httpClient.post("/code-quality/analyze", payload);
  return unwrap(response);
}

export async function createUser(payload) {
  const response = await httpClient.post("/tracker/users", payload);
  return unwrap(response);
}

export async function logActivity(payload) {
  const response = await httpClient.post("/tracker/activities", payload);
  return unwrap(response);
}

export async function saveScore(payload) {
  const response = await httpClient.post("/tracker/scores", payload);
  return unwrap(response);
}

export async function getUserSummary(userId) {
  const response = await httpClient.get(`/tracker/users/${userId}/summary`);
  return unwrap(response);
}

export async function getRecentActivities(userId, limit = 20) {
  const response = await httpClient.get(
    `/tracker/users/${userId}/activities?limit=${limit}`
  );
  return unwrap(response);
}
