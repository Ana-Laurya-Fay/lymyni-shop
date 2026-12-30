// The ONE place that talks to the backend. Every page goes through apiFetch,
// so the login header and error handling are the same everywhere.

const API_URL: string = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';
const TOKEN_KEY = 'lymyni.auth';

// An error from the API, carrying the HTTP status and the server's message
export class ApiError extends Error {
  status: number;
  fieldErrors: Record<string, string>;

  constructor(status: number, message: string, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

// HTTP Basic: "username:password" encoded in Base64 (UTF-8 safe).
// Note: Base64 is NOT encryption; a real deployment needs HTTPS.
export function makeBasicToken(username: string, password: string): string {
  const bytes = new TextEncoder().encode(`${username}:${password}`);
  let binary = '';
  bytes.forEach((b) => (binary += String.fromCharCode(b)));
  return btoa(binary);
}

// Kept in sessionStorage: survives a page refresh, cleared when the tab closes
export function getAuthToken(): string | null {
  return sessionStorage.getItem(TOKEN_KEY);
}

export function setAuthToken(token: string | null): void {
  if (token) {
    sessionStorage.setItem(TOKEN_KEY, token);
  } else {
    sessionStorage.removeItem(TOKEN_KEY);
  }
}

export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers);
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  const token = getAuthToken();
  if (token) {
    headers.set('Authorization', `Basic ${token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${API_URL}${path}`, { ...options, headers });
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Is the backend running?');
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  let body: unknown = null;
  if (text) {
    try {
      body = JSON.parse(text);
    } catch {
      body = null;
    }
  }

  if (!response.ok) {
    // The backend sends ProblemDetail: { title, status, detail, errors? }
    const problem = (body ?? {}) as { detail?: string; errors?: Record<string, string> };
    throw new ApiError(
      response.status,
      problem.detail ?? `Request failed (${response.status}).`,
      problem.errors ?? {},
    );
  }
  return body as T;
}
