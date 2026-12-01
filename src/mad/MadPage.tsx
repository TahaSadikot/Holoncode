import { useCallback, useEffect, useMemo, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import {
  ArrowLeft,
  ArrowRight,
  Check,
  ChevronDown,
  ChevronRight,
  Copy,
  Menu,
  Moon,
  Search,
  Sun,
  X,
} from "lucide-react";
import "./mad.css";
import { highlightLines } from "./highlight";
import {
  MAD_GROUPS,
  SOURCES,
  fileName,
  groupFiles,
  languageOf,
  type MadGroup,
} from "./manifest";

type Theme = "light" | "dark";

/** Hash format: #<groupId>/<path relative to src/mad/code> */
function parseHash(hash: string): { groupId: string; path: string | null } {
  let raw = hash.replace(/^#/, "");
  try {
    raw = decodeURIComponent(raw);
  } catch {
    /* keep raw */
  }
  const i = raw.indexOf("/");
  if (i < 0) return { groupId: raw, path: null };
  return { groupId: raw.slice(0, i), path: raw.slice(i + 1) };
}

function buildHash(groupId: string, path: string): string {
  return `#${groupId}/${path}`;
}

function commentHeader(path: string): string {
  if (path.endsWith(".xml")) return `<!-- ===== ${path} ===== -->`;
  if (path.endsWith(".toml")) return `# ===== ${path} =====`;
  return `// ===== ${path} =====`;
}

async function copyText(text: string): Promise<boolean> {
  try {
    await navigator.clipboard.writeText(text);
    return true;
  } catch {
    const ta = document.createElement("textarea");
    ta.value = text;
    ta.style.position = "fixed";
    ta.style.opacity = "0";
    document.body.appendChild(ta);
    ta.select();
    let ok = false;
    try {
      ok = document.execCommand("copy");
    } catch {
      ok = false;
    }
    document.body.removeChild(ta);
    return ok;
  }
}

const ALL_PATHS = Array.from(new Set(MAD_GROUPS.flatMap(groupFiles)));
const LOWER_SOURCES: Record<string, string> = Object.fromEntries(
  ALL_PATHS.map((p) => [p, (SOURCES[p] ?? "").toLowerCase()]),
);

function groupOfPath(path: string): MadGroup {
  return MAD_GROUPS.find((g) => groupFiles(g).includes(path)) ?? MAD_GROUPS[0];
}

export default function MadPage() {
  const location = useLocation();
  const navigate = useNavigate();

  const [theme, setTheme] = useState<Theme>(() => {
    const saved = typeof localStorage !== "undefined" ? localStorage.getItem("mad-theme") : null;
    if (saved === "light" || saved === "dark") return saved;
    return window.matchMedia?.("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  });
  const [query, setQuery] = useState("");
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [openGroups, setOpenGroups] = useState<Record<string, boolean>>({});
  const [copied, setCopied] = useState<string | null>(null);

  // Resolve the current group and file from the URL hash.
  const parsed = parseHash(location.hash);
  const group = MAD_GROUPS.find((g) => g.id === parsed.groupId) ?? MAD_GROUPS[0];
  const files = useMemo(() => groupFiles(group), [group]);
  const path = parsed.path && files.includes(parsed.path) ? parsed.path : files[0];
  const index = files.indexOf(path);
  const source = SOURCES[path] ?? "";

  const lines = useMemo(() => highlightLines(source, languageOf(path)), [source, path]);

  const q = query.trim().toLowerCase();
  const searching = q.length >= 2;

  // Standalone page: title, noindex and hide the chat widget.
  useEffect(() => {
    const previousTitle = document.title;
    document.title = "Mobile Application Development Lab: Source Code | Holoncode";
    const meta = document.createElement("meta");
    meta.name = "robots";
    meta.content = "noindex, nofollow";
    document.head.appendChild(meta);
    const crisp = (window as unknown as { $crisp?: unknown[] }).$crisp;
    crisp?.push(["do", "chat:hide"]);
    return () => {
      document.title = previousTitle;
      meta.remove();
      crisp?.push(["do", "chat:show"]);
    };
  }, []);

  useEffect(() => {
    localStorage.setItem("mad-theme", theme);
  }, [theme]);

  // Keep the active practical expanded in the sidebar.
  useEffect(() => {
    setOpenGroups((prev) => (prev[group.id] ? prev : { ...prev, [group.id]: true }));
  }, [group.id]);

  const hitLines = useMemo(() => {
    if (!searching) return new Set<number>();
    const set = new Set<number>();
    source
      .replace(/\r\n/g, "\n")
      .split("\n")
      .forEach((l, i) => {
        if (l.toLowerCase().includes(q)) set.add(i + 1);
      });
    return set;
  }, [source, q, searching]);

  // Scroll to the first search hit, or to the top when opening a file.
  useEffect(() => {
    let first = Infinity;
    if (searching) {
      hitLines.forEach((n: number) => {
        if (n < first) first = n;
      });
    }
    if (Number.isFinite(first)) {
      document.getElementById(`mad-L${first}`)?.scrollIntoView({ block: "center" });
    } else {
      window.scrollTo(0, 0);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [path, group.id]);

  const openFile = useCallback(
    (groupId: string, filePath: string) => {
      navigate({ hash: buildHash(groupId, filePath) });
      setDrawerOpen(false);
    },
    [navigate],
  );

  const flash = async (key: string, text: string) => {
    if (await copyText(text)) {
      setCopied(key);
      window.setTimeout(() => setCopied((c) => (c === key ? null : c)), 1600);
    }
  };

  const copyAllText = () =>
    files.map((f) => `${commentHeader(f)}\n${(SOURCES[f] ?? "").replace(/\r\n/g, "\n")}`).join("\n\n");

  const results = useMemo(() => {
    if (!searching) return [];
    return ALL_PATHS.filter((p) => p.toLowerCase().includes(q) || LOWER_SOURCES[p].includes(q)).map((p) => {
      const text = SOURCES[p].replace(/\r\n/g, "\n").split("\n");
      const matchIdx = text.findIndex((l) => l.toLowerCase().includes(q));
      return {
        path: p,
        count: LOWER_SOURCES[p].split(q).length - 1,
        snippet: matchIdx >= 0 ? text[matchIdx].trim().slice(0, 90) : "",
        line: matchIdx + 1,
      };
    });
  }, [q, searching]);

  const prev = index > 0 ? files[index - 1] : null;
  const next = index < files.length - 1 ? files[index + 1] : null;

  return (
    <div className="mad-root" data-theme={theme}>
      {/* Top bar */}
      <header
        className="sticky top-0 z-30 flex h-14 items-center gap-3 px-4"
        style={{ background: "var(--mad-panel)", borderBottom: "1px solid var(--mad-border)" }}
      >
        <button
          className="mad-btn lg:hidden"
          aria-label="Open file list"
          onClick={() => setDrawerOpen(true)}
        >
          <Menu size={16} />
        </button>
        <div className="min-w-0">
          <h1 className="truncate text-sm sm:text-base">Mobile Application Development Lab</h1>
          <p className="truncate text-xs" style={{ color: "var(--mad-muted)" }}>
            Kotlin + Jetpack Compose + Room: all practicals, file by file
          </p>
        </div>
        <div className="ml-auto flex items-center gap-2">
          <button
            className="mad-btn"
            aria-label="Toggle light or dark code theme"
            onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
          >
            {theme === "dark" ? <Sun size={15} /> : <Moon size={15} />}
          </button>
          <Link to="/" className="mad-btn hidden sm:inline-flex">
            holoncode.in
          </Link>
        </div>
      </header>

      <div className="flex">
        {/* Drawer overlay (mobile) */}
        {drawerOpen && (
          <div
            className="fixed inset-0 z-30 bg-black/40 lg:hidden"
            onClick={() => setDrawerOpen(false)}
            aria-hidden="true"
          />
        )}

        {/* Sidebar */}
        <aside
          className={`mad-sidebar fixed bottom-0 left-0 top-14 z-40 w-80 max-w-[88vw] overflow-y-auto p-3 transition-transform lg:sticky lg:z-10 lg:h-[calc(100vh-3.5rem)] lg:max-w-none lg:translate-x-0 lg:shrink-0 ${
            drawerOpen ? "translate-x-0" : "-translate-x-full"
          }`}
        >
          <div className="mb-3 flex items-center gap-2">
            <div className="relative flex-1">
              <Search
                size={14}
                className="pointer-events-none absolute left-2.5 top-1/2 -translate-y-1/2"
                style={{ color: "var(--mad-muted)" }}
              />
              <input
                className="mad-search"
                style={{ paddingLeft: 30 }}
                placeholder="Search files or code"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                aria-label="Search files or code"
              />
            </div>
            <button
              className="mad-btn lg:hidden"
              aria-label="Close file list"
              onClick={() => setDrawerOpen(false)}
            >
              <X size={15} />
            </button>
          </div>

          {searching ? (
            <div>
              <p className="mb-2 px-1 text-xs" style={{ color: "var(--mad-muted)" }}>
                {results.length} file{results.length === 1 ? "" : "s"} match "{query.trim()}"
              </p>
              {results.map((r) => (
                <button
                  key={r.path}
                  className="mad-result"
                  onClick={() => openFile(groupOfPath(r.path).id, r.path)}
                >
                  <span className="block text-[12.5px] font-bold">{fileName(r.path)}</span>
                  <span className="mad-mono block truncate text-[11px]" style={{ color: "var(--mad-muted)" }}>
                    {r.snippet ? `${r.line}: ${r.snippet}` : r.path}
                  </span>
                  <span className="block text-[11px]" style={{ color: "var(--mad-accent)" }}>
                    {groupOfPath(r.path).title}
                    {r.count > 0 ? ` · ${r.count} match${r.count === 1 ? "" : "es"}` : ""}
                  </span>
                </button>
              ))}
            </div>
          ) : (
            MAD_GROUPS.map((g) => {
              const open = !!openGroups[g.id];
              return (
                <div key={g.id} className="mb-1">
                  <button
                    className="mad-group-btn"
                    data-active={g.id === group.id}
                    onClick={() => setOpenGroups((prevState) => ({ ...prevState, [g.id]: !open }))}
                    aria-expanded={open}
                  >
                    <span>
                      {g.title}
                      <span className="mad-week">{g.week}</span>
                    </span>
                    {open ? <ChevronDown size={14} /> : <ChevronRight size={14} />}
                  </button>
                  {open &&
                    g.sections.map((s) => (
                      <div key={s.title}>
                        <p className="mad-section-title">{s.title}</p>
                        {s.files.map((f) => (
                          <button
                            key={f}
                            className="mad-file-btn"
                            title={f}
                            data-active={g.id === group.id && f === path}
                            onClick={() => openFile(g.id, f)}
                          >
                            {fileName(f)}
                          </button>
                        ))}
                      </div>
                    ))}
                </div>
              );
            })
          )}
        </aside>

        {/* Main content */}
        <main className="min-w-0 flex-1 p-3 sm:p-5 lg:p-6">
          <section className="mad-card mb-4 p-4">
            <div className="flex flex-wrap items-start justify-between gap-3">
              <div className="min-w-0">
                <p className="text-xs font-bold uppercase" style={{ color: "var(--mad-accent)" }}>
                  {group.week}
                </p>
                <h2 className="text-lg sm:text-xl">{group.title}</h2>
                <p className="mt-1 max-w-3xl text-sm" style={{ color: "var(--mad-muted)" }}>
                  {group.description}
                </p>
              </div>
              <button
                className="mad-btn"
                onClick={() => flash("all", copyAllText())}
                title="Copy every file of this practical, each preceded by its path"
              >
                {copied === "all" ? <Check size={14} /> : <Copy size={14} />}
                {copied === "all" ? "Copied" : `Copy all ${files.length} files`}
              </button>
            </div>
          </section>

          <section className="mad-card overflow-hidden">
            <div
              className="flex flex-wrap items-center gap-2 px-4 py-3"
              style={{ borderBottom: "1px solid var(--mad-border)" }}
            >
              <div className="min-w-0 flex-1">
                <h3 className="truncate text-sm sm:text-base">{fileName(path)}</h3>
                <p className="mad-mono truncate text-[11px]" style={{ color: "var(--mad-muted)" }} title={path}>
                  {path} · {lines.length} lines · file {index + 1} of {files.length}
                </p>
              </div>
              <button
                className="mad-btn"
                disabled={!prev}
                onClick={() => prev && openFile(group.id, prev)}
                aria-label="Previous file"
              >
                <ArrowLeft size={14} />
                <span className="hidden sm:inline">Prev</span>
              </button>
              <button
                className="mad-btn"
                disabled={!next}
                onClick={() => next && openFile(group.id, next)}
                aria-label="Next file"
              >
                <span className="hidden sm:inline">Next</span>
                <ArrowRight size={14} />
              </button>
              <button
                className="mad-btn mad-btn-primary"
                onClick={() => flash("file", source.replace(/\r\n/g, "\n"))}
              >
                {copied === "file" ? <Check size={14} /> : <Copy size={14} />}
                {copied === "file" ? "Copied" : "Copy file"}
              </button>
            </div>

            <pre className="mad-code m-0" tabIndex={0}>
              {lines.map((html, i) => (
                <div key={i} id={`mad-L${i + 1}`} className="mad-line" data-hit={hitLines.has(i + 1)}>
                  <span className="mad-ln">{i + 1}</span>
                  <span className="mad-lc" dangerouslySetInnerHTML={{ __html: html || " " }} />
                </div>
              ))}
            </pre>
          </section>

          <p className="mt-4 text-center text-xs" style={{ color: "var(--mad-muted)" }}>
            Share a single file by copying the page URL: it opens exactly this file.
          </p>
        </main>
      </div>
    </div>
  );
}
