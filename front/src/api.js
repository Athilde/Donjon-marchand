const apiUrl = "http://localhost:9003";
const safeMethods = ["GET", "HEAD", "OPTIONS"];

export async function apiFetch(path, options = {}) {
  const method = (options.method || "GET").toUpperCase();
  const headers = new Headers(options.headers);

  if (!safeMethods.includes(method)) {
    const csrfResponse = await fetch(`${apiUrl}/csrf`, {
      credentials: "include"
    });
    if (!csrfResponse.ok) throw new Error("Impossible de récupérer le jeton CSRF.");

    const { token, headerName } = await csrfResponse.json();
    headers.set(headerName, token);
  }

  return fetch(`${apiUrl}${path}`, {
    ...options,
    method,
    headers,
    credentials: "include"
  });
}

export async function getApiErrorMessage(response, fallback) {
  if (!response.headers.get("content-type")?.includes("application/json")) return fallback;

  const error = await response.json();
  return error.message || fallback;
}
