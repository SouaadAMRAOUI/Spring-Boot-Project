// Client de l'API Spring Boot (proxy Vite : /api -> http://localhost:8080)
async function call(method, url, body) {
  const r = await fetch('/api' + url, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body ? JSON.stringify(body) : undefined,
  });
  if (r.status === 204) return null;
  const d = await r.json().catch(() => null);
  if (!r.ok) {
    const fields = d?.errors && Object.entries(d.errors).map(([k, v]) => `${k} : ${v}`).join(', ');
    throw new Error(d?.message || fields || `Erreur ${r.status}`);
  }
  return d;
}

const bl = (id) => `/product-backlogs/${id}`;

export const api = {
  projets: () => call('GET', '/projets'),
  addProjet: (b) => call('POST', '/projets', b),

  backlogs: () => call('GET', '/product-backlogs'),
  addBacklog: (b) => call('POST', '/product-backlogs', b),
  updBacklog: (id, b) => call('PUT', bl(id), b),
  delBacklog: (id) => call('DELETE', bl(id)),

  epics: (b) => call('GET', `${bl(b)}/epics`),
  addEpic: (b, d) => call('POST', `${bl(b)}/epics`, d),
  updEpic: (b, id, d) => call('PUT', `${bl(b)}/epics/${id}`, d),
  delEpic: (b, id) => call('DELETE', `${bl(b)}/epics/${id}`),

  stories: (b, query = '') => call('GET', `${bl(b)}/user-stories${query}`),
  addStory: (b, d) => call('POST', `${bl(b)}/user-stories`, d),
  updStory: (b, id, d) => call('PUT', `${bl(b)}/user-stories/${id}`, d),
  prioriser: (b, id, priorite) => call('PATCH', `${bl(b)}/user-stories/${id}/priorite`, { priorite }),
  delStory: (b, id) => call('DELETE', `${bl(b)}/user-stories/${id}`),
};
