// Real parser check: mermaid.parse() on every fenced ```mermaid block.
import { JSDOM } from 'jsdom';
const dom = new JSDOM('<!doctype html><html><body></body></html>', { pretendToBeVisual: true });
global.window = dom.window; global.document = dom.window.document;
global.navigator = dom.window.navigator; global.Element = dom.window.Element;
global.HTMLElement = dom.window.HTMLElement; global.SVGElement = dom.window.SVGElement;
global.Node = dom.window.Node; global.DOMPurify = undefined;
const { default: mermaid } = await import('mermaid');
mermaid.initialize({ startOnLoad: false });
const fs = await import('node:fs');
const path = await import('node:path');
const glob = (dir) => fs.readdirSync(dir).filter(f => f.endsWith('.md')).map(f => path.join(dir, f));
const files = ['README.md', 'CHANGELOG.md', ...glob('docs')].filter(f => fs.existsSync(f));
let total = 0, ok = 0, fail = 0;
for (const f of files.sort()) {
  const lines = fs.readFileSync(f, 'utf8').split('\n');
  let inBlock = false, buf = [], start = 0;
  lines.forEach((line, i) => {
    const t = line.trim();
    if (!inBlock && t === '```mermaid') { inBlock = true; buf = []; start = i + 1; return; }
    if (inBlock && t === '```') {
      inBlock = false; total++;
      const body = buf.join('\n');
      try {
        mermaid.parse(body);
        ok++; console.log(`PASS ${f}:${start} (${body.split('\n')[0].trim().slice(0, 46)})`);
      } catch (e) {
        fail++; console.log(`FAIL ${f}:${start} :: ${String(e.message || e).split('\n')[0].slice(0, 200)}`);
      }
      return;
    }
    if (inBlock) buf.push(line);
  });
  if (inBlock) console.log(`UNCLOSED fence starting near ${f}:${start}`);
}
console.log(`\nSUMMARY parsed=${total} pass=${ok} fail=${fail}`);
process.exit(fail === 0 ? 0 : 1);
