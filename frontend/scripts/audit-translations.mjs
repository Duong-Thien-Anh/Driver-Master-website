import { readFileSync, readdirSync } from "node:fs";
import { join, relative } from "node:path";
import { fileURLToPath } from "node:url";
import ts from "typescript";

const root = fileURLToPath(new URL("../", import.meta.url));
const catalog = readFileSync(join(root, "shared/i18n/translations.ts"), "utf8");
const keys = [...catalog.matchAll(/^  "((?:[^"\\]|\\.)+)":/gm)].map((match) => match[1]).sort((a, b) => b.length - a.length);
const ignored = new Set([
  "Ngô Trung Vĩnh Thọ", "NGÔ TRUNG", "VĨNH THỌ", "Vũng Tàu", "Bà Rịa", "Phước Thắng", "Rạch Dừa",
  "1772V đường Võ Nguyên Giáp, Phước Thắng, TP Vũng Tàu", "LK10 Hàng Điều 1, Khu Khang Linh, Rạch Dừa, TP Vũng Tàu",
  "Trung tâm Đào tạo và Sát hạch lái xe tỉnh Bà Rịa – Vũng Tàu  là đơn vị trực thuộc Công ty Cổ phần Đạt Phúc",
  "B-STĐ", "đ", "×",
]);
const missing = [];

function files(directory) {
  return readdirSync(directory, { withFileTypes: true }).flatMap((entry) => {
    const path = join(directory, entry.name);
    return entry.isDirectory() ? files(path) : /\.(tsx|ts)$/.test(path) ? [path] : [];
  });
}

function check(value, path) {
  const text = value.replaceAll("&amp;", "&").trim();
  let remainder = text;
  for (const phrase of [...keys, ...ignored].sort((a, b) => b.length - a.length)) remainder = remainder.replaceAll(phrase, "");
  if (/[À-ỹ]/u.test(remainder)) missing.push(`${relative(root, path)}: ${remainder.slice(0, 120)}`);
}

for (const path of [...files(join(root, "app")), ...files(join(root, "features")), ...files(join(root, "shared/components")), join(root, "shared/seo.ts")]) {
  const source = ts.createSourceFile(path, readFileSync(path, "utf8"), ts.ScriptTarget.Latest, true, path.endsWith(".tsx") ? ts.ScriptKind.TSX : ts.ScriptKind.TS);
  function visit(node) {
    if (ts.isJsxText(node) || ts.isStringLiteral(node) || ts.isNoSubstitutionTemplateLiteral(node)) check(node.text, path);
    if (ts.isTemplateHead(node) || ts.isTemplateMiddle(node) || ts.isTemplateTail(node)) check(node.text, path);
    ts.forEachChild(node, visit);
  }
  visit(source);
}

console.log(missing.join("\n") || "All Vietnamese text fragments are represented in the translation catalog.");
process.exitCode = missing.length ? 1 : 0;
