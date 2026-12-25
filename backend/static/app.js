const $ = id => document.getElementById(id);

async function post(url, data) {
  const res = await fetch(url, {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(data)});
  const body = await res.json();
  if (!res.ok) throw new Error(body.error);
  return body;
}

$('checkBtn').onclick = async () => {
  try {
    const r = await post('/api/check', {message: $('msg').value});
    $('result').textContent = `${r.risk} risk. ${r.reasons.join(', ') || 'No common warning signs found, but stay careful.'}`;
  } catch (e) { $('result').textContent = e.message; }
};

$('form').onsubmit = async e => {
  e.preventDefault();
  try {
    const r = await post('/api/report', Object.fromEntries(new FormData(e.target)));
    $('saved').textContent = `Record saved with ID ${r.id}.`;
    e.target.reset();
  } catch (err) { $('saved').textContent = err.message; }
};
