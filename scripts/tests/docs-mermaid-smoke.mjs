import {spawn} from 'node:child_process';
import {mkdtemp, rm} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';

const chrome = process.env.CHROME_PATH;
if (!chrome) throw new Error('Set CHROME_PATH to a Chromium executable.');
const base = process.argv[2] || 'http://localhost:3000';
const profile = await mkdtemp(join(tmpdir(), 'jcube-docs-'));
const browser = spawn(chrome, [
  '--headless=new', '--disable-gpu', '--no-first-run', '--no-proxy-server',
  '--remote-debugging-port=0', `--user-data-dir=${profile}`, 'about:blank',
], {stdio: ['ignore', 'ignore', 'pipe']});

const delay = ms => new Promise(resolve => setTimeout(resolve, ms));
let socket;
try {
  const endpoint = await new Promise((resolve, reject) => {
    let output = '';
    const timer = setTimeout(() => reject(new Error('Chrome startup timed out')), 15000);
    browser.on('error', reject);
    browser.stderr.on('data', chunk => {
      output += chunk;
      const match = output.match(/DevTools listening on (ws:\/\/[^/]+)/);
      if (match) { clearTimeout(timer); resolve(match[1]); }
    });
  });
  const target = await (await fetch(endpoint.replace('ws:', 'http:') + '/json/new?about:blank', {method: 'PUT'})).json();
  socket = new WebSocket(target.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => { socket.onopen = resolve; socket.onerror = reject; });
  let id = 0;
  const pending = new Map();
  const errors = [];
  socket.onmessage = ({data}) => {
    const message = JSON.parse(data);
    if (message.id) {
      const request = pending.get(message.id);
      pending.delete(message.id);
      if (message.error) request.reject(new Error(message.error.message));
      else request.resolve(message.result);
    } else if (message.method === 'Runtime.exceptionThrown') {
      errors.push(message.params.exceptionDetails.exception?.description || message.params.exceptionDetails.text);
    }
  };
  const send = (method, params = {}) => new Promise((resolve, reject) => {
    const requestId = ++id;
    const timer = setTimeout(() => {
      pending.delete(requestId);
      reject(new Error(`CDP timeout: ${method}`));
    }, 15000);
    pending.set(requestId, {
      resolve: value => { clearTimeout(timer); resolve(value); },
      reject: error => { clearTimeout(timer); reject(error); },
    });
    socket.send(JSON.stringify({id: requestId, method, params}));
  });
  const evaluate = async expression => {
    const result = await send('Runtime.evaluate', {expression, returnByValue: true});
    if (result.exceptionDetails) throw new Error(result.exceptionDetails.text);
    return result.result.value;
  };
  await send('Runtime.enable');
  await send('Page.enable');
  for (const [path, count] of [['/libraries/event/communication', 3], ['/libraries/stream', 1]]) {
    await send('Page.navigate', {url: base.replace(/\/$/, '') + path});
    let ready = false;
    for (let attempt = 0; attempt < 100; attempt++) {
      await delay(200);
      ready = await evaluate(`location.pathname.replace(/\\/$/, '').endsWith('${path}') && document.querySelectorAll('.docusaurus-mermaid-container svg').length >= ${count}`);
      if (ready || errors.length) break;
    }
    if (!ready) throw new Error(`Diagrams failed on ${path}: ${errors.join('\n')}`);
    const node = await evaluate(`(() => { const node = document.querySelector('.docusaurus-mermaid-container .node'); if (!node) return null; node.scrollIntoView(); const r = node.getBoundingClientRect(); return {x: r.x + r.width / 2, y: r.y + r.height / 2}; })()`);
    if (node) await send('Input.dispatchMouseEvent', {type: 'mouseMoved', ...node});
    await delay(500);
    if (errors.length) throw new Error(errors.join('\n'));
    console.log(`OK ${path}: ${count} diagrams`);
  }
} finally {
  socket?.close();
  browser.kill();
  await new Promise(resolve => !browser.pid || browser.exitCode !== null || browser.signalCode !== null
    ? resolve() : browser.once('exit', resolve));
  await rm(profile, {recursive: true, force: true, maxRetries: 5, retryDelay: 200});
}
