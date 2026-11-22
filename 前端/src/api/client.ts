let authToken = window.localStorage.getItem('fuchuang-auth-token') ?? '';

export class ApiError extends Error {
  status: number;

  constructor(status: number, message: string) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

export function getAuthToken() {
  return authToken;
}

export function setAuthToken(token: string) {
  authToken = token;
  if (token) {
    window.localStorage.setItem('fuchuang-auth-token', token);
  } else {
    window.localStorage.removeItem('fuchuang-auth-token');
  }
}

async function readResponseBody(response: Response) {
  const contentType = response.headers.get('content-type') ?? '';
  if (contentType.includes('application/json')) {
    return response.json();
  }
  return response.text();
}

export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  const hasFormDataBody = init.body instanceof FormData;

  if (!hasFormDataBody && init.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  if (authToken && !headers.has('Authorization')) {
    headers.set('Authorization', `Bearer ${authToken}`);
  }

  const response = await fetch(path, {
    ...init,
    headers,
  });

  if (response.status === 204) {
    return undefined as T;
  }

  const body = await readResponseBody(response);

  if (!response.ok) {
    const message =
      typeof body === 'object' && body && 'message' in body
        ? String((body as { message?: unknown }).message)
        : typeof body === 'string' && body
          ? body
          : `请求失败，状态码 ${response.status}`;
    throw new ApiError(response.status, message);
  }

  return body as T;
}

export function jsonBody(value: unknown) {
  return JSON.stringify(value);
}
