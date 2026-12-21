import mermaid from "mermaid";

mermaid.initialize({
  startOnLoad: false,
  securityLevel: "strict",
  layout: "dagre",
  theme: "default",
  look: "classic"
});
window.mermaid = mermaid;
