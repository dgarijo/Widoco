import DOMPurify from "dompurify";
import { marked } from "marked";

const mermaidURL = new URL("mermaid.min.js", document.currentScript.src);
let mermaidReady;

export function renderMarkdown() {
  for (const element of document.querySelectorAll(".markdown")) {
    const html = marked.parse(element.textContent);
    element.replaceWith(DOMPurify.sanitize(html, {
      USE_PROFILES: { html: true },
      RETURN_DOM_FRAGMENT: true
    }));
  }
}

function renderDiagrams() {
  const nodes = document.querySelectorAll("pre code.language-mermaid");
  if (!nodes.length) return;
  if (!mermaidReady) {
    mermaidReady = new Promise((resolve, reject) => {
      const script = document.createElement("script");
      script.src = mermaidURL;
      script.onload = resolve;
      script.onerror = reject;
      document.head.append(script);
    });
  }
  mermaidReady.then(() => window.mermaid.run({ nodes })).catch(console.error);
}

function scrollToHash() {
  let id = location.hash.slice(1);
  try { id = decodeURIComponent(id); } catch { /* Use the literal fragment. */ }
  if (id) document.getElementById(id)?.scrollIntoView();
}

function buildContents() {
  const toc = document.getElementById("toc");
  if (!toc) return;
  const contents = document.createElement("ul");
  const lists = [contents];
  const numbers = [0, 0, 0];
  for (const heading of document.querySelectorAll("h2.list, h3.list, h4.list")) {
    const level = Math.min(Number(heading.tagName.slice(1)) - 2, lists.length);
    lists.length = Math.min(lists.length, level + 1);
    if (!lists[level]) {
      const list = document.createElement("ul");
      (lists[level - 1].lastElementChild || lists[level - 1]).append(list);
      lists.push(list);
    }
    numbers[level]++;
    numbers.fill(0, level + 1);
    const item = document.createElement("li");
    const link = document.createElement("a");
    const label = heading.cloneNode(true);
    label.querySelectorAll("span.backlink").forEach(span => span.remove());
    link.textContent = label.textContent.trim();
    link.setAttribute("href", "#" + heading.id);
    item.append(numbers.slice(0, level + 1).join(".") + ". ", link);
    lists[level].append(item);
  }
  toc.append(contents);
}

export function finishPage() {
  renderMarkdown();
  renderDiagrams();
  buildContents();
  scrollToHash();
  if (document.readyState === "complete") {
    setTimeout(scrollToHash, 300);
  } else {
    window.addEventListener("load", () => setTimeout(scrollToHash, 300), { once: true });
  }
}
