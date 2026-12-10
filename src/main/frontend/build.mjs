import { build } from "esbuild";
import { readFile, readdir, writeFile } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";

process.chdir(path.dirname(fileURLToPath(import.meta.url)));
const output = "../resources/lode";
const files = [
  ["documentation.js", "documentation.min.js", "WidocoDocumentation"],
  ["diagrams.js", "mermaid.min.js", undefined]
];
const packages = new Set();

for (const [source, filename, globalName] of files) {
  const result = await build({
    entryPoints: [source],
    outfile: path.join(output, filename),
    bundle: true,
    format: "iife",
    globalName,
    minify: true,
    legalComments: "inline",
    metafile: true
  });
  for (const input of Object.keys(result.metafile.inputs)) {
    const match = input.match(/^(.*node_modules\/(?:@[^/]+\/)?[^/]+)/);
    if (match) packages.add(match[1]);
  }
  if (process.env.WIDOCO_BUNDLE_METADATA) {
    await writeFile(path.join(process.env.WIDOCO_BUNDLE_METADATA, filename + ".json"),
      JSON.stringify(result.metafile));
  }
}

const notices = [];
for (const dir of [...packages].sort()) {
  const { name, version } = JSON.parse(await readFile(path.join(dir, "package.json"), "utf8"));
  const licenseFiles = (await readdir(dir)).filter(file => /^(license|licence|notice|copyright)([.-].*)?$/i.test(file)).sort();
  for (const file of licenseFiles) {
    const text = await readFile(path.join(dir, file), "utf8");
    notices.push(name + " " + version + " (" + file + ")\n" + text.trim());
  }
}
notices.push((await readFile("prebundled-licenses.txt", "utf8")).trim());
await writeFile(path.join(output, "javascript-licenses.txt"), notices.join("\n\n") + "\n");
