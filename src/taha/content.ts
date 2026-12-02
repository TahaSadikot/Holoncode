// Content for the /taha-sadikot portfolio page. Edit text and links here; layout lives in TahaPage.tsx.

export const PROFILE = {
  name: "Taha Sadikot",
  role: "AI Engineer",
  email: "taha.sadikot.m@gmail.com",
  phone: "+91 94270 30666",
  phoneHref: "tel:+919427030666",
  github: "https://github.com/taha-sadikot-m",
  linkedin: "https://www.linkedin.com/in/taha-sadikot/",
  resume: "https://drive.google.com/file/d/1rJVyMkffpv1J8sE9ujHEWcg-E2JxVPXX/view?usp=sharing",
  status: "Open to AI engineer roles, remote or in India",
};

export type ProjectLink = { label: string; href: string };
export type Step = { title: string; detail: string };
export type Fact = { label: string; value: string };

export type Project = {
  id: "geniejar" | "salesarena" | "vidhyapika" | "meetingforest";
  name: string;
  line: string;
  steps: Step[];
  story: string;
  result?: string;
  facts: Fact[];
  links: ProjectLink[];
  note?: string;
};

export const PROJECTS: Project[] = [
  {
    id: "geniejar",
    name: "GenieJar",
    line: "An AI employee for small shops. It sells, takes payments and handles refunds.",
    steps: [
      { title: "A customer reaches out", detail: "WhatsApp chat or call, Instagram, Facebook, email or a phone call" },
      { title: "The agent looks it up", detail: "in the shop's own catalogue, in English, Hindi or Hinglish" },
      { title: "Code checks the facts", detail: "every price, link and promise, before it's sent or spoken" },
      { title: "Risky actions follow rules", detail: "a refund is done, sent to the owner, or declined" },
    ],
    story:
      "On a phone call you can't take back a wrong price. So every sentence is checked against the database before it becomes speech. Replies once took over a minute; the database was in another region, and moving it next to the app got them under 9 seconds.",
    facts: [
      { label: "Built for", value: "Small shops in India, my own product" },
      { label: "Tested by", value: "612 automated tests, 8 LLM eval suites" },
      { label: "Stack", value: "FastAPI · LangGraph · Temporal · LiveKit · Postgres + pgvector · AWS" },
    ],
    links: [
      { label: "Try the demo", href: "https://geniejar.in/demo" },
      { label: "Watch how it works", href: "https://drive.google.com/file/d/1Xw1s__33IJFHqiP_lqDkrFihr5fP6L4k/view?usp=sharing" },
    ],
    note: "In the demo, press Call to talk to the voice agent.",
  },
  {
    id: "salesarena",
    name: "Sales Arena",
    line: "Voice role-play for sales teams, so reps practise before the real deal.",
    steps: [
      { title: "Pick a drill", detail: "a buyer persona set by seniority, mood and deal stage" },
      { title: "Sell to an AI buyer", detail: "out loud, in any of 12+ languages" },
      { title: "Get tips during the call", detail: "an AI mentor sends them as you talk" },
      { title: "Get scored", detail: "an evaluator marks the call against the rubric" },
    ],
    story:
      "The rep hears one buyer, but three AI roles share the call: the buyer, a mentor sending tips, and an evaluator scoring the whole conversation.",
    result: "Companies use it to see how accurate each salesperson is and to make sure they're ready before a final deal.",
    facts: [
      { label: "Built for", value: "Salesifyme, used by corporate sales teams" },
      { label: "Speech", value: "Sarvam speech-to-text and text-to-speech, 12+ languages" },
      { label: "Stack", value: "Python · LLMs · Sarvam" },
    ],
    links: [
      { label: "Try the demo", href: "https://salesarena.salesifyme.com/demo" },
      { label: "Watch the real platform", href: "https://drive.google.com/file/d/1wiFpjx0hkhtGsF8YjHxOC9DblB2sQPnO/view?usp=sharing" },
      { label: "salesifyme.com", href: "https://salesifyme.com/" },
    ],
  },
  {
    id: "vidhyapika",
    name: "Vidhyapika",
    line: "A maths tutor for grades 6 to 10 that talks and writes at the same time.",
    steps: [
      { title: "The student asks", detail: "by voice, in a live class" },
      { title: "The tutor explains", detail: "out loud, step by step" },
      { title: "And writes it down", detail: "steps, concept maps and diagrams on a shared whiteboard" },
      { title: "Mistakes become practice", detail: "drills built from wrong answers; parents see progress" },
    ],
    story: "The tutor has 16 tools for the whiteboard, so it writes each step while it's explaining it, the way a teacher would.",
    result:
      "It moved the company from hand-made content and one-to-one tutoring to AI, so it can reach students in remote areas at a much larger scale.",
    facts: [
      { label: "Used by", value: "20+ students, every day" },
      { label: "Stack", value: "Next.js 15 · TypeScript · LiveKit Agents · Deepgram · Gemini · Firestore" },
    ],
    links: [
      { label: "Try the demo", href: "https://vidhyapika.com/demo" },
      { label: "AI content sample", href: "https://drive.google.com/file/d/1dNCc6z6LRpDq6dNRe6DN18_MNiPwEQHD/view?usp=sharing" },
    ],
  },
  {
    id: "meetingforest",
    name: "Meeting Forest",
    line: "Many meetings at once, with an AI host and an AI stand-in for each person.",
    steps: [
      { title: "Rooms form a tree", detail: "one main room, with team and topic rooms under it" },
      { title: "An AI host calls people in", detail: "when a scheduled meeting starts" },
      { title: "An AI rep can attend for you", detail: "and send you the notes afterwards" },
      { title: "All from the browser", detail: "meetings and customer calls, no app to install" },
    ],
    story: "I built it for a client against a written scope and its acceptance tests. The AI host and AI rep run as Temporal workflows, and events flow through NATS, mirrored to Redpanda.",
    result: "Companies use it to run parallel meetings and handle customer queries faster.",
    facts: [
      { label: "Used by", value: "10+ people daily" },
      { label: "Stack", value: "Bun · TypeScript · LiveKit · Temporal · NATS · Memgraph · AWS" },
    ],
    links: [{ label: "Open the platform", href: "https://mdrroute53.com" }],
  },
];

export const BIO = [
  "I'm an AI engineer from India, finishing my MCA at NIT Kurukshetra. Since early 2025 I've been building voice and chat agents that real people use: a sales trainer for corporate teams, a maths tutor kids open every day, a meeting platform for a client, and GenieJar, my own agent for small shops.",
  "Most of my time goes into the parts a demo doesn't show: checking what the model says before anyone hears it, writing evals so a prompt change can't quietly break things, and finding out why something is slow.",
];

export const EXPERIENCE = [
  { org: "Forceequals", role: "Full Stack AI Engineer, contract", when: "May 2026 to now" },
  { org: "Speak Your Mind", role: "Head of Product, AI and Developer API", when: "May 2025 to now" },
  { org: "Digital Nexus AI", role: "Generative AI Intern", when: "May to Aug 2025" },
  { org: "Ransh Innovations", role: "Prompt Engineering Intern", when: "Mar to Jul 2025" },
];

export const RESEARCH = [
  {
    title: "Legal Document Summarization: A Zero-shot Modular Agentic Workflow Approach",
    meta: "ACL JUST-NLP 2025 · first author",
    href: "https://aclanthology.org/2025.justnlp-main.5/",
  },
  { title: "Finding relevant case laws with a cascading retrieval framework", meta: "COLIEE 2025 · co-author" },
  { title: "Hierarchical multi-threaded conversational AI with selective knowledge propagation", meta: "Indian patent application · filed" },
];

export const EDUCATION = [
  { what: "MCA, NIT Kurukshetra", when: "2024 to 2027 · CGPA 9.3" },
  { what: "B.Sc. IT, Uka Tarsadia University", when: "2019 to 2022 · CGPA 9.8" },
];
