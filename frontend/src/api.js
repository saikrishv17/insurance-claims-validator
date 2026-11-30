export class ApiError extends Error {
  constructor(status, body) {
    super(body?.message ?? `Request failed (${status})`);
    this.status = status;
    this.fieldErrors = body?.fieldErrors ?? {};
  }
}

async function request(path, options = {}) {
  const res = await fetch(`/api${path}`, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  const body = res.status === 204 ? null : await res.json().catch(() => null);
  if (!res.ok) throw new ApiError(res.status, body);
  return body;
}

export const api = {
  listClaims: (status) => request(status ? `/claims?status=${status}` : "/claims"),
  getClaim: (id) => request(`/claims/${id}`),
  submitClaim: (claim) => request("/claims", { method: "POST", body: JSON.stringify(claim) }),
  reviewClaim: (id, decision, note) =>
    request(`/claims/${id}/review`, { method: "POST", body: JSON.stringify({ decision, note }) }),
  listPolicies: () => request("/policies"),
  createPolicy: (policy) => request("/policies", { method: "POST", body: JSON.stringify(policy) }),
};
