import {
  Fragment,
  useEffect,
  useMemo,
  useRef,
  useState,
  type CSSProperties,
  type MouseEvent,
  type MutableRefObject,
  type ReactNode,
} from "react";
import {
  motion,
  useAnimationFrame,
  useMotionValue,
  useReducedMotion,
  useScroll,
  useSpring,
  useTransform,
  type MotionValue,
} from "motion/react";
import {
  ArrowDown,
  ArrowUpRight,
  Check,
  Database,
  Facebook,
  FileText,
  FlaskConical,
  Github,
  Globe,
  Instagram,
  Languages,
  Linkedin,
  Mail,
  MessageCircle,
  Mic,
  Phone,
  PhoneCall,
  Search,
  Send,
  ShieldCheck,
  Workflow,
  type LucideIcon,
} from "lucide-react";
import "./taha.css";
import { BIO, EDUCATION, EXPERIENCE, PROFILE, PROJECTS, RESEARCH, type Project } from "./content";

type Size = { w: number; h: number };
type Ring = "outer" | "inner";
type GlyphDef = { label: string; Icon: LucideIcon };

// Customer channels sit on the outer ring; the engine that answers them sits on the inner ring.
const OUTER: GlyphDef[] = [
  { label: "WhatsApp", Icon: MessageCircle },
  { label: "Calls", Icon: PhoneCall },
  { label: "Instagram", Icon: Instagram },
  { label: "Facebook", Icon: Facebook },
  { label: "Email", Icon: Mail },
  { label: "Telegram", Icon: Send },
  { label: "Voice", Icon: Mic },
  { label: "Web", Icon: Globe },
];
const INNER: GlyphDef[] = [
  { label: "RAG", Icon: Search },
  { label: "Data", Icon: Database },
  { label: "Checks", Icon: ShieldCheck },
  { label: "Workflows", Icon: Workflow },
  { label: "Languages", Icon: Languages },
  { label: "Evals", Icon: FlaskConical },
];
// Scatter slots around the hero: channels take the even slots, the engine pieces sit between them.
const SLOTS = 16;
const OUTER_SLOTS = [0, 2, 4, 6, 8, 10, 12, 14];
const INNER_SLOTS = [1, 3, 5, 9, 11, 13];

const clamp = (v: number, lo = 0, hi = 1) => Math.min(hi, Math.max(lo, v));
const mix = (a: number, b: number, t: number) => a + (b - a) * t;
const ease = (t: number) => (t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2);
// Scroll range (0..1 of the pinned hero) over which the pieces travel into place.
const arrange = (v: number) => ease(clamp((v - 0.06) / 0.56));

function seedFor(i: number) {
  const r = (n: number) => {
    const x = Math.sin(i * 127.1 + n * 311.7) * 43758.5453;
    return x - Math.floor(x);
  };
  return {
    ax: 14 + r(1) * 26,
    ay: 12 + r(2) * 22,
    w1: 0.35 + r(3) * 0.45,
    w2: 0.3 + r(4) * 0.45,
    ph: r(5) * Math.PI * 2,
    rot: (r(6) - 0.5) * 44,
    jitter: (r(7) - 0.5) * 0.3,
    rad: 0.84 + r(8) * 0.18,
    scale: 0.82 + r(9) * 0.3,
  };
}
type Seed = ReturnType<typeof seedFor>;

function scatterPos(slot: number, { w, h }: Size, seed: Seed) {
  const angle = (slot / SLOTS) * Math.PI * 2 + seed.jitter - Math.PI / 2;
  const rx = w * (w < 640 ? 0.4 : 0.44);
  const ry = h * 0.41;
  return { x: w / 2 + Math.cos(angle) * rx * seed.rad, y: h / 2 + Math.sin(angle) * ry * seed.rad };
}

// The arranged diagram sits a little above centre so the caption underneath has room.
const RING_CY = 0.46;

function ringRadius({ w, h }: Size) {
  return w < 640 ? Math.min(w * 0.38, h * 0.28) : Math.min(w * 0.34, h * 0.29);
}

function ringPos(ring: Ring, idx: number, size: Size) {
  const R = ringRadius(size);
  const count = ring === "outer" ? OUTER.length : INNER.length;
  const radius = ring === "outer" ? R : R * 0.55;
  const offset = ring === "outer" ? 0 : Math.PI / count;
  const angle = -Math.PI / 2 + offset + (idx / count) * Math.PI * 2;
  return { x: size.w / 2 + Math.cos(angle) * radius, y: size.h * RING_CY + Math.sin(angle) * radius };
}

type GlyphProps = {
  def: GlyphDef;
  ring: Ring;
  idx: number;
  slot: number;
  progress: MotionValue<number>;
  size: MutableRefObject<Size>;
  still: boolean;
  labelOpacity: MotionValue<number>;
};

function Glyph({ def, ring, idx, slot, progress, size, still, labelOpacity }: GlyphProps) {
  const x = useMotionValue(-200);
  const y = useMotionValue(-200);
  const rotate = useMotionValue(0);
  const scale = useMotionValue(1);
  const opacity = useMotionValue(0);
  const seed = useMemo(() => seedFor(slot), [slot]);

  useAnimationFrame((t) => {
    const s = size.current;
    if (!s.w) return;
    const p = still ? 1 : arrange(progress.get());
    const sec = t / 1000;
    const drift = still ? 0 : 1 - p;
    const from = scatterPos(slot, s, seed);
    const to = ringPos(ring, idx, s);
    x.set(mix(from.x + Math.sin(sec * seed.w1 + seed.ph) * seed.ax * drift, to.x, p));
    y.set(mix(from.y + Math.cos(sec * seed.w2 + seed.ph) * seed.ay * drift, to.y, p));
    rotate.set(mix(seed.rot + Math.sin(sec * 0.5 + seed.ph) * 10, 0, p));
    scale.set(mix(seed.scale, 1, p));
    opacity.set(mix(0.6, 1, p));
  });

  const Icon = def.Icon;
  return (
    <motion.div className={`tp-glyph tp-glyph--${ring}`} style={{ x, y, rotate, scale, opacity }}>
      <span className="tp-glyph__tile">
        <Icon strokeWidth={1.7} />
      </span>
      <motion.span className="tp-glyph__label" style={{ opacity: labelOpacity }}>
        {def.label}
      </motion.span>
    </motion.div>
  );
}

function HeroCopy({ onWork }: { onWork: (e: MouseEvent<HTMLAnchorElement>) => void }) {
  return (
    <>
      <p className="tp-status">
        <span className="tp-status__dot" />
        {PROFILE.status}
      </p>
      <h1 className="tp-hero__title">I build AI agents that talk to customers.</h1>
      <p className="tp-hero__sub">
        On WhatsApp, Instagram, email and phone calls. They answer from real data, take payments, handle refunds, and
        check every price before they say it.
      </p>
      <div className="tp-hero__cta">
        <a className="tp-btn tp-btn--solid" href="#work" onClick={onWork}>
          See the work <ArrowDown size={16} />
        </a>
        <a className="tp-btn" href={PROFILE.resume} target="_blank" rel="noreferrer">
          Résumé <ArrowUpRight size={16} />
        </a>
      </div>
    </>
  );
}

function Hero({ onWork }: { onWork: (e: MouseEvent<HTMLAnchorElement>) => void }) {
  const reduce = useReducedMotion() ?? false;
  const sectionRef = useRef<HTMLElement>(null);
  const stageRef = useRef<HTMLDivElement>(null);
  const size = useRef<Size>({ w: 0, h: 0 });
  const [dims, setDims] = useState<Size>({ w: 0, h: 0 });

  const { scrollYProgress } = useScroll({ target: sectionRef, offset: ["start start", "end end"] });
  const smooth = useSpring(scrollYProgress, { stiffness: 140, damping: 30, mass: 0.4 });
  const done = useMotionValue(1);
  const progress = reduce ? done : smooth;

  useEffect(() => {
    const el = stageRef.current;
    if (!el) return;
    const measure = () => {
      const next = { w: el.clientWidth, h: el.clientHeight };
      size.current = next;
      setDims(next);
    };
    measure();
    const ro = new ResizeObserver(measure);
    ro.observe(el);
    return () => ro.disconnect();
  }, []);

  const copyOpacity = useTransform(progress, [0, 0.26], [1, 0]);
  const copyY = useTransform(progress, [0, 0.26], [0, -70]);
  const coreScale = useTransform(progress, [0.38, 0.66], [0.3, 1]);
  const coreOpacity = useTransform(progress, [0.38, 0.6], [0, 1]);
  const wireOpacity = useTransform(progress, [0.52, 0.74], [0, 1]);
  const labelOpacity = useTransform(progress, [0.6, 0.76], [0, 1]);
  const captionOpacity = useTransform(progress, [0.66, 0.82], [0, 1]);
  const captionY = useTransform(progress, [0.66, 0.82], [24, 0]);

  const R = ringRadius(dims);
  const cx = dims.w / 2;
  const cy = dims.h * RING_CY;

  const stage = (
    <div className="tp-stage" ref={stageRef}>
      <div className="tp-stage__glow" aria-hidden />
      {dims.w > 0 && (
        <motion.svg className="tp-wires" width={dims.w} height={dims.h} style={{ opacity: wireOpacity }} aria-hidden>
          <circle cx={cx} cy={cy} r={R} className="tp-wires__ring" />
          <circle cx={cx} cy={cy} r={R * 0.55} className="tp-wires__ring tp-wires__ring--inner" />
          {OUTER.map((_, i) => {
            const p = ringPos("outer", i, dims);
            return <line key={i} x1={p.x} y1={p.y} x2={cx} y2={cy} className="tp-wires__spoke" />;
          })}
        </motion.svg>
      )}

      <div className="tp-floaters" aria-hidden>
        {OUTER.map((def, i) => (
          <Fragment key={def.label}>
            <Glyph def={def} ring="outer" idx={i} slot={OUTER_SLOTS[i]} progress={progress} size={size} still={reduce} labelOpacity={labelOpacity} />
          </Fragment>
        ))}
        {INNER.map((def, i) => (
          <Fragment key={def.label}>
            <Glyph def={def} ring="inner" idx={i} slot={INNER_SLOTS[i]} progress={progress} size={size} still={reduce} labelOpacity={labelOpacity} />
          </Fragment>
        ))}
      </div>

      <motion.div className="tp-core" style={{ scale: coreScale, opacity: coreOpacity }} aria-hidden>
        <span className="tp-core__orbit" />
        <span className="tp-core__label">one agent</span>
      </motion.div>

      <motion.p className="tp-caption" style={{ opacity: captionOpacity, y: captionY }}>
        This is GenieJar. Every channel goes to one agent, and the agent checks its facts before it answers.
      </motion.p>

      {!reduce && (
        <motion.div className="tp-hero__copy" style={{ opacity: copyOpacity, y: copyY }}>
          <HeroCopy onWork={onWork} />
          <span className="tp-scrollhint" aria-hidden>
            Scroll
          </span>
        </motion.div>
      )}
    </div>
  );

  if (reduce) {
    return (
      <section className="tp-hero tp-hero--still" ref={sectionRef}>
        <div className="tp-hero__copy tp-hero__copy--still">
          <HeroCopy onWork={onWork} />
        </div>
        {stage}
      </section>
    );
  }

  return (
    <section className="tp-hero" ref={sectionRef}>
      <div className="tp-hero__pin">{stage}</div>
    </section>
  );
}

/* ---------- small live illustrations, one per project ---------- */

function GenieJarVisual() {
  const inputs = ["WhatsApp call", "Instagram DM", "FB comment", "Email", "Phone call"];
  const checks = ["Price", "Link", "Promise"];
  return (
    <div className="tp-vis rv" aria-hidden>
      <div className="rv__col">
        {inputs.map((c, i) => (
          <span key={c} className="rv__chip" style={{ "--i": i } as CSSProperties}>
            {c}
          </span>
        ))}
      </div>
      <div className="rv__wires">
        {inputs.map((c, i) => (
          <span key={c} className="rv__wire" style={{ "--i": i } as CSSProperties} />
        ))}
      </div>
      <div className="rv__core">
        <span className="rv__pulse" />
        <strong>GenieJar</strong>
        <small>RAG · workflows</small>
      </div>
      <div className="rv__wires rv__wires--out">
        {checks.map((c, i) => (
          <span key={c} className="rv__wire" style={{ "--i": i + 2 } as CSSProperties} />
        ))}
      </div>
      <div className="rv__col">
        {checks.map((c, i) => (
          <span key={c} className="rv__check" style={{ "--i": i } as CSSProperties}>
            <Check size={13} strokeWidth={3} /> {c} checked
          </span>
        ))}
      </div>
    </div>
  );
}

function ArenaVisual() {
  const roles = [
    { name: "Buyer", note: "AI voice" },
    { name: "Mentor", note: "live tips" },
    { name: "Evaluator", note: "rubric" },
  ];
  const words = ["Hello", "नमस्ते", "வணக்கம்", "নমস্কার", "નમસ્તે", "Hello"];
  return (
    <div className="tp-vis av" aria-hidden>
      <div className="av__roles">
        {roles.map((r, i) => (
          <span key={r.name} className="av__role" style={{ "--i": i } as CSSProperties}>
            <strong>{r.name}</strong>
            <small>{r.note}</small>
          </span>
        ))}
      </div>
      <div className="av__wave">
        {Array.from({ length: 32 }, (_, i) => (
          <span key={i} style={{ "--i": i } as CSSProperties} />
        ))}
      </div>
      <div className="av__hello">
        <span className="av__say">rep says</span>
        <span className="av__words">
          {words.map((w, i) => (
            <span key={i}>{w}</span>
          ))}
        </span>
      </div>
      <div className="av__rubric">
        {["Discovery", "Objection handling", "Next step agreed"].map((r, i) => (
          <span key={r} style={{ "--i": i } as CSSProperties}>
            <Check size={12} strokeWidth={3} /> {r}
          </span>
        ))}
      </div>
    </div>
  );
}

function TutorVisual() {
  const lines = ["2x + 3 = 11", "2x = 11 − 3 = 8", "x = 4"];
  return (
    <div className="tp-vis tv" aria-hidden>
      <div className="tv__board">
        <svg viewBox="0 0 300 170" className="tv__svg">
          {lines.map((l, i) => (
            <text key={l} x="22" y={44 + i * 46} className="tv__line" style={{ "--i": i } as CSSProperties}>
              {l}
            </text>
          ))}
          <circle cx="62" cy="132" r="26" className="tv__ring" />
        </svg>
      </div>
      <div className="tv__voice">
        <span className="tv__bars">
          {Array.from({ length: 6 }, (_, i) => (
            <i key={i} style={{ "--i": i } as CSSProperties} />
          ))}
        </span>
        “Take 3 from both sides, then divide by 2.”
      </div>
    </div>
  );
}

function ForestVisual() {
  const root = { x: 160, y: 32 };
  const mids = [
    { x: 62, y: 110, label: "Sales" },
    { x: 160, y: 110, label: "Support" },
    { x: 258, y: 110, label: "Partners" },
  ];
  const leaves = [26, 98, 140, 180, 222, 294].map((x, i) => ({ x, y: 186, parent: Math.floor(i / 2) }));
  const edge = (a: { x: number; y: number }, b: { x: number; y: number }) =>
    `M${a.x} ${a.y} C ${a.x} ${(a.y + b.y) / 2}, ${b.x} ${(a.y + b.y) / 2}, ${b.x} ${b.y}`;
  return (
    <div className="tp-vis fv" aria-hidden>
      <svg viewBox="0 0 320 220" className="fv__svg">
        {mids.map((m) => (
          <path key={m.label} d={edge(root, m)} className="fv__edge" />
        ))}
        {leaves.map((l, i) => (
          <path key={i} d={edge(mids[l.parent], l)} className="fv__edge fv__edge--thin" />
        ))}
        {mids.map((m, i) => (
          <circle key={m.label} r="4" className="fv__packet">
            <animateMotion dur={`${2.4 + i * 0.5}s`} repeatCount="indefinite" path={edge(root, m)} />
          </circle>
        ))}
        {leaves.map((l, i) => (
          <circle key={i} r="3" className="fv__packet fv__packet--small">
            <animateMotion dur={`${1.8 + (i % 3) * 0.4}s`} begin={`${i * 0.3}s`} repeatCount="indefinite" path={edge(mids[l.parent], l)} />
          </circle>
        ))}
        <circle cx={root.x} cy={root.y} r="15" className="fv__node fv__node--root" />
        {mids.map((m) => (
          <g key={m.label}>
            <circle cx={m.x} cy={m.y} r="11" className="fv__node" />
            <text x={m.x} y={m.y + 27} className="fv__label">
              {m.label}
            </text>
          </g>
        ))}
        {leaves.map((l, i) => (
          <circle key={i} cx={l.x} cy={l.y} r="6" className="fv__node fv__node--leaf" style={{ "--i": i } as CSSProperties} />
        ))}
        <text x={root.x + 24} y={root.y + 4} className="fv__label fv__label--root">
          Main room
        </text>
      </svg>
      <div className="fv__badges">
        <span>AI host calls people in</span>
        <span>AI rep attends and sends notes</span>
      </div>
    </div>
  );
}

const VISUALS: Record<Project["id"], () => ReactNode> = {
  geniejar: GenieJarVisual,
  salesarena: ArenaVisual,
  vidhyapika: TutorVisual,
  meetingforest: ForestVisual,
};

function Reveal({ children, className, delay = 0 }: { children: ReactNode; className?: string; delay?: number }) {
  const reduce = useReducedMotion();
  return (
    <motion.div
      className={className}
      initial={{ opacity: 0, y: reduce ? 0 : 28 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, margin: "-80px" }}
      transition={{ duration: 0.7, delay, ease: [0.22, 1, 0.36, 1] }}
    >
      {children}
    </motion.div>
  );
}

function ProjectLinks({ project }: { project: Project }) {
  return (
    <div className="tp-plinks">
      {project.links.map((l, i) => (
        <a key={l.href} className={i === 0 ? "tp-btn tp-btn--accent" : "tp-btn"} href={l.href} target="_blank" rel="noreferrer">
          {l.label} <ArrowUpRight size={15} />
        </a>
      ))}
    </div>
  );
}

function Steps({ project }: { project: Project }) {
  return (
    <ol className="tp-steps">
      {project.steps.map((s, i) => (
        <li key={s.title}>
          <span className="tp-steps__n">{i + 1}</span>
          <strong>{s.title}</strong>
          <span>{s.detail}</span>
        </li>
      ))}
    </ol>
  );
}

function Facts({ project }: { project: Project }) {
  return (
    <dl className="tp-facts">
      {project.facts.map((f) => (
        <div key={f.label}>
          <dt>{f.label}</dt>
          <dd>{f.value}</dd>
        </div>
      ))}
    </dl>
  );
}

function ProjectBlock({ project, n, layout }: { project: Project; n: number; layout: "feature" | "split" | "flip" }) {
  const Visual = VISUALS[project.id];
  const count = String(n).padStart(2, "0");

  if (layout === "feature") {
    return (
      <article className={`tp-project tp-project--${project.id} tp-project--feature`} id={project.id}>
        <Reveal className="tp-project__head">
          <div>
            <p className="tp-project__count">{count}</p>
            <h3 className="tp-project__name">{project.name}</h3>
            <p className="tp-project__line">{project.line}</p>
          </div>
          <ProjectLinks project={project} />
        </Reveal>
        <Reveal className="tp-project__visual tp-project__visual--wide" delay={0.08}>
          <Visual />
        </Reveal>
        <Reveal delay={0.1}>
          <Steps project={project} />
        </Reveal>
        <Reveal className="tp-project__foot" delay={0.1}>
          <p className="tp-story">{project.story}</p>
          <div>
            <Facts project={project} />
            {project.note && <p className="tp-project__note">{project.note}</p>}
          </div>
        </Reveal>
      </article>
    );
  }

  return (
    <article className={`tp-project tp-project--${project.id} tp-project--split${layout === "flip" ? " tp-project--flip" : ""}`} id={project.id}>
      <Reveal className="tp-project__visual">
        <Visual />
      </Reveal>
      <Reveal className="tp-project__body" delay={0.1}>
        <p className="tp-project__count">{count}</p>
        <h3 className="tp-project__name">{project.name}</h3>
        <p className="tp-project__line">{project.line}</p>
        <Steps project={project} />
        <p className="tp-story">{project.story}</p>
        {project.result && <p className="tp-result">{project.result}</p>}
        <Facts project={project} />
        <ProjectLinks project={project} />
      </Reveal>
    </article>
  );
}

export default function TahaPage() {
  const reduce = useReducedMotion();

  useEffect(() => {
    const prevTitle = document.title;
    const prevBg = document.body.style.backgroundColor;
    document.title = `${PROFILE.name} · AI Engineer`;
    document.body.style.backgroundColor = "#f3efe7";
    // The Holoncode site loads a Crisp chat widget; it doesn't belong on a personal portfolio.
    const crisp = (window as unknown as { $crisp?: unknown[][] }).$crisp;
    crisp?.push(["do", "chat:hide"]);
    return () => {
      document.title = prevTitle;
      document.body.style.backgroundColor = prevBg;
      crisp?.push(["do", "chat:show"]);
    };
  }, []);

  const goTo = (id: string) => (e: MouseEvent<HTMLAnchorElement>) => {
    const el = document.getElementById(id);
    if (!el) return;
    e.preventDefault();
    el.scrollIntoView({ behavior: reduce ? "auto" : "smooth", block: "start" });
  };

  const layouts = ["feature", "split", "flip", "split"] as const;

  return (
    <div className="tp">
      <header className="tp-bar">
        <a
          className="tp-bar__name"
          href="#top"
          onClick={(e) => {
            e.preventDefault();
            window.scrollTo({ top: 0, behavior: reduce ? "auto" : "smooth" });
          }}
        >
          <span className="tp-bar__mark">TS</span>
          <span>{PROFILE.name}</span>
        </a>
        <nav className="tp-bar__nav" aria-label="Sections">
          <a href="#work" onClick={goTo("work")}>Work</a>
          <a href="#about" onClick={goTo("about")}>About</a>
          <a href="#contact" onClick={goTo("contact")}>Contact</a>
        </nav>
        <div className="tp-bar__actions">
          <a className="tp-btn tp-btn--small tp-btn--icon" href={PROFILE.phoneHref} aria-label={`Call ${PROFILE.phone}`}>
            <Phone size={14} />
          </a>
          <a className="tp-btn tp-btn--small" href={`mailto:${PROFILE.email}`}>
            <Mail size={14} /> <span className="tp-bar__hire">Email me</span>
          </a>
        </div>
      </header>

      <main id="top">
        <Hero onWork={goTo("work")} />

        <section className="tp-section" id="work">
          <Reveal className="tp-section__head">
            <h2 className="tp-section__title">Work</h2>
            <p className="tp-section__intro">Four things I've built and shipped. All of them are live, so you can try them yourself.</p>
          </Reveal>
          {PROJECTS.map((p, i) => (
            <Fragment key={p.id}>
              <ProjectBlock project={p} n={i + 1} layout={layouts[i]} />
            </Fragment>
          ))}
        </section>

        <section className="tp-section tp-about" id="about">
          <Reveal className="tp-about__bio">
            <h2 className="tp-section__title">About</h2>
            {BIO.map((para) => (
              <p key={para.slice(0, 20)}>{para}</p>
            ))}
          </Reveal>
          <Reveal className="tp-about__side" delay={0.1}>
            <div className="tp-group">
              <h3>Experience</h3>
              <ul>
                {EXPERIENCE.map((x) => (
                  <li key={x.org}>
                    <span className="tp-group__main">
                      {x.org}
                      <span>{x.role}</span>
                    </span>
                    <span className="tp-group__when">{x.when}</span>
                  </li>
                ))}
              </ul>
            </div>
            <div className="tp-group">
              <h3>Research</h3>
              <ul>
                {RESEARCH.map((r) => (
                  <li key={r.title}>
                    <span className="tp-group__main">
                      {r.href ? (
                        <a href={r.href} target="_blank" rel="noreferrer" className="tp-link">
                          {r.title} <ArrowUpRight size={13} />
                        </a>
                      ) : (
                        r.title
                      )}
                      <span>{r.meta}</span>
                    </span>
                  </li>
                ))}
              </ul>
            </div>
            <div className="tp-group">
              <h3>Education</h3>
              <ul>
                {EDUCATION.map((e) => (
                  <li key={e.what}>
                    <span className="tp-group__main">{e.what}</span>
                    <span className="tp-group__when">{e.when}</span>
                  </li>
                ))}
              </ul>
            </div>
          </Reveal>
        </section>

        <section className="tp-contact" id="contact">
          <Reveal>
            <h2 className="tp-contact__title">Get in touch</h2>
            <p className="tp-contact__intro">Email is best, or call me.</p>
            <div className="tp-contact__ways">
              <a className="tp-contact__way" href={`mailto:${PROFILE.email}`}>
                <Mail size={22} />
                <span>
                  <small>Email</small>
                  {PROFILE.email}
                </span>
              </a>
              <a className="tp-contact__way" href={PROFILE.phoneHref}>
                <Phone size={22} />
                <span>
                  <small>Phone</small>
                  {PROFILE.phone}
                </span>
              </a>
            </div>
            <div className="tp-contact__links">
              <a className="tp-btn" href={PROFILE.linkedin} target="_blank" rel="noreferrer">
                <Linkedin size={15} /> LinkedIn
              </a>
              <a className="tp-btn" href={PROFILE.github} target="_blank" rel="noreferrer">
                <Github size={15} /> GitHub
              </a>
              <a className="tp-btn" href={PROFILE.resume} target="_blank" rel="noreferrer">
                <FileText size={15} /> Résumé
              </a>
            </div>
          </Reveal>
        </section>
      </main>

      <footer className="tp-footer">
        <span>© 2026 {PROFILE.name}</span>
        <a href="/" className="tp-link">
          holoncode.in
        </a>
      </footer>
    </div>
  );
}
