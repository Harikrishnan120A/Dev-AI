import axios from "axios";

const httpClient = axios.create({
  baseURL: "/api/v1",
  timeout: 30000,
  headers: {
    "Content-Type": "application/json"
  }
});

export function extractErrorMessage(error) {
  if (axios.isAxiosError(error)) {
    return (
      error.response?.data?.message ||
      error.response?.data?.error ||
      error.message ||
      "Request failed"
    );
  }

  return error instanceof Error ? error.message : "Unexpected error";
}

export default httpClient;
