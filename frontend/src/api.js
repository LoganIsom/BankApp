const BASE = (import.meta.env.VITE_API_URL ?? '') + '/api';

async function request(method, path, body) {
  const options = { method, headers: { 'Content-Type': 'application/json' } };
  if (body) options.body = JSON.stringify(body);
  const res = await fetch(BASE + path, options);
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: res.statusText }));
    throw new Error(err.message || JSON.stringify(err.messages) || 'Request failed');
  }
  // Read as text first — some endpoints return 200/204 with no body
  const text = await res.text();
  return text ? JSON.parse(text) : null;
}

export const api = {
  getCustomers:        ()           => request('GET',    '/customers'),
  getCustomer:         (id)         => request('GET',    `/customers/${id}`),
  searchCustomers:     (name)       => request('GET',    `/customers/search?name=${encodeURIComponent(name)}`),
  getPremiumCustomers: ()           => request('GET',    '/customers/premium'),
  createCustomer:      (data)       => request('POST',   '/customers', data),
  updateCustomer:      (id, data)   => request('PUT',    `/customers/${id}`, data),
  deleteCustomer:      (id)         => request('DELETE', `/customers/${id}`),

  getAccounts:   ()         => request('GET',    '/accounts'),
  getAccount:    (id)       => request('GET',    `/accounts/${id}`),
  createAccount: (data)     => request('POST',   '/accounts', data),
  deleteAccount: (id)       => request('DELETE', `/accounts/${id}`),

  deposit:  (id, amount)                       => request('POST', `/accounts/${id}/deposit`,  { amount }),
  withdraw: (id, amount)                       => request('POST', `/accounts/${id}/withdraw`, { amount }),
  transfer: (fromId, targetAccountId, amount)  => request('POST', `/accounts/${fromId}/transfer`, { targetAccountId, amount }),
};

export const fmt = (amount) =>
  new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(amount);
