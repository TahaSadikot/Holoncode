/**
 * Tiny dependency-free syntax highlighter for Kotlin, XML and TOML.
 * Returns one HTML string per source line (text is escaped, tokens wrapped in <span class="tk-...">).
 */

type Lang = "kotlin" | "xml" | "toml";
interface Rule {
  cls: string;
  re: string; // must not contain capturing groups
}

const KOTLIN_KEYWORDS = [
  "package", "import", "class", "interface", "object", "data", "sealed", "enum", "fun", "val", "var",
  "if", "else", "when", "for", "while", "do", "return", "break", "continue", "in", "is", "as", "try",
  "catch", "finally", "throw", "null", "true", "false", "this", "super", "override", "private",
  "public", "protected", "internal", "abstract", "open", "final", "companion", "init", "constructor",
  "suspend", "inline", "lateinit", "by", "get", "set", "typealias", "vararg", "out", "where",
  "annotation", "const", "operator", "infix", "reified", "crossinline", "noinline", "tailrec",
].join("|");

const RULES: Record<Lang, Rule[]> = {
  kotlin: [
    { cls: "comment", re: "/\\*[\\s\\S]*?\\*/|//[^\\n]*" },
    { cls: "string", re: '"""[\\s\\S]*?"""|"(?:\\\\.|[^"\\\\\\n])*"|\'(?:\\\\.|[^\'\\\\\\n])+\'' },
    { cls: "annotation", re: "@[A-Za-z_]\\w*" },
    { cls: "number", re: "\\b0[xX][0-9A-Fa-f_]+[uUL]*\\b|\\b\\d[\\d_]*(?:\\.\\d+)?(?:[eE][+-]?\\d+)?[fFLdD]?\\b" },
    // Not after a dot, so `.data.local` in imports and `.get(...)` calls are not treated as keywords.
    { cls: "keyword", re: `(?<![.\\w])(?:${KOTLIN_KEYWORDS})\\b` },
    { cls: "type", re: "\\b[A-Z][A-Za-z0-9_]*\\b" },
    { cls: "fn", re: "\\b[a-z_][A-Za-z0-9_]*(?=\\s*[({<])" },
  ],
  xml: [
    { cls: "comment", re: "<!--[\\s\\S]*?-->" },
    { cls: "string", re: '"[^"]*"|\'[^\']*\'' },
    { cls: "tag", re: "<\\/?[\\w:.-]+|\\?>|<\\?xml|\\/?>" },
    { cls: "attr", re: "[\\w:.-]+(?=\\s*=)" },
  ],
  toml: [
    { cls: "comment", re: "#[^\\n]*" },
    { cls: "string", re: '"(?:\\\\.|[^"\\\\\\n])*"|\'[^\'\\n]*\'' },
    { cls: "tag", re: "^\\[[^\\]\\n]*\\]" },
    { cls: "attr", re: "^[\\w.-]+(?=\\s*=)" },
    { cls: "keyword", re: "\\b(?:true|false)\\b" },
    { cls: "number", re: "\\b\\d[\\d_.]*\\b" },
  ],
};

const compiled: Partial<Record<Lang, RegExp>> = {};

function regexFor(lang: Lang): RegExp {
  let re = compiled[lang];
  if (!re) {
    re = new RegExp(RULES[lang].map((r) => `(${r.re})`).join("|"), "gm");
    compiled[lang] = re;
  }
  return re;
}

function esc(text: string): string {
  return text.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
}

function emit(lines: string[], cls: string, text: string) {
  const parts = text.split("\n");
  parts.forEach((part, i) => {
    if (i > 0) lines.push("");
    if (part === "") return;
    const html = esc(part);
    lines[lines.length - 1] += cls ? `<span class="tk-${cls}">${html}</span>` : html;
  });
}

export function highlightLines(code: string, lang: Lang): string[] {
  const text = code.replace(/\r\n/g, "\n").replace(/\n$/, "");
  const rules = RULES[lang];
  const re = new RegExp(regexFor(lang).source, "gm");
  const lines: string[] = [""];
  let last = 0;
  let m: RegExpExecArray | null;

  while ((m = re.exec(text)) !== null) {
    if (m[0] === "") {
      re.lastIndex++;
      continue;
    }
    if (m.index > last) emit(lines, "", text.slice(last, m.index));
    const group = rules.findIndex((_, i) => m![i + 1] !== undefined);
    emit(lines, rules[group].cls, m[0]);
    last = m.index + m[0].length;
  }
  if (last < text.length) emit(lines, "", text.slice(last));
  return lines;
}
