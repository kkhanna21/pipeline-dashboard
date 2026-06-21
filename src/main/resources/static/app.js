const API = '/api/events';

async function fetchEvents() {
  try {
    const res = await fetch(API);
    if (!res.ok) return;
    const events = await res.json();
    renderTable(events);
  } catch (e) {
    // backend probably not up yet, just wait
  }
}

async function fetchStats() {
  try {
    const res = await fetch(`${API}/stats`);
    if (!res.ok) return;
    const stats = await res.json();

    const keys = ['RECEIVED', 'PROCESSING', 'PROCESSED', 'FAILED'];
    keys.forEach(k => {
      const el = document.querySelector(`#stat-${k.toLowerCase()} .stat-num`);
      if (el) el.textContent = stats[k] ?? 0;
    });
  } catch (e) {
    // silently skip — stats endpoint might not be wired yet
  }
}

function renderTable(events) {
  const tbody = document.getElementById('events-tbody');

  if (!events.length) {
    tbody.innerHTML = '<tr><td colspan="5" class="empty">No events yet. Submit one above.</td></tr>';
    return;
  }

  tbody.innerHTML = events.map(e => `
    <tr>
      <td>${e.id}</td>
      <td>${e.source}</td>
      <td>${e.eventType}</td>
      <td><span class="badge badge-${e.status}">${e.status}</span></td>
      <td>${formatTime(e.receivedAt)}</td>
    </tr>
  `).join('');
}

function formatTime(isoString) {
  if (!isoString) return '—';
  const d = new Date(isoString);
  return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
}

document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('event-form');
  const statusEl = document.getElementById('form-status');

  form.addEventListener('submit', async (evt) => {
    evt.preventDefault();

    const body = {
      source:    document.getElementById('source').value.trim(),
      eventType: document.getElementById('eventType').value,
      payload:   document.getElementById('payload').value.trim() || '{}',
    };

    // basic payload check before sending
    try {
      JSON.parse(body.payload);
    } catch {
      statusEl.style.color = '#ef4444';
      statusEl.textContent = 'Payload must be valid JSON';
      return;
    }

    try {
      const res = await fetch(API, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      });

      if (res.ok) {
        statusEl.style.color = '#22c55e';
        statusEl.textContent = 'Event submitted ✓';
        form.reset();
        fetchEvents();
      } else {
        statusEl.style.color = '#ef4444';
        statusEl.textContent = `Error ${res.status}`;
      }
    } catch (e) {
      statusEl.style.color = '#ef4444';
      statusEl.textContent = 'Could not reach server';
    }

    setTimeout(() => { statusEl.textContent = ''; }, 3000);
  });

  // initial load + polling
  fetchEvents();
  fetchStats();
  setInterval(fetchEvents, 2500);
  setInterval(fetchStats, 2500);
});
