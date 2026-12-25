const APP_NAME = "Sked Tracker";
const APP_VERSION = "1.0.0";
const STORAGE_KEY = "school_planner_preview_v4";
const OLD_STORAGE_KEY = "school_planner_preview_v3";

const SVGS = {
  math: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"><path d="M5 7.5h5M7.5 5v5M14 7.5h5M5.5 14.5l4 4m0-4l-4 4M14 15.2h5M14 18.2h5"/></svg>`,
  science: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M9 4h6M10 4v5.5L5.4 17.3c-.6 1 .1 2.2 1.3 2.2h10.6c1.2 0 1.9-1.2 1.3-2.2L14 9.5V4M7.8 14.5h8.4"/></svg>`,
  languages: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M4 6.5A1.5 1.5 0 0 1 5.5 5H10a2 2 0 0 1 2 2v12a2 2 0 0 0-2-2H5.5A1.5 1.5 0 0 1 4 15.5v-9zM20 6.5A1.5 1.5 0 0 0 18.5 5H14a2 2 0 0 0-2 2v12a2 2 0 0 1 2-2h4.5a1.5 1.5 0 0 0 1.5-1.5v-9z"/></svg>`,
  social: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round"><circle cx="12" cy="12" r="8.5"/><path d="M3.8 12h16.4M12 3.5c2.5 2.5 3.5 5.3 3.5 8.5s-1 6-3.5 8.5c-2.5-2.5-3.5-5.3-3.5-8.5s1-6 3.5-8.5z"/></svg>`,
  arts: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3l9 5-9 5-9-5 9-5zM3 13l9 5 9-5M3 17.5l9 4 9-4"/></svg>`,
  tech: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M8 8l-4 4 4 4M16 8l4 4-4 4M13.5 6l-3 12"/></svg>`,
  health: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3.5 12.5h3.7l2.3-6 3.7 11 2.6-5h4.7"/></svg>`,
  general: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linejoin="round"><path d="M7 4.5h10a1.5 1.5 0 0 1 1.5 1.5v13.5L12 15.5l-6.5 4V6A1.5 1.5 0 0 1 7 4.5z"/></svg>`,

  assignment: `<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"><rect x="5" y="4" width="14" height="16" rx="2"/><path d="M9 9h6M9 13h6M9 17h3"/></svg>`,
  quiz: `<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M13 3L5 14h7l-1 7 8-11h-7l1-7z"/></svg>`,
  exam: `<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="11" r="7"/><path d="M9 17.2L8 21l4-1.5L16 21l-1-3.8M12 8v3.5l2.5 1.5"/></svg>`,
  project: `<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linejoin="round"><path d="M4 8a2 2 0 0 1 2-2h4l2 2h6a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8z"/></svg>`,
  note: `<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M15.5 5.5l3 3-10 10h-3v-3l10-10zM13 8l3 3"/></svg>`,

  tabToday: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M3 10.5L12 4l9 6.5V19a1.5 1.5 0 0 1-1.5 1.5h-15A1.5 1.5 0 0 1 3 19v-8.5z"/><path d="M9.5 20.5V14h5v6.5"/></svg>`,
  tabSchedule: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"><rect x="4" y="5" width="16" height="15" rx="2.5"/><path d="M8 3v4M16 3v4M4 10h16"/></svg>`,
  tabTasks: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="8.5"/><path d="M8.5 12.2l2.3 2.3 4.8-4.8"/></svg>`,
  tabSubjects: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"><rect x="4" y="4" width="7" height="7" rx="2"/><rect x="13" y="4" width="7" height="7" rx="2"/><rect x="4" y="13" width="7" height="7" rx="2"/><rect x="13" y="13" width="7" height="7" rx="2"/></svg>`,
  settings: `<svg viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33h.01a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82v.01a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>`,
  bell: `<svg viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>`,
  back: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 18l-6-6 6-6"/></svg>`,
  plus: `<svg viewBox="0 0 24 24" width="21" height="21" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>`,
  check: `<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7.5"/></svg>`,
  widgets: `<svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="3.5" y="4" width="17" height="7" rx="2.2"/><rect x="3.5" y="13.5" width="7.2" height="6.5" rx="2"/><rect x="13.3" y="13.5" width="7.2" height="6.5" rx="2"/></svg>`,
  trash: `<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M4 7h16M9.5 4h5M6.5 7l.8 11.5a2 2 0 0 0 2 1.8h5.4a2 2 0 0 0 2-1.8L17.5 7M10 11v5M14 11v5"/></svg>`,
  chevronRight: `<svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg>`,
  sun: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"><circle cx="12" cy="12" r="4"/><path d="M12 3v2M12 19v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M3 12h2M19 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>`,
  moon: `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M20 14.5A8 8 0 0 1 9.5 4a7.5 7.5 0 1 0 10.5 10.5z"/></svg>`,
  lock: `<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="5" y="11" width="14" height="9" rx="2"/><path d="M8 11V8a4 4 0 0 1 8 0v3"/></svg>`,
  alert: `<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 9v4M12 17h.01"/><path d="M10.3 4.3L3.1 17a2 2 0 0 0 1.7 3h14.4a2 2 0 0 0 1.7-3L13.7 4.3a2 2 0 0 0-3.4 0z"/></svg>`,
  download: `<svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M12 4v11m0 0l-4-4m4 4l4-4"/><path d="M5 17v1.5A1.5 1.5 0 0 0 6.5 20h11a1.5 1.5 0 0 0 1.5-1.5V17"/></svg>`,
  share: `<svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><circle cx="18" cy="5.5" r="2.5"/><circle cx="6" cy="12" r="2.5"/><circle cx="18" cy="18.5" r="2.5"/><path d="M8.2 10.8l7.6-4.1M8.2 13.2l7.6 4.1"/></svg>`,
  upload: `<svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M12 15V4m0 0L8 8m4-4l4 4"/><path d="M5 17v1.5A1.5 1.5 0 0 0 6.5 20h11a1.5 1.5 0 0 0 1.5-1.5V17"/></svg>`,
  pin: `<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M14.5 4.5l5 5-3.5 3.5.5 4-4-4-5.5 5.5-1.5-1.5L11 11.5l-4-4 4 .5 3.5-3.5z"/></svg>`,
  brandMark: `<svg viewBox="0 0 512 512" width="28" height="28"><rect x="92" y="132" width="236" height="52" rx="26" fill="#FFFFFF"/><rect x="184" y="230" width="236" height="52" rx="26" fill="#DCF473"/><rect x="92" y="328" width="168" height="52" rx="26" fill="#FFFFFF"/><circle cx="384" cy="354" r="26" fill="#DCF473"/></svg>`,
};

const CATEGORIES = [
  { id: "math", label: "Math" },
  { id: "science", label: "Science" },
  { id: "languages", label: "Languages" },
  { id: "social", label: "History & Social" },
  { id: "arts", label: "Arts & Design" },
  { id: "tech", label: "Tech & Major" },
  { id: "health", label: "PE & Health" },
  { id: "general", label: "General" },
];

const TASK_KINDS = [
  { id: "assignment", label: "Assignment" },
  { id: "quiz", label: "Quiz" },
  { id: "exam", label: "Exam" },
  { id: "project", label: "Project" },
  { id: "note", label: "Note" },
];

const DAYS = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];

function defaultData() {
  return {
    introPlayed: false,
    onboardingDone: false,
    onboardingStep: 0,
    walkthroughDone: false,
    walkthroughStep: 0,
    profile: { name: "", semester: "School Year 2026", schoolDays: [1, 2, 3, 4, 5], loadExamples: true, avatarDataUrl: "" },
    darkMode: false,
    notificationsEnabled: true,
    classReminderMinutes: 10,
    dailySummaryHour: 8,
    readNotifIds: [],
    route: "tabs",
    tab: "today",
    timeOfDay: "morning",
    selectedDay: Math.min(new Date().getDay() || 7, 7),
    taskFilterDone: false,
    activeCategoryFilter: null,
    subjects: [],
    tasks: [],
    attendance: [],
  };
}

function clampInt(val, min, max, fallback) {
  const n = Number(val);
  if (!Number.isFinite(n)) return fallback;
  return Math.max(min, Math.min(max, Math.round(n)));
}

function seedExamples(schoolDays) {
  const days = schoolDays.length ? schoolDays : [1, 2, 3, 4, 5];
  const groupA = days.filter((_, i) => i % 2 === 0);
  const groupB = days.filter((_, i) => i % 2 === 1);
  const subjects = [
    { id: 1, name: "Mathematics", code: "MATH 101", room: "Room 204", professor: "Mr. Santos", category: "math", maxAbsences: 5, sessions: (groupA.length ? groupA : [1, 3, 5]).map(d => ({ day: d, start: 540, end: 630 })) },
    { id: 2, name: "General Science", code: "SCI 102", room: "Lab 3", professor: "Ms. Reyes", category: "science", maxAbsences: 5, sessions: (groupA.length ? groupA : [1, 3, 5]).map(d => ({ day: d, start: 780, end: 870 })) },
    { id: 3, name: "English & Literature", code: "ENG 101", room: "Room 108", professor: "Ms. Lim", category: "languages", maxAbsences: 5, sessions: (groupB.length ? groupB : [2, 4]).map(d => ({ day: d, start: 600, end: 690 })) },
    { id: 4, name: "World History", code: "HIST 105", room: "Room 310", professor: "Mr. Cruz", category: "social", maxAbsences: 5, sessions: (groupB.length ? groupB : [2, 4]).map(d => ({ day: d, start: 840, end: 930 })) },
  ];
  const tasks = [
    { id: 101, subjectId: 1, title: "Complete practice worksheet", kind: "assignment", dueOffset: 0, done: false, pinned: false },
    { id: 102, subjectId: 2, title: "Review notes for lab quiz", kind: "quiz", dueOffset: 1, done: false, pinned: false },
    { id: 103, subjectId: 3, title: "Draft short essay outline", kind: "project", dueOffset: 3, done: false, pinned: false },
    { id: 104, subjectId: 4, title: "Read chapter summary", kind: "note", dueOffset: 5, done: false, pinned: false },
    { id: 105, subjectId: 1, title: "Midterm Exam", kind: "exam", dueOffset: 4, done: false, pinned: true, notes: "Chapters 1 to 4, bring scientific calculator" },
    { id: 106, subjectId: 3, title: "Final Project Defense", kind: "project", dueOffset: 9, done: false, pinned: true, notes: "Slide deck and 10-minute presentation" },
  ];
  return { subjects, tasks };
}

function sanitizeAvatarDataUrl(val) {
  if (typeof val !== "string") return "";
  const trimmed = val.trim();
  return trimmed.startsWith("data:image/") ? trimmed : "";
}

function resizeAvatarFile(file) {
  return new Promise((resolve, reject) => {
    if (!file || (file.type && !file.type.startsWith("image/"))) {
      reject(new Error("Please choose an image file"));
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      const img = new Image();
      img.onload = () => {
        const size = 256;
        const canvas = document.createElement("canvas");
        canvas.width = size;
        canvas.height = size;
        const ctx = canvas.getContext("2d");
        if (!ctx) {
          reject(new Error("Could not process image"));
          return;
        }
        const srcW = img.naturalWidth || img.width;
        const srcH = img.naturalHeight || img.height;
        const side = Math.min(srcW, srcH);
        const sx = (srcW - side) / 2;
        const sy = (srcH - side) / 2;
        ctx.fillStyle = "#141416";
        ctx.fillRect(0, 0, size, size);
        ctx.drawImage(img, sx, sy, side, side, 0, 0, size, size);
        resolve(canvas.toDataURL("image/jpeg", 0.85));
      };
      img.onerror = () => reject(new Error("Could not decode image"));
      img.src = String(reader.result || "");
    };
    reader.onerror = () => reject(new Error("Could not read selected file"));
    reader.readAsDataURL(file);
  });
}

function normalizeState(raw) {
  const base = defaultData();
  const merged = { ...base, ...raw };
  merged.profile = {
    ...base.profile,
    ...(raw && raw.profile && typeof raw.profile === "object" ? raw.profile : {}),
  };
  merged.profile.avatarDataUrl = sanitizeAvatarDataUrl(merged.profile.avatarDataUrl);
  merged.subjects = Array.isArray(merged.subjects)
    ? merged.subjects.map(s => ({
        ...s,
        maxAbsences: clampInt(s.maxAbsences, 1, 20, 5),
        sessions: Array.isArray(s.sessions) ? s.sessions : [],
      }))
    : [];
  merged.tasks = Array.isArray(merged.tasks)
    ? merged.tasks.map(t => ({
        ...t,
        pinned: Boolean(t.pinned),
      }))
    : [];
  merged.attendance = Array.isArray(merged.attendance) ? merged.attendance : [];
  if (raw && typeof raw.walkthroughDone !== "boolean") {
    merged.walkthroughDone = Boolean(merged.onboardingDone);
  }
  merged.walkthroughStep = clampInt(merged.walkthroughStep, 0, 3, 0);
  return merged;
}

let state = loadState();
let introTimer = null;
let widgetsReturnRoute = "tabs";
let skipNextSave = false;
let lastScreenKey = null;
let navInitialized = false;
const TAB_SLOTS = { today: 0, schedule: 1, tasks: 3, subjects: 4 };

function loadState() {
  try {
    const saved = JSON.parse(localStorage.getItem(STORAGE_KEY));
    if (saved) return normalizeState(saved);
    const old = JSON.parse(localStorage.getItem(OLD_STORAGE_KEY));
    if (old) {
      const fresh = defaultData();
      fresh.profile.name = (old.profile && old.profile.name) || "AL-DISON";
      fresh.profile.schoolDays = (old.profile && old.profile.schoolDays) || [1, 2, 3, 4, 5];
      fresh.darkMode = Boolean(old.darkMode);
      fresh.introPlayed = true;
      fresh.onboardingDone = Boolean(old.onboardingDone);
      if (fresh.onboardingDone) {
        const seeded = seedExamples(fresh.profile.schoolDays);
        fresh.subjects = seeded.subjects;
        fresh.tasks = seeded.tasks;
      }
      return normalizeState(fresh);
    }
  } catch (_) {}
  return normalizeState(defaultData());
}

function saveState() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (_) {}
}

function applyTheme() {
  const mode = state.darkMode ? "dark" : "light";
  document.documentElement.setAttribute("data-theme", mode);
  document.getElementById("phone").setAttribute("data-theme", mode);
  const meta = document.getElementById("theme-color-meta");
  if (meta) meta.setAttribute("content", state.darkMode ? "#0D0D0F" : "#F7F7F8");
}

function greetingFor(timeOfDay) {
  if (timeOfDay === "morning") return "Good Morning";
  if (timeOfDay === "afternoon") return "Good Afternoon";
  return "Good Evening";
}

function initialsOf(name) {
  const parts = (name || "U").trim().split(/[\s-]+/).filter(Boolean);
  if (!parts.length) return "U";
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
}

function fmtTime(mins) {
  const h24 = Math.floor(mins / 60);
  const m = mins % 60;
  const ampm = h24 >= 12 ? "PM" : "AM";
  const h12 = h24 % 12 === 0 ? 12 : h24 % 12;
  return `${h12}:${String(m).padStart(2, "0")} ${ampm}`;
}

function dueText(offset) {
  if (offset === null || offset === undefined) return null;
  if (offset < 0) return "Overdue";
  if (offset === 0) return "Due today";
  if (offset === 1) return "Due tomorrow";
  return `In ${offset} days`;
}

function todayEpochDay() {
  const now = new Date();
  return Math.floor(Date.UTC(now.getFullYear(), now.getMonth(), now.getDate()) / 86400000);
}

function formatDateFromEpochDay(epochDay, relative = false) {
  if (relative) {
    const diff = epochDay - todayEpochDay();
    if (diff === 0) return "Today";
    if (diff === -1) return "Yesterday";
    if (diff === 1) return "Tomorrow";
  }
  const d = new Date(epochDay * 86400000);
  return d.toLocaleDateString("en-US", { month: "short", day: "numeric", timeZone: "UTC" });
}

function formatDueDateShort(offset) {
  if (offset === null || offset === undefined) return "No due date";
  return formatDateFromEpochDay(todayEpochDay() + offset, false);
}

function countdownBadgeInfo(offset) {
  if (offset === null || offset === undefined) return { text: "Pinned", cls: "muted" };
  if (offset < 0) {
    const abs = Math.abs(offset);
    return { text: abs === 1 ? "1 day overdue" : `${abs} days overdue`, cls: "overdue" };
  }
  if (offset === 0) return { text: "Today", cls: "" };
  if (offset === 1) return { text: "Tomorrow", cls: "" };
  return { text: `${offset} days left`, cls: "" };
}

function getCountdownTasks() {
  return state.tasks
    .filter(
      t =>
        !t.done &&
        (t.pinned || t.kind === "exam") &&
        t.dueOffset !== null &&
        t.dueOffset !== undefined
    )
    .sort((a, b) => a.dueOffset - b.dueOffset || a.id - b.id);
}

function getSubjectAttendance(subjectId) {
  return (state.attendance || [])
    .filter(a => a.subjectId === subjectId)
    .sort((a, b) => b.epochDay - a.epochDay || (b.createdAt || 0) - (a.createdAt || 0));
}

function getAttendanceStats(subject) {
  const records = getSubjectAttendance(subject.id);
  let present = 0;
  let late = 0;
  let absent = 0;
  records.forEach(r => {
    if (r.status === "Present") present += 1;
    else if (r.status === "Late") late += 1;
    else if (r.status === "Absent") absent += 1;
  });
  const max = clampInt(subject.maxAbsences, 1, 20, 5);
  const remaining = Math.max(0, max - absent);
  return { present, late, absent, max, remaining, records };
}

function logAttendance(subjectId, status) {
  if (!Array.isArray(state.attendance)) state.attendance = [];
  state.attendance.unshift({
    id: Date.now() + Math.floor(Math.random() * 1000),
    subjectId,
    epochDay: todayEpochDay(),
    status,
    note: "",
    createdAt: Date.now(),
  });
  saveState();
}

function deleteAttendanceRecord(recordId) {
  state.attendance = (state.attendance || []).filter(r => r.id !== recordId);
  saveState();
}

const CATEGORY_TO_BACKUP = {
  math: "Math",
  science: "Science",
  languages: "Languages",
  social: "Social",
  arts: "Arts",
  tech: "Tech",
  health: "Health",
  general: "General",
};

const KIND_TO_BACKUP = {
  assignment: "Assignment",
  quiz: "Quiz",
  exam: "Exam",
  project: "Project",
  note: "Note",
};

function normalizeCategoryId(raw) {
  const s = String(raw || "").trim().toLowerCase();
  if (s === "math" || s.includes("math")) return "math";
  if (s === "science" || s.includes("sci")) return "science";
  if (s === "languages" || s.includes("lang") || s.includes("eng")) return "languages";
  if (s === "social" || s.includes("hist") || s.includes("social")) return "social";
  if (s === "arts" || s.includes("art") || s.includes("design")) return "arts";
  if (s === "tech" || s.includes("tech") || s.includes("major")) return "tech";
  if (s === "health" || s.includes("pe") || s.includes("health")) return "health";
  return "general";
}

function normalizeKindId(raw) {
  const s = String(raw || "").trim().toLowerCase();
  if (TASK_KINDS.some(k => k.id === s)) return s;
  return "assignment";
}

function normalizeAttendanceStatus(raw) {
  const s = String(raw || "").trim().toLowerCase();
  if (s === "present") return "Present";
  if (s === "late") return "Late";
  if (s === "absent") return "Absent";
  return "Present";
}

function buildBackupPayload(mode) {
  const today = todayEpochDay();
  const isFull = mode === "full";
  const sessions = [];
  const subjects = state.subjects.map(s => {
    (s.sessions || []).forEach(sess => {
      sessions.push({
        subjectId: s.id,
        dayOfWeek: sess.day,
        startMinute: sess.start,
        endMinute: sess.end,
      });
    });
    return {
      id: s.id,
      name: s.name,
      code: s.code || "",
      room: s.room || "",
      professor: s.professor || "",
      shade: 0,
      category: CATEGORY_TO_BACKUP[s.category] || "General",
      maxAbsences: clampInt(s.maxAbsences, 1, 20, 5),
    };
  });

  const payload = {
    app: APP_NAME,
    version: 1,
    mode: isFull ? "full" : "schedule",
    exportedAt: Date.now(),
  };

  if (isFull) {
    payload.profile = {
      name: state.profile.name || "Student",
      semester: state.profile.semester || "School Year 2026",
      schoolDays: [...(state.profile.schoolDays || [1, 2, 3, 4, 5])].sort((a, b) => a - b),
      avatarDataUrl: sanitizeAvatarDataUrl(state.profile.avatarDataUrl),
      darkMode: Boolean(state.darkMode),
      classReminderMinutes: state.classReminderMinutes || 10,
      dailySummaryHour: state.dailySummaryHour ?? 8,
    };
  }

  payload.subjects = subjects;
  payload.sessions = sessions;
  payload.tasks = isFull
    ? state.tasks.map(t => ({
        subjectId: t.subjectId ?? null,
        title: t.title,
        notes: t.notes || "",
        kind: KIND_TO_BACKUP[t.kind] || "Assignment",
        dueEpochDay: t.dueOffset === null || t.dueOffset === undefined ? null : today + t.dueOffset,
        isDone: Boolean(t.done),
        createdAt: t.createdAt || t.id || Date.now(),
        pinned: Boolean(t.pinned),
      }))
    : [];
  payload.attendance = isFull
    ? (state.attendance || []).map(a => ({
        subjectId: a.subjectId,
        epochDay: a.epochDay,
        status: normalizeAttendanceStatus(a.status),
        note: a.note || "",
        createdAt: a.createdAt || Date.now(),
      }))
    : [];

  return payload;
}

function downloadBackup(mode) {
  const now = new Date();
  const yyyy = now.getFullYear();
  const mm = String(now.getMonth() + 1).padStart(2, "0");
  const dd = String(now.getDate()).padStart(2, "0");
  const prefix = mode === "schedule" ? "sked-tracker-schedule" : "sked-tracker-backup";
  const fileName = `${prefix}-${yyyy}-${mm}-${dd}.json`;
  const payload = buildBackupPayload(mode);
  const blob = new Blob([JSON.stringify(payload, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = fileName;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
  showToast(mode === "schedule" ? `Exported ${fileName}` : `Backup saved: ${fileName}`);
}

function parseBackupJson(rawText) {
  let root;
  try {
    root = JSON.parse(rawText);
  } catch (_) {
    throw new Error("Could not parse JSON. Make sure you selected a valid Sked Tracker file.");
  }
  if (!root || typeof root !== "object" || Array.isArray(root)) {
    throw new Error("Backup file must be a valid JSON object.");
  }

  const mode = String(root.mode || "full").toLowerCase() === "schedule" ? "schedule" : "full";
  const today = todayEpochDay();

  let profile = null;
  if (root.profile && typeof root.profile === "object") {
    const rawDays = Array.isArray(root.profile.schoolDays)
      ? root.profile.schoolDays.map(Number).filter(d => Number.isInteger(d) && d >= 1 && d <= 7)
      : [];
    profile = {
      name: String(root.profile.name || "").trim() || "Student",
      semester: String(root.profile.semester || "").trim() || "School Year 2026",
      schoolDays: rawDays.length ? [...new Set(rawDays)].sort((a, b) => a - b) : [1, 2, 3, 4, 5],
      avatarDataUrl: sanitizeAvatarDataUrl(root.profile.avatarDataUrl),
      darkMode: typeof root.profile.darkMode === "boolean" ? root.profile.darkMode : null,
      classReminderMinutes: Number.isFinite(Number(root.profile.classReminderMinutes))
        ? Number(root.profile.classReminderMinutes)
        : null,
      dailySummaryHour: Number.isFinite(Number(root.profile.dailySummaryHour))
        ? Number(root.profile.dailySummaryHour)
        : null,
    };
  }

  const rawSubjects = Array.isArray(root.subjects) ? root.subjects : [];
  const rawSessions = Array.isArray(root.sessions) ? root.sessions : [];
  const sessionsByOldId = new Map();
  let sessionsCount = 0;

  rawSessions.forEach(sess => {
    if (!sess || typeof sess !== "object") return;
    const sid = Number(sess.subjectId);
    const day = Number(sess.dayOfWeek ?? sess.day);
    const start = Number(sess.startMinute ?? sess.start);
    const end = Number(sess.endMinute ?? sess.end);
    if (!Number.isFinite(sid) || !Number.isInteger(day) || day < 1 || day > 7 || !Number.isFinite(start) || !Number.isFinite(end) || end <= start) {
      return;
    }
    if (!sessionsByOldId.has(sid)) sessionsByOldId.set(sid, []);
    sessionsByOldId.get(sid).push({ day, start, end });
    sessionsCount += 1;
  });

  const subjects = [];
  rawSubjects.forEach((s, idx) => {
    if (!s || typeof s !== "object") return;
    const name = String(s.name || "").trim();
    if (!name) return;
    const oldId = Number.isFinite(Number(s.id)) ? Number(s.id) : idx + 1;
    let subjSessions = sessionsByOldId.get(oldId) ? [...sessionsByOldId.get(oldId)] : [];
    if (!subjSessions.length && Array.isArray(s.sessions)) {
      s.sessions.forEach(sess => {
        const day = Number(sess.dayOfWeek ?? sess.day);
        const start = Number(sess.startMinute ?? sess.start);
        const end = Number(sess.endMinute ?? sess.end);
        if (Number.isInteger(day) && day >= 1 && day <= 7 && end > start) {
          subjSessions.push({ day, start, end });
          sessionsCount += 1;
        }
      });
    }
    subjects.push({
      oldId,
      name,
      code: String(s.code || "").trim(),
      room: String(s.room || "").trim(),
      professor: String(s.professor || "").trim(),
      category: normalizeCategoryId(s.category),
      maxAbsences: clampInt(s.maxAbsences, 1, 20, 5),
      sessions: subjSessions,
    });
  });

  const tasks = [];
  if (mode === "full" && Array.isArray(root.tasks)) {
    root.tasks.forEach(t => {
      if (!t || typeof t !== "object") return;
      const title = String(t.title || "").trim();
      if (!title) return;
      let dueOffset = null;
      if (t.dueEpochDay !== null && t.dueEpochDay !== undefined && Number.isFinite(Number(t.dueEpochDay))) {
        dueOffset = Number(t.dueEpochDay) - today;
      } else if (t.dueOffset !== null && t.dueOffset !== undefined && Number.isFinite(Number(t.dueOffset))) {
        dueOffset = Number(t.dueOffset);
      }
      tasks.push({
        oldSubjectId: t.subjectId !== null && t.subjectId !== undefined && Number.isFinite(Number(t.subjectId))
          ? Number(t.subjectId)
          : null,
        title,
        notes: String(t.notes || ""),
        kind: normalizeKindId(t.kind),
        dueOffset,
        done: Boolean(t.isDone ?? t.done),
        pinned: Boolean(t.pinned),
        createdAt: Number.isFinite(Number(t.createdAt)) ? Number(t.createdAt) : Date.now(),
      });
    });
  }

  const attendance = [];
  if (mode === "full" && Array.isArray(root.attendance)) {
    root.attendance.forEach(a => {
      if (!a || typeof a !== "object") return;
      const oldSubjectId = Number(a.subjectId);
      const epochDay = Number(a.epochDay);
      if (!Number.isFinite(oldSubjectId) || !Number.isFinite(epochDay)) return;
      attendance.push({
        oldSubjectId,
        epochDay,
        status: normalizeAttendanceStatus(a.status),
        note: String(a.note || ""),
        createdAt: Number.isFinite(Number(a.createdAt)) ? Number(a.createdAt) : Date.now(),
      });
    });
  }

  if (!subjects.length && !tasks.length && !profile) {
    throw new Error("This file does not contain any Sked Tracker data.");
  }

  return { mode, profile, subjects, sessionsCount, tasks, attendance };
}

function applyBackupImport(parsed, strategy) {
  const baseId = Date.now();
  const idMap = new Map();
  const newSubjects = parsed.subjects.map((s, idx) => {
    const newId = baseId + idx + 1;
    idMap.set(s.oldId, newId);
    return {
      id: newId,
      name: s.name,
      code: s.code,
      room: s.room,
      professor: s.professor,
      category: s.category,
      maxAbsences: s.maxAbsences,
      sessions: s.sessions.map(sess => ({ ...sess })),
    };
  });

  const newTasks = parsed.tasks.map((t, idx) => ({
    id: baseId + 10000 + idx,
    subjectId: t.oldSubjectId !== null && idMap.has(t.oldSubjectId) ? idMap.get(t.oldSubjectId) : null,
    title: t.title,
    notes: t.notes,
    kind: t.kind,
    dueOffset: t.dueOffset,
    done: t.done,
    pinned: t.pinned,
    createdAt: t.createdAt,
  }));

  const newAttendance = parsed.attendance
    .filter(a => idMap.has(a.oldSubjectId))
    .map((a, idx) => ({
      id: baseId + 20000 + idx,
      subjectId: idMap.get(a.oldSubjectId),
      epochDay: a.epochDay,
      status: a.status,
      note: a.note,
      createdAt: a.createdAt,
    }));

  if (strategy === "replace") {
    if (parsed.mode === "full") {
      if (parsed.profile) {
        state.profile.name = parsed.profile.name;
        state.profile.semester = parsed.profile.semester;
        state.profile.schoolDays = parsed.profile.schoolDays;
        state.profile.avatarDataUrl = parsed.profile.avatarDataUrl || "";
        if (parsed.profile.darkMode !== null) state.darkMode = parsed.profile.darkMode;
        if (parsed.profile.classReminderMinutes !== null) state.classReminderMinutes = parsed.profile.classReminderMinutes;
        if (parsed.profile.dailySummaryHour !== null) state.dailySummaryHour = parsed.profile.dailySummaryHour;
      }
      state.subjects = newSubjects;
      state.tasks = newTasks;
      state.attendance = newAttendance;
      state.activeCategoryFilter = null;
    } else {
      state.subjects = newSubjects;
      state.tasks = state.tasks.map(t => ({ ...t, subjectId: null }));
      state.attendance = [];
      state.activeCategoryFilter = null;
    }
  } else {
    state.subjects = [...state.subjects, ...newSubjects];
    if (parsed.mode === "full") {
      state.tasks = [...newTasks, ...state.tasks];
      state.attendance = [...newAttendance, ...(state.attendance || [])];
    }
  }

  state.onboardingDone = true;
  state.introPlayed = true;
  state.walkthroughDone = true;
  saveState();
  render();

  const summaryBits = [];
  if (newSubjects.length) summaryBits.push(`${newSubjects.length} ${newSubjects.length === 1 ? "subject" : "subjects"}`);
  if (newTasks.length) summaryBits.push(`${newTasks.length} ${newTasks.length === 1 ? "task" : "tasks"}`);
  if (newAttendance.length) summaryBits.push(`${newAttendance.length} attendance`);
  showToast(summaryBits.length ? `Imported ${summaryBits.join(", ")}` : "Backup imported");
}

function showToast(msg) {
  const el = document.getElementById("toast");
  el.textContent = msg;
  el.classList.add("show");
  clearTimeout(showToast._t);
  showToast._t = setTimeout(() => el.classList.remove("show"), 2200);
}

function esc(str) {
  return String(str).replace(/[&<>"']/g, m => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[m]));
}

function getAllSessions() {
  const all = [];
  state.subjects.forEach(s => {
    (s.sessions || []).forEach(sess => all.push({ ...sess, subject: s }));
  });
  return all.sort((a, b) => a.day - b.day || a.start - b.start);
}

function getNextSession() {
  return getAllSessions()[0] || null;
}

function getWidgetTasks(limit = 3) {
  const open = state.tasks.filter(t => !t.done);
  const done = state.tasks.filter(t => t.done);
  return [...open, ...done].slice(0, limit);
}

function getLiveNotifications() {
  const list = [];
  const nextItem = getNextSession();
  if (nextItem) {
    list.push({
      id: `class-${nextItem.subject.id}-${nextItem.day}-${nextItem.start}`,
      tag: "Class",
      tagType: "class",
      title: `${nextItem.subject.name} starts in 25 min`,
      sub: [fmtTime(nextItem.start), nextItem.subject.room || "TBA", nextItem.subject.code].filter(Boolean).join(" · "),
      icon: SVGS[nextItem.subject.category] || SVGS.general,
      targetType: "subject",
      targetId: nextItem.subject.id,
    });
  }

  const openTasks = state.tasks.filter(t => !t.done);
  const overdue = openTasks.filter(t => t.dueOffset !== null && t.dueOffset !== undefined && t.dueOffset < 0);
  const dueToday = openTasks.filter(t => t.dueOffset === 0);
  const dueTomorrow = openTasks.filter(t => t.dueOffset === 1);

  const pushTaskNotif = (t, prefix, tag, tagType, dueLabel) => {
    const subj = state.subjects.find(s => s.id === t.subjectId);
    list.push({
      id: `task-${prefix}-${t.id}`,
      tag,
      tagType,
      title: t.title,
      sub: [subj ? subj.name : "Personal task", dueLabel].filter(Boolean).join(" · "),
      icon: SVGS[t.kind] || SVGS.assignment,
      targetType: "task",
      targetId: t.id,
    });
  };

  overdue.forEach(t => pushTaskNotif(t, "overdue", "Overdue", "overdue", "Past due date"));
  dueToday.forEach(t => pushTaskNotif(t, "today", "Today", "today", "Due today"));
  dueTomorrow.forEach(t => pushTaskNotif(t, "tomorrow", "Tomorrow", "tomorrow", "Due tomorrow"));

  return list;
}

function getUnreadNotificationCount() {
  if (!state.notificationsEnabled) return 0;
  const readSet = new Set(state.readNotifIds || []);
  return getLiveNotifications().filter(n => !readSet.has(n.id)).length;
}

function markNotificationRead(id) {
  if (!Array.isArray(state.readNotifIds)) state.readNotifIds = [];
  if (!state.readNotifIds.includes(id)) {
    state.readNotifIds.push(id);
    saveState();
  }
  updateBellBadge();
}

function updateBellBadge() {
  const btn = document.getElementById("open-notifications");
  if (!btn) return;
  const unread = getUnreadNotificationCount();
  const existing = btn.querySelector(".notif-dot-badge");
  if (unread > 0 && !existing) {
    const dot = document.createElement("span");
    dot.className = "notif-dot-badge";
    dot.setAttribute("aria-label", `${unread} unread`);
    btn.appendChild(dot);
  } else if (unread === 0 && existing) {
    existing.remove();
  } else if (unread > 0 && existing) {
    existing.setAttribute("aria-label", `${unread} unread`);
  }
}

function initPersistentNav() {
  if (navInitialized) return;
  const wrap = document.getElementById("floating-nav-wrap");
  if (!wrap) return;
  navInitialized = true;

  const iconMap = {
    today: SVGS.tabToday,
    schedule: SVGS.tabSchedule,
    tasks: SVGS.tabTasks,
    subjects: SVGS.tabSubjects,
  };
  wrap.querySelectorAll("[data-tab]").forEach(btn => {
    const tab = btn.dataset.tab;
    btn.innerHTML = iconMap[tab] || "";
    btn.addEventListener("click", () => {
      if (state.route === "tabs" && state.tab === tab) return;
      state.route = "tabs";
      state.tab = tab;
      render();
    });
  });

  const centerAdd = document.getElementById("center-quick-add");
  if (centerAdd) {
    centerAdd.innerHTML = SVGS.plus;
    centerAdd.addEventListener("click", openQuickAddTaskSheet);
  }
}

function syncFloatingNav(show) {
  initPersistentNav();
  const wrap = document.getElementById("floating-nav-wrap");
  const slider = document.getElementById("pill-slider");
  if (!wrap) return;

  wrap.classList.toggle("visible", show);
  wrap.setAttribute("aria-hidden", show ? "false" : "true");

  if (show) {
    const slot = TAB_SLOTS[state.tab] ?? 0;
    if (slider) slider.style.setProperty("--active-slot", String(slot));
    wrap.querySelectorAll("[data-tab]").forEach(btn => {
      btn.classList.toggle("active", btn.dataset.tab === state.tab);
    });
  }
}

/* ---------- Renderers ---------- */

function render() {
  if (skipNextSave) {
    skipNextSave = false;
  } else {
    saveState();
  }
  applyTheme();
  clearTimeout(introTimer);
  const host = document.getElementById("screen-host") || document.getElementById("app-root");
  const prevScrollEl = host.querySelector(".screen-scroll");
  const prevScrollTop = prevScrollEl ? prevScrollEl.scrollTop : 0;

  let screenKey = "";
  let viewHtml = "";
  let showNav = false;

  if (!state.onboardingDone && !state.introPlayed) {
    screenKey = "intro";
    viewHtml = renderIntro();
  } else if (!state.onboardingDone) {
    screenKey = `onboarding-${state.onboardingStep}`;
    viewHtml = renderOnboarding();
  } else if (!state.walkthroughDone) {
    screenKey = `walkthrough-${state.walkthroughStep}`;
    viewHtml = renderWalkthrough();
  } else if (state.route === "settings") {
    screenKey = "settings";
    viewHtml = renderSettings();
  } else if (state.route === "widgets") {
    screenKey = "widgets";
    viewHtml = renderWidgets();
  } else {
    screenKey = `tab-${state.tab}`;
    showNav = true;
    let bodyHtml = "";
    if (state.tab === "today") bodyHtml = renderToday();
    if (state.tab === "schedule") bodyHtml = renderSchedule();
    if (state.tab === "tasks") bodyHtml = renderTasks();
    if (state.tab === "subjects") bodyHtml = renderSubjects();
    viewHtml = `<div class="screen-scroll" id="screen-scroll">${bodyHtml}</div>`;
  }

  const animate = screenKey !== lastScreenKey && screenKey !== "intro";
  host.innerHTML = `<div class="screen-view ${animate ? "animate-in" : ""}">${viewHtml}</div>`;

  if (screenKey === lastScreenKey && prevScrollTop > 0) {
    const nextScrollEl = host.querySelector(".screen-scroll");
    if (nextScrollEl) nextScrollEl.scrollTop = prevScrollTop;
  }
  lastScreenKey = screenKey;

  syncFloatingNav(showNav);

  if (screenKey === "intro") {
    let introDone = false;
    const finishIntro = () => {
      if (introDone) return;
      introDone = true;
      clearTimeout(introTimer);
      const el = document.getElementById("intro-screen");
      if (el) {
        el.classList.add("intro-leaving");
        setTimeout(() => {
          state.introPlayed = true;
          render();
        }, 230);
      } else {
        state.introPlayed = true;
        render();
      }
    };
    const introEl = document.getElementById("intro-screen");
    if (introEl) introEl.onclick = finishIntro;
    introTimer = setTimeout(finishIntro, 2400);
  } else if (screenKey.startsWith("onboarding-")) {
    bindOnboardingEvents();
  } else if (screenKey.startsWith("walkthrough-")) {
    bindWalkthroughEvents();
  } else if (screenKey === "settings") {
    bindSettingsEvents();
  } else if (screenKey === "widgets") {
    bindWidgetsEvents();
  } else {
    bindMainEvents();
  }
}

function renderIntro() {
  return `
    <div class="intro-screen" id="intro-screen" title="Tap to skip">
      <div class="intro-mark-wrap">
        <div class="intro-morph-core">
          <svg class="intro-bars-svg" viewBox="0 0 140 140" width="66" height="66" fill="none">
            <rect class="intro-sbar b1" x="22" y="28" width="76" height="22" rx="11" fill="#FFFFFF"/>
            <rect class="intro-sbar b2" x="42" y="59" width="76" height="22" rx="11" fill="#DCF473"/>
            <rect class="intro-sbar b3" x="22" y="90" width="54" height="22" rx="11" fill="#FFFFFF"/>
            <circle class="intro-dot" cx="105" cy="101" r="11" fill="#DCF473"/>
          </svg>
        </div>
      </div>
      <div class="intro-copy">
        <h1 class="intro-blur-title">
          <span class="intro-word w1">Meet</span>
          <span class="intro-word w2">Sked</span>
          <span class="intro-word w3">Tracker.</span>
        </h1>
        <p class="intro-sub-blur">Your school day, clearly organized.</p>
      </div>
    </div>
  `;
}

function renderWalkthrough() {
  const step = state.walkthroughStep || 0;
  const pages = [
    {
      kicker: "100% OFFLINE OCR",
      title: "Upload your COR",
      desc: "Drop a screenshot of your COR or class schedule. Sked Tracker reads subjects, days, times, and rooms locally so you can import them in one tap.",
      visual: `
        <div class="wt-card">
          <div class="wt-row-between">
            <strong>COR_2ndSem.png</strong>
            <span class="wt-lime-pill">3 detected</span>
          </div>
          <div class="wt-cor-row"><span class="wt-check">✓</span><div><strong>Web Development</strong><span>IS 204 · MWF 9:00 AM · Lab 302</span></div></div>
          <div class="wt-cor-row"><span class="wt-check">✓</span><div><strong>Database Systems</strong><span>IS 208 · TTh 1:00 PM · Room 204</span></div></div>
          <div class="wt-cor-row"><span class="wt-check">✓</span><div><strong>HCI Design</strong><span>IS 212 · MWF 3:00 PM · Room 108</span></div></div>
        </div>
      `,
    },
    {
      kicker: "LIVE SCHEDULE",
      title: "Always know what is next",
      desc: "Your Today screen shows your next class, compact exam countdown pills, and automatic reminders before class starts.",
      visual: `
        <div style="width:100%;display:flex;flex-direction:column;gap:10px;">
          <div class="wt-lime-card">
            <div class="wt-lime-sub">Up Next</div>
            <div class="wt-lime-big">in 15 min</div>
            <div class="wt-lime-title">Web Development</div>
            <div class="wt-lime-sub">9:00 AM - 10:30 AM · Lab 302</div>
          </div>
          <div class="wt-cd-pill"><span class="wt-lime-pill">4d left</span><strong>Midterm Exam</strong></div>
        </div>
      `,
    },
    {
      kicker: "TASKS & ATTENDANCE",
      title: "Track tasks and absences",
      desc: "Tap the center + button anytime for a quick task, and log Present, Late, or Absent per subject to watch your remaining absence limit.",
      visual: `
        <div class="wt-card">
          <div class="wt-row-between">
            <strong>Absences: 1 / 5</strong>
            <span class="wt-lime-pill">4 left</span>
          </div>
          <div class="wt-bar-track"><div class="wt-bar-fill" style="width:20%;"></div></div>
          <div class="wt-chips-3">
            <span class="lime">Present</span>
            <span>Late</span>
            <span class="danger">Absent</span>
          </div>
          <div class="wt-hint-row"><span class="wt-plus">+</span><span>Tap + in the bottom bar for instant tasks</span></div>
        </div>
      `,
    },
    {
      kicker: "WIDGETS & BACKUP",
      title: "Offline and ready to share",
      desc: "Add 6 home screen widgets, upload your profile picture in Settings, and share your class schedule file with classmates.",
      visual: `
        <div class="wt-widgets-2">
          <div class="wt-w-lime">
            <span>UP NEXT</span>
            <div><strong>in 15m</strong><small>Lab 302</small></div>
          </div>
          <div class="wt-w-dark">
            <span>6 WIDGETS</span>
            <div><strong>100%</strong><small>Offline & shareable</small></div>
          </div>
        </div>
      `,
    },
  ];
  const cur = pages[step] || pages[0];
  const isLast = step === pages.length - 1;

  return `
    <div class="wt-screen">
      <div class="wt-top">
        <span class="wt-counter">${step + 1} of ${pages.length}</span>
        <button type="button" class="wt-skip" id="wt-skip">Skip</button>
      </div>
      <div class="wt-body">
        ${cur.visual}
        <span class="wt-kicker">${cur.kicker}</span>
        <h1 class="wt-title">${cur.title}</h1>
        <p class="wt-desc">${cur.desc}</p>
      </div>
      <div class="wt-foot">
        <div class="wt-dots">
          ${pages.map((_, idx) => `<button type="button" class="wt-dot ${idx === step ? "active" : ""}" data-wt-dot="${idx}" aria-label="Slide ${idx + 1}"></button>`).join("")}
        </div>
        <div class="wt-actions">
          ${step > 0 ? `<button type="button" class="wt-back" id="wt-back">Back</button>` : ""}
          <button type="button" class="btn-lime" id="wt-next">${isLast ? "Start using Sked Tracker" : "Next"}</button>
        </div>
      </div>
    </div>
  `;
}

function bindWalkthroughEvents() {
  let finishing = false;
  const finish = () => {
    if (finishing) return;
    finishing = true;
    const screen = document.querySelector(".wt-screen");
    if (screen) {
      screen.classList.add("wt-exit");
      setTimeout(() => {
        state.walkthroughDone = true;
        state.walkthroughStep = 0;
        state.route = "tabs";
        render();
      }, 240);
    } else {
      state.walkthroughDone = true;
      state.walkthroughStep = 0;
      state.route = "tabs";
      render();
    }
  };
  const skipBtn = document.getElementById("wt-skip");
  if (skipBtn) skipBtn.onclick = finish;

  const backBtn = document.getElementById("wt-back");
  if (backBtn) backBtn.onclick = () => { state.walkthroughStep = Math.max(0, state.walkthroughStep - 1); render(); };

  const nextBtn = document.getElementById("wt-next");
  if (nextBtn) {
    nextBtn.onclick = () => {
      if (state.walkthroughStep < 3) {
        state.walkthroughStep += 1;
        render();
      } else {
        finish();
      }
    };
  }

  document.querySelectorAll("[data-wt-dot]").forEach(btn => {
    btn.onclick = () => {
      state.walkthroughStep = Number(btn.dataset.wtDot) || 0;
      render();
    };
  });
}

function renderOnboarding() {
  const step = state.onboardingStep;
  const previewName = state.profile.name.trim() || "Al-dison Ahadain";
  let stepBody = "";

  if (step === 0) {
    stepBody = `
      <h1 class="ob-title">Stay ahead of every class and deadline.</h1>
      <p class="ob-sub">First, what should we call you? We will use this for your daily greeting.</p>
      <div class="greeting-preview-card">
        <div class="greeting-preview-avatar" id="ob-preview-avatar">${initialsOf(previewName)}</div>
        <div>
          <div class="sal">${greetingFor(state.timeOfDay)}</div>
          <div class="who" id="ob-preview-name">${esc(previewName)}</div>
        </div>
      </div>
      <div class="field-label">Your name</div>
      <div class="input-card">
        <input id="ob-name-input" type="text" placeholder="e.g. Al-dison Ahadain" value="${esc(state.profile.name)}" autocomplete="off" />
      </div>
    `;
  } else if (step === 1) {
    stepBody = `
      <h1 class="ob-title">Set up your school week.</h1>
      <p class="ob-sub">Works for junior high, senior high, and any college course.</p>
      <div class="group-card" style="padding:14px;">
        <div class="field-label" style="margin-left:0;margin-bottom:12px;">Active school days</div>
        <div class="day-strip" style="margin-bottom:0;">
          ${DAYS.map((d, i) => {
            const num = i + 1;
            const active = state.profile.schoolDays.includes(num);
            return `<div class="day-item"><button type="button" class="day-circle ${active ? "active" : ""}" data-ob-day="${num}">${d.slice(0, 2)}</button></div>`;
          }).join("")}
        </div>
      </div>
      <div class="field-label">Grade or current term</div>
      <div class="input-card">
        <input id="ob-sem-input" type="text" placeholder="e.g. Grade 9 or 2nd Sem 2026" value="${esc(state.profile.semester)}" />
      </div>
    `;
  } else {
    const samplePreview = [
      { cat: "math", title: "Mathematics", sub: "MATH 101 · Room 204", tag: "Math" },
      { cat: "science", title: "General Science", sub: "SCI 102 · Lab 3", tag: "Science" },
      { cat: "languages", title: "English & Literature", sub: "ENG 101 · Room 108", tag: "Languages" },
      { cat: "social", title: "World History", sub: "HIST 105 · Room 310", tag: "Social" },
    ];
    stepBody = `
      <h1 class="ob-title">Flexible categories for any student.</h1>
      <p class="ob-sub">Math, Science, Languages, Social, Arts, Tech, PE, and General. Each comes with its own SVG icon.</p>
      <div class="group-card">
        ${samplePreview.map(item => `
          <div class="list-row" style="cursor:default;">
            <div class="svg-tile">${SVGS[item.cat]}</div>
            <div class="row-main">
              <div class="row-title">${item.title}</div>
              <div class="row-sub">${item.sub}</div>
            </div>
            <span class="hero-pill-soft">${item.tag}</span>
          </div>
        `).join("")}
      </div>
      <div class="switch-row" id="ob-sample-toggle">
        <div>
          <div class="switch-title">Pre-load sample classes and tasks</div>
          <div class="switch-sub">Recommended so you can explore right away.</div>
        </div>
        <div class="switch-pill ${state.profile.loadExamples ? "on" : ""}"></div>
      </div>
    `;
  }

  return `
    <div class="onboarding">
      <div class="ob-top">
        <div class="ob-brand">
          <img src="./icon.svg" alt="Sked Tracker" width="36" height="36" style="border-radius:10px;display:block;" />
          <div>
            <div class="ob-name">${APP_NAME}</div>
            <div class="ob-tag">Schedule & Tasks</div>
          </div>
        </div>
        <div class="step-dots">
          <span class="${step === 0 ? "active" : ""}"></span>
          <span class="${step === 1 ? "active" : ""}"></span>
          <span class="${step === 2 ? "active" : ""}"></span>
        </div>
      </div>
      <div class="ob-body">${stepBody}</div>
      <div class="ob-footer">
        ${step > 0 ? `<button type="button" class="btn-text" id="ob-back">Back</button>` : ""}
        <button type="button" class="btn-primary" id="ob-next" ${step === 0 && !state.profile.name.trim() ? "disabled" : ""}>
          ${step < 2 ? "Continue" : "Get Started"}
        </button>
      </div>
    </div>
  `;
}

function renderSettings() {
  const doneCount = state.tasks.filter(t => t.done).length;
  const taskCount = state.tasks.length;
  const subjCount = state.subjects.length;
  const avatarUrl = sanitizeAvatarDataUrl(state.profile.avatarDataUrl);

  return `
    <div class="top-nav-bar">
      <button type="button" class="icon-circle-btn" id="settings-back" style="width:36px;height:36px;">${SVGS.back}</button>
      <span class="top-nav-title">Settings</span>
      <button type="button" class="nav-action" id="settings-save">Save</button>
    </div>

    <div class="screen-scroll" style="padding-bottom:36px;">
      <div class="section-head">Appearance</div>
      <div class="group-card">
        <div class="list-row" id="settings-dark-toggle">
          <div class="row-main">
            <div class="row-title">Dark mode</div>
            <div class="row-sub">${state.darkMode ? "Dark obsidian with white text" : "Light monochrome with charcoal text"}</div>
          </div>
          <div class="switch-pill ${state.darkMode ? "on" : ""}"></div>
        </div>
      </div>

      <div class="section-head">Home Screen</div>
      <div class="group-card">
        <div class="list-row" id="settings-open-widgets">
          <div class="svg-tile sm">${SVGS.widgets}</div>
          <div class="row-main">
            <div class="row-title">Home Screen Widgets (6 sizes)</div>
            <div class="row-sub">Interactive 2×1, 2×2, 4×2, and 4×4 preview</div>
          </div>
          <div class="row-chevron">${SVGS.chevronRight}</div>
        </div>
      </div>

      <div class="section-head">Profile</div>
      <div class="group-card">
        <div class="profile-photo-row">
          <div class="profile-avatar-lg" id="settings-avatar-preview" title="${avatarUrl ? "Change profile picture" : "Upload profile picture"}">
            ${avatarUrl ? `<img src="${esc(avatarUrl)}" alt="Profile" />` : initialsOf(state.profile.name)}
          </div>
          <div class="row-main">
            <div class="row-title">Profile picture</div>
            <div class="row-sub">${avatarUrl ? "Tap to change your photo" : "Add a photo for your greeting"}</div>
          </div>
          <div class="profile-photo-actions">
            <button type="button" class="avatar-action-btn" id="settings-avatar-upload">${avatarUrl ? "Change" : "Upload"}</button>
            ${avatarUrl ? `<button type="button" class="avatar-remove-btn" id="settings-avatar-remove">Remove</button>` : ""}
          </div>
        </div>
      </div>
      <div class="input-card">
        <input id="settings-name" type="text" placeholder="Your name (e.g. Al-dison Ahadain)" value="${esc(state.profile.name)}" />
        <div style="height:1px;background:var(--border);margin-left:16px;"></div>
        <input id="settings-sem" type="text" placeholder="Grade or term (e.g. Grade 9 or 2nd Sem)" value="${esc(state.profile.semester)}" />
      </div>

      <div class="section-head">Backup & Share</div>
      <div class="group-card">
        <div class="list-row" id="backup-export-full">
          <div class="svg-tile sm">${SVGS.download}</div>
          <div class="row-main">
            <div class="row-title">Export full backup</div>
            <div class="row-sub">Download profile, classes, tasks & attendance as JSON</div>
          </div>
          <div class="row-chevron">${SVGS.chevronRight}</div>
        </div>
        <div class="list-row" id="backup-export-schedule">
          <div class="svg-tile sm">${SVGS.share}</div>
          <div class="row-main">
            <div class="row-title">Share class schedule</div>
            <div class="row-sub">Export subjects & class times only for classmates</div>
          </div>
          <div class="row-chevron">${SVGS.chevronRight}</div>
        </div>
        <div class="list-row" id="backup-import">
          <div class="svg-tile sm">${SVGS.upload}</div>
          <div class="row-main">
            <div class="row-title">Import backup or schedule</div>
            <div class="row-sub">Restore a JSON backup or add a shared schedule</div>
          </div>
          <div class="row-chevron">${SVGS.chevronRight}</div>
        </div>
      </div>

      <div class="section-head">Data & Privacy</div>
      <div class="group-card">
        <div class="list-row" id="data-clear-done">
          <div class="row-main">
            <div class="row-title">Clear completed tasks</div>
            <div class="row-sub">${doneCount ? `${doneCount} completed ${doneCount === 1 ? "task" : "tasks"}` : "No completed tasks to remove"}</div>
          </div>
          <div class="row-chevron">${SVGS.chevronRight}</div>
        </div>
        <div class="list-row" id="data-delete-tasks">
          <div class="row-main">
            <div class="row-title">Delete all tasks</div>
            <div class="row-sub">${taskCount ? `Remove all ${taskCount} ${taskCount === 1 ? "task" : "tasks"}, keep subjects` : "Task list is already empty"}</div>
          </div>
          <div class="row-chevron">${SVGS.chevronRight}</div>
        </div>
        <div class="list-row" id="data-delete-subjects">
          <div class="row-main">
            <div class="row-title">Delete all subjects & schedule</div>
            <div class="row-sub">${subjCount ? `Remove ${subjCount} ${subjCount === 1 ? "subject" : "subjects"} and class times` : "No subjects saved"}</div>
          </div>
          <div class="row-chevron">${SVGS.chevronRight}</div>
        </div>
        <div class="list-row" id="data-delete-all">
          <div class="icon-tile-danger">${SVGS.trash}</div>
          <div class="row-main">
            <div class="row-title danger">Delete all my data</div>
            <div class="row-sub">Reset app storage, profile, classes, and tasks</div>
          </div>
          <div class="row-chevron">${SVGS.chevronRight}</div>
        </div>
      </div>

      <div class="section-head">About</div>
      <div class="about-card">
        <div class="about-top">
          <div class="about-wordmark">
            <div class="about-badge">${SVGS.brandMark}</div>
            <div class="about-app-name">${APP_NAME}</div>
          </div>
          <span class="version-pill">Version ${APP_VERSION}</span>
        </div>
        <div class="about-divider"></div>
        <div class="about-credit">Developed by Al-dison Ahadain</div>
        <div class="about-privacy">
          ${SVGS.lock}
          <span>All your classes and tasks stay stored locally on your device.</span>
        </div>
      </div>
    </div>
  `;
}

function renderWidgets() {
  const sessions = getAllSessions();
  const nextItem = sessions[0] || null;
  const openTasks = state.tasks.filter(t => !t.done);
  const doneTasks = state.tasks.filter(t => t.done);
  const totalTasks = state.tasks.length;
  const pct = totalTasks ? Math.round((doneTasks.length / totalTasks) * 100) : 0;

  // SVG progress ring geometry (r=22, circumference=138.23)
  const r = 22;
  const circ = 2 * Math.PI * r;
  const dashOffset = circ * (1 - pct / 100);

  const checklistTasks = getWidgetTasks(3);
  const dashClasses = state.subjects.slice(0, 3);
  const timelineItems = sessions.slice(0, 3);
  const topOpenTask = openTasks[0] || null;

  return `
    <div class="top-nav-bar">
      <button type="button" class="icon-circle-btn" id="widgets-back" style="width:36px;height:36px;">${SVGS.back}</button>
      <span class="top-nav-title">Widgets</span>
      <button type="button" class="icon-circle-btn" id="widgets-theme-toggle" style="width:36px;height:36px;" title="Toggle Light / Dark">
        ${state.darkMode ? SVGS.sun : SVGS.moon}
      </button>
    </div>

    <div class="screen-scroll" style="padding-bottom:34px;">
      <p class="widgets-intro">6 live Home Screen widgets powered by your classes and tasks. Tap tasks on the checklists to test live sync.</p>

      <div class="widget-wallpaper">
        <!-- 1. Compact Pill (2x1) -->
        <div class="widget-section-bar">
          <span class="widget-size-tag">2×1 · Compact Pill</span>
          <span class="widget-size-caption">Half-width glance</span>
        </div>
        <div class="widget-grid">
          <div class="w-card w-lime-surface w-pill">
            <div class="w-pill-top">
              <span class="w-kicker">UP NEXT</span>
              <span style="width:7px;height:7px;border-radius:50%;background:var(--lime-ink);opacity:0.7;"></span>
            </div>
            <div class="w-pill-time">${nextItem ? "in 25 min" : "Free"}</div>
            <div class="w-pill-subj">${esc(nextItem ? nextItem.subject.name : "No upcoming class")}</div>
          </div>
          <div class="w-home-icons" aria-hidden="true">
            <div class="w-faux-app">
              ${SVGS.tabSchedule}
              <span>Calendar</span>
            </div>
            <div class="w-faux-app">
              ${SVGS.tabTasks}
              <span>Notes</span>
            </div>
          </div>
        </div>

        <!-- 2 & 3. Square Tiles (2x2 side-by-side) -->
        <div class="widget-section-bar">
          <span class="widget-size-tag">2×2 · Square Tiles</span>
          <span class="widget-size-caption">Up Next & Progress</span>
        </div>
        <div class="widget-grid">
          <!-- 2. Up Next Square (2x2) -->
          <div class="w-card w-lime-surface w-square-lime">
            <div class="w-sq-top">
              <span class="w-kicker">UP NEXT</span>
              <div class="w-lime-icon">${nextItem ? (SVGS[nextItem.subject.category] || SVGS.general) : SVGS.general}</div>
            </div>
            <div class="w-sq-mid">
              <div class="w-sq-countdown">${nextItem ? "in 25 min" : "All clear"}</div>
            </div>
            <div class="w-sq-foot">
              <div class="w-sq-subj">${esc(nextItem ? nextItem.subject.name : "No classes")}</div>
              <div class="w-sq-room">${esc(nextItem ? [nextItem.subject.room || "TBA", fmtTime(nextItem.start)].join(" · ") : "Enjoy your break")}</div>
            </div>
          </div>

          <!-- 3. Task Progress Square (2x2) -->
          <div class="w-card w-mono-surface w-square-progress">
            <div class="w-prog-top">
              <div class="w-ring-wrap">
                <svg class="w-ring-svg" viewBox="0 0 54 54">
                  <circle class="w-ring-track" cx="27" cy="27" r="${r}"></circle>
                  <circle class="w-ring-fill" cx="27" cy="27" r="${r}" stroke-dasharray="${circ.toFixed(2)}" stroke-dashoffset="${dashOffset.toFixed(2)}"></circle>
                </svg>
                <span class="w-ring-pct">${pct}%</span>
              </div>
              <div class="w-prog-nums">
                <div class="w-prog-open">${openTasks.length}</div>
                <div class="w-prog-lbl">open</div>
                <div class="w-prog-done">${doneTasks.length} done</div>
              </div>
            </div>
            <div class="w-prog-foot">
              <div class="w-prog-next-lbl">${topOpenTask ? "Top task" : "Status"}</div>
              <div class="w-prog-top-task">
                <span class="w-lime-dot"></span>
                <span>${esc(topOpenTask ? topOpenTask.title : "All tasks done")}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 4. Today's Split Timeline (4x2) -->
        <div class="widget-section-bar">
          <span class="widget-size-tag">4×2 · Today's Split Timeline</span>
          <span class="widget-size-caption">Next + Schedule</span>
        </div>
        <div class="widget-grid">
          <div class="w-card w-mono-surface w-split">
            <div class="w-lime-surface w-split-left">
              <div class="w-sq-top">
                <span class="w-kicker">UP NEXT</span>
                <div class="w-lime-icon" style="width:26px;height:26px;">${nextItem ? (SVGS[nextItem.subject.category] || SVGS.general) : SVGS.general}</div>
              </div>
              <div>
                <div class="w-split-time">${nextItem ? "in 25 min" : "Free"}</div>
              </div>
              <div>
                <div class="w-sq-subj">${esc(nextItem ? nextItem.subject.name : "No classes")}</div>
                <div class="w-sq-room">${esc(nextItem ? (nextItem.subject.room || "TBA") : "Add in Subjects")}</div>
              </div>
            </div>
            <div class="w-split-right">
              <div class="w-tl-head">Today's Timeline</div>
              <div class="w-tl-list">
                ${timelineItems.length ? timelineItems.map((item, idx) => `
                  <div class="w-tl-item ${idx === 0 ? "first" : ""}">
                    <span class="w-tl-rail"></span>
                    <div class="w-tl-info">
                      <div class="w-tl-name">${esc(item.subject.name)}</div>
                    </div>
                    <span class="w-tl-clock">${fmtTime(item.start).replace(" AM", "a").replace(" PM", "p")}</span>
                  </div>
                `).join("") : `
                  <div class="w-empty-inline" style="padding:10px 0;">No classes scheduled</div>
                `}
              </div>
            </div>
          </div>
        </div>

        <!-- 5. Due Soon Checklist (4x2) -->
        <div class="widget-section-bar">
          <span class="widget-size-tag">4×2 · Due Soon Checklist</span>
          <span class="widget-size-caption">Interactive</span>
        </div>
        <div class="widget-grid">
          <div class="w-card w-mono-surface w-checklist">
            <div class="w-head-row">
              <div class="w-card-title">Due Soon</div>
              <span class="w-lime-badge">${openTasks.length} ${openTasks.length === 1 ? "task" : "tasks"}</span>
            </div>
            <div class="w-task-list">
              ${checklistTasks.length ? checklistTasks.map(t => `
                <div class="w-task-row" data-widget-toggle-task="${t.id}">
                  <span class="w-check ${t.done ? "done" : ""}">${t.done ? SVGS.check : ""}</span>
                  <span class="w-task-text ${t.done ? "done" : ""}">${esc(t.title)}</span>
                  ${dueText(t.dueOffset) ? `<span class="w-task-due">${dueText(t.dueOffset).replace("Due ", "")}</span>` : ""}
                </div>
              `).join("") : `
                <div class="w-empty-inline">
                  <span>All caught up. No pending tasks.</span>
                  <button type="button" class="w-mini-btn" data-widget-add-task>+ Add</button>
                </div>
              `}
            </div>
          </div>
        </div>

        <!-- 6. Full Study Dashboard (4x4) -->
        <div class="widget-section-bar">
          <span class="widget-size-tag">4×4 · Full Study Dashboard</span>
          <span class="widget-size-caption">Complete overview</span>
        </div>
        <div class="widget-grid">
          <div class="w-card w-mono-surface w-dashboard">
            <div class="w-lime-surface w-dash-hero">
              <div class="w-dash-hero-left">
                <span class="w-kicker">UP NEXT</span>
                <div class="w-dash-countdown">${nextItem ? "in 25 min" : "No classes today"}</div>
                <div class="w-dash-subj">${esc(nextItem ? nextItem.subject.name : "Your schedule is clear")}</div>
                <div class="w-dash-meta">${nextItem ? `${fmtTime(nextItem.start)} - ${fmtTime(nextItem.end)} · ${esc(nextItem.subject.room || "TBA")}` : "Add classes in Subjects tab"}</div>
              </div>
              <div class="w-lime-icon" style="width:38px;height:38px;flex-shrink:0;position:relative;z-index:1;">
                ${nextItem ? (SVGS[nextItem.subject.category] || SVGS.general) : SVGS.general}
              </div>
            </div>

            <div class="w-dash-body">
              <div>
                <div class="w-dash-sec-label">
                  <span>Today's Classes</span>
                  <span>${state.subjects.length}</span>
                </div>
                <div class="w-dash-classes">
                  ${dashClasses.length ? dashClasses.map(s => {
                    const sess = (s.sessions && s.sessions[0]) || { start: 540 };
                    return `
                      <div class="w-dash-class-row">
                        <div class="w-dash-class-icon">${SVGS[s.category] || SVGS.general}</div>
                        <div class="w-dash-class-main">
                          <div class="w-dash-class-name">${esc(s.name)}</div>
                          <div class="w-dash-class-room">${esc([s.code, s.room].filter(Boolean).join(" · ") || "Scheduled")}</div>
                        </div>
                        <span class="w-dash-class-time">${fmtTime(sess.start)}</span>
                      </div>
                    `;
                  }).join("") : `
                    <div class="w-empty-inline" style="padding:4px 0;">No classes added yet</div>
                  `}
                </div>
              </div>

              <div>
                <div class="w-dash-sec-label">
                  <span>Priority Tasks</span>
                  <span>${openTasks.length} open</span>
                </div>
                <div class="w-task-list">
                  ${checklistTasks.length ? checklistTasks.map(t => `
                    <div class="w-task-row" data-widget-toggle-task="${t.id}">
                      <span class="w-check ${t.done ? "done" : ""}">${t.done ? SVGS.check : ""}</span>
                      <span class="w-task-text ${t.done ? "done" : ""}">${esc(t.title)}</span>
                      ${dueText(t.dueOffset) ? `<span class="w-task-due">${dueText(t.dueOffset).replace("Due ", "")}</span>` : ""}
                    </div>
                  `).join("") : `
                    <div class="w-empty-inline" style="padding:4px 0;">
                      <span>All priority tasks complete</span>
                      <button type="button" class="w-mini-btn" data-widget-add-task>+ Add</button>
                    </div>
                  `}
                </div>
              </div>

              <div class="w-dash-footer">
                <div class="w-bar-meta">
                  <span>Task Progress</span>
                  <strong>${doneTasks.length} of ${totalTasks} done (${pct}%)</strong>
                </div>
                <div class="w-bar-track">
                  <div class="w-bar-fill" style="width:${pct}%;"></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `;
}

function renderToday() {
  const name = state.profile.name.trim() || "Student";
  const avatarUrl = sanitizeAvatarDataUrl(state.profile.avatarDataUrl);
  const nextItem = getNextSession();
  const openTasks = state.tasks.filter(t => !t.done);
  const nextTasks = nextItem ? openTasks.filter(t => t.subjectId === nextItem.subject.id) : [];
  const unreadCount = getUnreadNotificationCount();
  const countdowns = getCountdownTasks();

  const filteredSubjects = state.activeCategoryFilter
    ? state.subjects.filter(s => s.category === state.activeCategoryFilter)
    : state.subjects;

  return `
    <div class="greeting-header">
      <div class="greeting-left">
        <button type="button" class="avatar-circle" id="today-avatar-btn" title="Profile & Settings" aria-label="Profile & Settings">
          ${avatarUrl ? `<img src="${esc(avatarUrl)}" class="avatar-img" alt="" />` : initialsOf(name)}
        </button>
        <div style="min-width:0;">
          <div class="greeting-sal">${greetingFor(state.timeOfDay)}</div>
          <div class="greeting-name">${esc(name)}</div>
        </div>
      </div>
      <div class="header-actions">
        <button type="button" class="widgets-pill-btn" id="open-widgets" title="Preview 6 Widgets">
          <span class="widgets-pill-dot"></span>
          <span>Widgets</span>
        </button>
        <button type="button" class="icon-circle-btn" id="open-notifications" title="Notifications" aria-label="Notifications">
          ${SVGS.bell}
          ${unreadCount > 0 ? `<span class="notif-dot-badge" aria-label="${unreadCount} unread"></span>` : ""}
        </button>
        <button type="button" class="icon-circle-btn" id="open-settings" title="Settings" aria-label="Settings">${SVGS.settings}</button>
      </div>
    </div>

    ${nextItem ? `
      <div class="hero-card">
        <div class="hero-top">
          <span class="hero-label">Up Next</span>
          <div class="hero-icon-box">${SVGS[nextItem.subject.category] || SVGS.general}</div>
        </div>
        <div class="hero-countdown">in 25 min</div>
        <div class="hero-subject">${esc(nextItem.subject.name)}</div>
        <div class="hero-meta">${fmtTime(nextItem.start)} - ${fmtTime(nextItem.end)} · ${esc(nextItem.subject.room || "TBA")} · ${esc(nextItem.subject.professor || "")}</div>
        ${nextTasks.length ? `
          <div class="hero-divider"></div>
          <div class="hero-task-label">For this class</div>
          ${nextTasks.slice(0, 3).map(t => `
            <div class="hero-task-item">
              <span class="hero-task-dot"></span>
              <span class="hero-task-title">${esc(t.title)}</span>
              ${dueText(t.dueOffset) ? `<span class="hero-task-due">${dueText(t.dueOffset)}</span>` : ""}
            </div>
          `).join("")}
        ` : ""}
      </div>
    ` : `
      <div class="group-card empty-box">
        <h3>No classes yet</h3>
        <p>Open the Subjects tab to add your first class, or tap + in the floating bar to add a task.</p>
      </div>
    `}

    ${countdowns.length ? `
      <div class="countdown-pill-strip">
        ${countdowns.map(t => {
          const days = t.dueOffset;
          const badgeCls = days < 0 ? "overdue" : "";
          const compactLabel = days < 0 ? `${Math.abs(days)}d late` : days === 0 ? "Today" : days === 1 ? "Tomorrow" : `${days}d left`;
          return `
            <button type="button" class="countdown-pill" data-open-task="${t.id}">
              <span class="countdown-pill-tag ${badgeCls}">${esc(compactLabel)}</span>
              <span class="countdown-pill-title">${esc(t.title)}</span>
            </button>
          `;
        }).join("")}
      </div>
    ` : ""}

    ${filteredSubjects.length ? `
      <div class="section-head">${state.activeCategoryFilter ? "Filtered Classes" : "Today's Classes"}</div>
      <div class="group-card">
        ${filteredSubjects.map(s => {
          const sess = s.sessions[0] || { start: 540, end: 630 };
          return `
            <div class="list-row" data-open-subject="${s.id}">
              <div class="svg-tile">${SVGS[s.category] || SVGS.general}</div>
              <div class="row-main">
                <div class="row-title">${esc(s.name)}</div>
                <div class="row-sub">${esc([s.code, s.room].filter(Boolean).join(" · "))}</div>
              </div>
              <div class="row-right">
                <div class="row-time">${fmtTime(sess.start)}</div>
                <div class="row-end">${fmtTime(sess.end)}</div>
              </div>
            </div>
          `;
        }).join("")}
      </div>
    ` : state.activeCategoryFilter ? `
      <div class="group-card empty-box" style="padding:20px;">
        <p>No classes in this category yet. Tap the category again to show all.</p>
      </div>
    ` : ""}

    <div class="section-head">Categories</div>
    <div class="cat-strip">
      ${CATEGORIES.map(c => `
        <div class="cat-card ${state.activeCategoryFilter === c.id ? "active" : ""}" data-cat-filter="${c.id}">
          <div class="cat-card-icon">${SVGS[c.id]}</div>
          <span>${c.label}</span>
        </div>
      `).join("")}
    </div>

    ${openTasks.length ? `
      <div class="section-head">Due Soon</div>
      <div class="group-card">
        ${openTasks.slice(0, 4).map(t => renderTaskRow(t)).join("")}
      </div>
    ` : ""}
  `;
}

function renderSchedule() {
  const markedDays = new Set();
  const entries = [];
  state.subjects.forEach(s => {
    s.sessions.forEach(sess => {
      markedDays.add(sess.day);
      if (sess.day === state.selectedDay) entries.push({ ...sess, subject: s });
    });
  });
  entries.sort((a, b) => a.start - b.start);

  return `
    <div class="page-title">Schedule</div>
    <div class="day-strip">
      ${DAYS.map((d, i) => {
        const num = i + 1;
        return `
          <div class="day-item">
            <button type="button" class="day-circle ${state.selectedDay === num ? "active" : ""}" data-sched-day="${num}">${d}</button>
            <span class="day-dot ${markedDays.has(num) ? "has" : ""}"></span>
          </div>
        `;
      }).join("")}
    </div>

    <div class="section-head">${DAYS[state.selectedDay - 1]}</div>
    ${entries.length ? `
      <div class="group-card">
        ${entries.map(e => `
          <div class="list-row" data-open-subject="${e.subject.id}">
            <div class="svg-tile">${SVGS[e.subject.category] || SVGS.general}</div>
            <div class="row-main">
              <div class="row-title">${esc(e.subject.name)}</div>
              <div class="row-sub">${esc([e.subject.code, e.subject.room].filter(Boolean).join(" · "))}</div>
            </div>
            <div class="row-right">
              <div class="row-time">${fmtTime(e.start)}</div>
              <div class="row-end">${fmtTime(e.end)}</div>
            </div>
          </div>
        `).join("")}
      </div>
    ` : `
      <div class="group-card empty-box">
        <h3>No classes on ${DAYS[state.selectedDay - 1]}</h3>
        <p>Add class times inside any subject in the Subjects tab.</p>
      </div>
    `}
  `;
}

function renderTasks() {
  const visible = state.tasks.filter(t => t.done === state.taskFilterDone);
  return `
    <div class="page-header-row">
      <div class="page-title">Tasks</div>
      <button type="button" class="lime-action-pill" id="open-new-task-detailed">
        ${SVGS.plus}<span>New Task</span>
      </button>
    </div>
    <div class="segmented">
      <button type="button" class="${!state.taskFilterDone ? "active" : ""}" data-task-seg="todo">To do</button>
      <button type="button" class="${state.taskFilterDone ? "active" : ""}" data-task-seg="done">Done</button>
    </div>
    ${visible.length ? `
      <div class="group-card">
        ${visible.map(t => renderTaskRow(t)).join("")}
      </div>
    ` : `
      <div class="group-card empty-box">
        <h3>${state.taskFilterDone ? "Nothing done yet" : "All clear"}</h3>
        <p>${state.taskFilterDone ? "Checked-off tasks appear here." : "Tap + New Task above or the center + button in the floating bar to add a task."}</p>
      </div>
    `}
  `;
}

function renderTaskRow(t) {
  const subj = state.subjects.find(s => s.id === t.subjectId);
  const kindObj = TASK_KINDS.find(k => k.id === t.kind) || TASK_KINDS[0];
  const due = dueText(t.dueOffset);
  const parts = [subj ? subj.name : null, kindObj.label, due].filter(Boolean);
  const noteTrimmed = t.notes ? t.notes.trim() : "";
  return `
    <div class="list-row" data-open-task="${t.id}">
      <button type="button" class="check-btn ${t.done ? "done" : ""}" data-toggle-task="${t.id}" aria-label="Toggle task">
        ${t.done ? SVGS.check : ""}
      </button>
      <div class="row-main">
        <div class="row-title ${t.done ? "done" : ""}">${t.pinned && !t.done ? `<span class="task-pin-dot" title="Pinned countdown"></span>` : ""}${esc(t.title)}</div>
        <div class="row-sub">${esc(parts.join(" · "))}</div>
        ${noteTrimmed ? `<div class="row-note-preview">${esc(noteTrimmed)}</div>` : ""}
      </div>
      <div class="svg-tile sm">${SVGS[t.kind] || SVGS.assignment}</div>
    </div>
  `;
}

function renderSubjects() {
  return `
    <div class="page-header-row">
      <div class="page-title">Subjects</div>
      <button type="button" class="lime-action-pill" id="open-add-subject">
        ${SVGS.plus}<span>Add Subject</span>
      </button>
    </div>
    ${state.subjects.length ? `
      <div class="group-card">
        ${state.subjects.map(s => {
          const daysStr = s.sessions.map(x => DAYS[x.day - 1]).join(", ") || "No class times";
          const att = getAttendanceStats(s);
          return `
            <div class="list-row" data-open-subject="${s.id}">
              <div class="svg-tile">${SVGS[s.category] || SVGS.general}</div>
              <div class="row-main">
                <div class="row-title">${esc(s.name)}</div>
                <div class="row-sub">${esc([s.code, daysStr].filter(Boolean).join(" · "))}</div>
              </div>
              ${att.absent > 0 ? `<span class="abs-badge ${att.remaining <= 1 ? "danger" : ""}">${att.absent}/${att.max} abs</span>` : ""}
              <div class="row-right">
                <div class="row-end">${esc(s.room || "")}</div>
              </div>
              <div class="row-chevron">${SVGS.chevronRight}</div>
            </div>
          `;
        }).join("")}
      </div>
    ` : `
      <div class="group-card empty-box">
        <h3>No subjects yet</h3>
        <p>Tap + Add Subject above to build your class schedule.</p>
      </div>
    `}
  `;
}

/* ---------- Events ---------- */

function bindOnboardingEvents() {
  const nameInput = document.getElementById("ob-name-input");
  const nextBtn = document.getElementById("ob-next");
  if (nameInput) {
    nameInput.focus();
    nameInput.addEventListener("input", e => {
      state.profile.name = e.target.value;
      const shown = state.profile.name.trim() || "Al-dison Ahadain";
      const preview = document.getElementById("ob-preview-name");
      const av = document.getElementById("ob-preview-avatar");
      if (preview) preview.textContent = shown;
      if (av) av.textContent = initialsOf(shown);
      if (nextBtn) nextBtn.disabled = !state.profile.name.trim();
    });
    nameInput.addEventListener("keydown", e => {
      if (e.key === "Enter" && state.profile.name.trim()) nextBtn.click();
    });
  }

  const semInput = document.getElementById("ob-sem-input");
  if (semInput) semInput.addEventListener("input", e => { state.profile.semester = e.target.value; });

  document.querySelectorAll("[data-ob-day]").forEach(btn => {
    btn.addEventListener("click", () => {
      const d = Number(btn.dataset.obDay);
      const set = new Set(state.profile.schoolDays);
      if (set.has(d) && set.size > 1) set.delete(d); else set.add(d);
      state.profile.schoolDays = [...set].sort((a, b) => a - b);
      render();
    });
  });

  const sampleToggle = document.getElementById("ob-sample-toggle");
  if (sampleToggle) {
    sampleToggle.addEventListener("click", () => {
      state.profile.loadExamples = !state.profile.loadExamples;
      render();
    });
  }

  const backBtn = document.getElementById("ob-back");
  if (backBtn) backBtn.addEventListener("click", () => { state.onboardingStep -= 1; render(); });

  if (nextBtn) {
    nextBtn.addEventListener("click", () => {
      if (state.onboardingStep < 2) {
        state.onboardingStep += 1;
        render();
      } else {
        state.onboardingDone = true;
        state.walkthroughDone = false;
        state.walkthroughStep = 0;
        state.route = "tabs";
        if (state.profile.loadExamples && state.subjects.length === 0) {
          const seeded = seedExamples(state.profile.schoolDays);
          state.subjects = seeded.subjects;
          state.tasks = seeded.tasks;
        }
        render();
        showToast(`Welcome, ${state.profile.name.trim()}`);
      }
    });
  }
}

function bindSettingsEvents() {
  document.getElementById("settings-back").onclick = () => {
    state.route = "tabs";
    render();
  };
  document.getElementById("settings-dark-toggle").onclick = () => {
    const nameEl = document.getElementById("settings-name");
    const semEl = document.getElementById("settings-sem");
    if (nameEl && nameEl.value.trim()) state.profile.name = nameEl.value.trim();
    if (semEl && semEl.value.trim()) state.profile.semester = semEl.value.trim();
    state.darkMode = !state.darkMode;
    render();
  };
  document.getElementById("settings-open-widgets").onclick = () => {
    widgetsReturnRoute = "settings";
    state.route = "widgets";
    render();
  };
  document.getElementById("settings-save").onclick = () => {
    const n = document.getElementById("settings-name").value.trim();
    const sem = document.getElementById("settings-sem").value.trim();
    if (n) state.profile.name = n;
    if (sem) state.profile.semester = sem;
    state.route = "tabs";
    render();
    showToast("Settings saved");
  };

  const avatarInput = document.getElementById("avatar-file-input");
  const triggerAvatarPick = () => {
    if (!avatarInput) return;
    avatarInput.value = "";
    avatarInput.click();
  };
  const avatarUploadBtn = document.getElementById("settings-avatar-upload");
  if (avatarUploadBtn) avatarUploadBtn.onclick = triggerAvatarPick;
  const avatarPreview = document.getElementById("settings-avatar-preview");
  if (avatarPreview) avatarPreview.onclick = triggerAvatarPick;

  const avatarRemoveBtn = document.getElementById("settings-avatar-remove");
  if (avatarRemoveBtn) {
    avatarRemoveBtn.onclick = () => {
      const nameEl = document.getElementById("settings-name");
      const semEl = document.getElementById("settings-sem");
      if (nameEl) state.profile.name = nameEl.value;
      if (semEl) state.profile.semester = semEl.value;
      state.profile.avatarDataUrl = "";
      render();
      showToast("Profile picture removed");
    };
  }

  if (avatarInput) {
    avatarInput.onchange = async e => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      try {
        const dataUrl = await resizeAvatarFile(file);
        const nameEl = document.getElementById("settings-name");
        const semEl = document.getElementById("settings-sem");
        if (nameEl) state.profile.name = nameEl.value;
        if (semEl) state.profile.semester = semEl.value;
        state.profile.avatarDataUrl = dataUrl;
        render();
        showToast("Profile picture updated");
      } catch (err) {
        showToast(err && err.message ? err.message : "Could not load image");
      }
    };
  }

  document.getElementById("backup-export-full").onclick = () => {
    downloadBackup("full");
  };
  document.getElementById("backup-export-schedule").onclick = () => {
    downloadBackup("schedule");
  };
  const fileInput = document.getElementById("backup-file-input");
  document.getElementById("backup-import").onclick = () => {
    if (!fileInput) return;
    fileInput.value = "";
    fileInput.click();
  };
  if (fileInput) {
    fileInput.onchange = e => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        try {
          const parsed = parseBackupJson(String(reader.result || ""));
          openImportPreviewSheet(parsed, file.name);
        } catch (err) {
          showToast(err && err.message ? err.message : "Invalid backup file");
        }
      };
      reader.onerror = () => {
        showToast("Could not read selected file");
      };
      reader.readAsText(file);
    };
  }

  document.getElementById("data-clear-done").onclick = () => {
    const count = state.tasks.filter(t => t.done).length;
    openConfirmSheet({
      title: "Clear completed tasks?",
      message: count
        ? `This will permanently remove ${count} checked-off ${count === 1 ? "task" : "tasks"}. Your open tasks and classes will stay untouched.`
        : "You currently have no completed tasks. Confirming will keep your open tasks and classes untouched.",
      confirmLabel: "Clear Completed",
      danger: true,
      onConfirm: () => {
        state.tasks = state.tasks.filter(t => !t.done);
        render();
        showToast(count ? `Cleared ${count} completed ${count === 1 ? "task" : "tasks"}` : "No completed tasks to clear");
      },
    });
  };

  document.getElementById("data-delete-tasks").onclick = () => {
    const count = state.tasks.length;
    openConfirmSheet({
      title: "Delete all tasks?",
      message: count
        ? `This will permanently delete all ${count} ${count === 1 ? "task" : "tasks"} (open and completed). Your subjects and class schedule will stay saved.`
        : "Your task list is already empty. Your subjects and schedule will remain saved.",
      confirmLabel: "Delete All Tasks",
      danger: true,
      onConfirm: () => {
        state.tasks = [];
        render();
        showToast("All tasks deleted");
      },
    });
  };

  document.getElementById("data-delete-subjects").onclick = () => {
    const count = state.subjects.length;
    openConfirmSheet({
      title: "Delete all subjects & schedule?",
      message: count
        ? `This will remove all ${count} ${count === 1 ? "subject" : "subjects"} and class times. Any existing tasks will stay in your Tasks tab without a subject label.`
        : "No subjects are currently saved.",
      confirmLabel: "Delete Subjects",
      danger: true,
      onConfirm: () => {
        state.subjects = [];
        state.attendance = [];
        state.activeCategoryFilter = null;
        state.tasks = state.tasks.map(t => ({ ...t, subjectId: null }));
        render();
        showToast("Subjects & schedule deleted");
      },
    });
  };

  document.getElementById("data-delete-all").onclick = () => {
    openConfirmSheet({
      title: "Delete all my data?",
      message: "This clears local storage on this device, wipes your profile, subjects, schedule, and tasks, and restarts the intro and onboarding setup.",
      confirmLabel: "Delete Everything",
      danger: true,
      onConfirm: () => {
        localStorage.removeItem(STORAGE_KEY);
        localStorage.removeItem(OLD_STORAGE_KEY);
        state = defaultData();
        skipNextSave = true;
        render();
        showToast("All data deleted");
      },
    });
  };
}

function bindWidgetsEvents() {
  document.getElementById("widgets-back").onclick = () => {
    state.route = widgetsReturnRoute || "tabs";
    render();
  };
  document.getElementById("widgets-theme-toggle").onclick = () => {
    state.darkMode = !state.darkMode;
    render();
  };
  document.querySelectorAll("[data-widget-toggle-task]").forEach(row => {
    row.addEventListener("click", () => {
      const id = Number(row.dataset.widgetToggleTask);
      const t = state.tasks.find(x => x.id === id);
      if (t) {
        t.done = !t.done;
        render();
      }
    });
  });
  document.querySelectorAll("[data-widget-add-task]").forEach(btn => {
    btn.addEventListener("click", openQuickAddTaskSheet);
  });
}

function bindMainEvents() {
  const widgetsBtn = document.getElementById("open-widgets");
  if (widgetsBtn) {
    widgetsBtn.addEventListener("click", () => {
      widgetsReturnRoute = "tabs";
      state.route = "widgets";
      render();
    });
  }

  const notifBtn = document.getElementById("open-notifications");
  if (notifBtn) {
    notifBtn.addEventListener("click", openNotificationsSheet);
  }

  const openSettings = () => {
    state.route = "settings";
    render();
  };

  const todayAvatarBtn = document.getElementById("today-avatar-btn");
  if (todayAvatarBtn) {
    todayAvatarBtn.addEventListener("click", openSettings);
  }

  const settingsBtn = document.getElementById("open-settings");
  if (settingsBtn) {
    settingsBtn.addEventListener("click", openSettings);
  }

  const newTaskDetailedBtn = document.getElementById("open-new-task-detailed");
  if (newTaskDetailedBtn) {
    newTaskDetailedBtn.addEventListener("click", () => openDetailedTaskSheet());
  }

  document.querySelectorAll("[data-cat-filter]").forEach(card => {
    card.addEventListener("click", () => {
      const id = card.dataset.catFilter;
      state.activeCategoryFilter = state.activeCategoryFilter === id ? null : id;
      render();
    });
  });

  document.querySelectorAll("[data-sched-day]").forEach(btn => {
    btn.addEventListener("click", () => {
      state.selectedDay = Number(btn.dataset.schedDay);
      render();
    });
  });

  document.querySelectorAll("[data-task-seg]").forEach(btn => {
    btn.addEventListener("click", () => {
      state.taskFilterDone = btn.dataset.taskSeg === "done";
      render();
    });
  });

  document.querySelectorAll("[data-toggle-task]").forEach(btn => {
    btn.addEventListener("click", e => {
      e.stopPropagation();
      const id = Number(btn.dataset.toggleTask);
      const t = state.tasks.find(x => x.id === id);
      if (t) {
        t.done = !t.done;
        render();
      }
    });
  });

  document.querySelectorAll("[data-open-task]").forEach(row => {
    row.addEventListener("click", () => {
      const id = Number(row.dataset.openTask);
      openTaskDetailSheet(id);
    });
  });

  document.querySelectorAll("[data-open-subject]").forEach(row => {
    row.addEventListener("click", () => {
      const id = Number(row.dataset.openSubject);
      openSubjectDetailSheet(id);
    });
  });

  const addSubjectBtn = document.getElementById("open-add-subject");
  if (addSubjectBtn) addSubjectBtn.addEventListener("click", openAddSubjectSheet);
}

/* ---------- Bottom Sheets ---------- */

function openSheet(html) {
  const sheet = document.getElementById("bottom-sheet");
  const bg = document.getElementById("sheet-backdrop");
  sheet.innerHTML = `<div class="sheet-grabber" aria-hidden="true"></div>${html}`;
  sheet.scrollTop = 0;
  sheet.classList.add("open");
  bg.classList.add("open");
  bg.onclick = closeSheet;
}
function closeSheet() {
  document.getElementById("bottom-sheet").classList.remove("open");
  document.getElementById("sheet-backdrop").classList.remove("open");
}

function openNotificationsSheet() {
  const paintNotifSheet = () => {
    const items = getLiveNotifications();
    const readSet = new Set(state.readNotifIds || []);
    const unreadCount = state.notificationsEnabled
      ? items.filter(n => !readSet.has(n.id)).length
      : 0;

    openSheet(`
      <div class="notif-head">
        <div style="display:flex;align-items:center;gap:10px;">
          <div class="sheet-icon-badge" style="width:38px;height:38px;border-radius:13px;">${SVGS.bell}</div>
          <div>
            <h3 class="sheet-title">Notifications</h3>
            <div class="row-sub" style="margin-top:1px;">${state.notificationsEnabled ? (unreadCount ? `${unreadCount} unread ${unreadCount === 1 ? "alert" : "alerts"}` : "All caught up") : "Reminders paused"}</div>
          </div>
        </div>
        <button type="button" class="notif-mark-btn" id="notif-mark-all" ${unreadCount === 0 ? "disabled" : ""}>Mark all read</button>
      </div>

      <div class="switch-row" id="notif-reminders-toggle">
        <div>
          <div class="switch-title">Automatic reminders</div>
          <div class="switch-sub">${state.notificationsEnabled ? `${state.classReminderMinutes || 10} min before class · ${state.dailySummaryHour === -1 ? "Daily summary off" : `Daily summary at ${state.dailySummaryHour || 8}:00 AM`}` : "Turn on for class and deadline reminders"}</div>
        </div>
        <div class="switch-pill ${state.notificationsEnabled ? "on" : ""}"></div>
      </div>

      ${state.notificationsEnabled ? `
        <div style="margin-top:12px;">
          <div class="field-label">Before class</div>
          <div class="chip-row">
            ${[5, 10, 15, 30].map(m => `
              <button type="button" class="mini-chip ${(state.classReminderMinutes || 10) === m ? "active" : ""}" data-rem-mins="${m}">${m} min</button>
            `).join("")}
          </div>
          <div class="field-label" style="margin-top:4px;">Daily tasks due summary</div>
          <div class="chip-row" style="padding-bottom:4px;">
            ${[{ h: 7, l: "7:00 AM" }, { h: 8, l: "8:00 AM" }, { h: 9, l: "9:00 AM" }, { h: -1, l: "Off" }].map(opt => `
              <button type="button" class="mini-chip ${(state.dailySummaryHour ?? 8) === opt.h ? "active" : ""}" data-rem-hour="${opt.h}">${opt.l}</button>
            `).join("")}
          </div>
        </div>
      ` : ""}

      <div class="notif-list">
        ${items.length ? items.map(n => {
          const isUnread = state.notificationsEnabled && !readSet.has(n.id);
          return `
            <div class="notif-card ${isUnread ? "unread" : ""} ${!state.notificationsEnabled ? "paused" : ""}" data-notif-id="${esc(n.id)}" data-notif-type="${n.targetType}" data-notif-target="${n.targetId}">
              <div class="svg-tile sm">${n.icon}</div>
              <div class="notif-card-main">
                <div class="notif-title-row">
                  ${isUnread ? `<span class="notif-unread-dot" aria-hidden="true"></span>` : ""}
                  <div class="notif-title">${esc(n.title)}</div>
                </div>
                <div class="notif-sub">${esc(n.sub)}</div>
              </div>
              <span class="notif-tag notif-tag-${n.tagType}">${n.tag}</span>
            </div>
          `;
        }).join("") : `
          <div class="group-card empty-box" style="margin-top:4px;padding:24px 16px;">
            <h3>All caught up</h3>
            <p>Upcoming classes and tasks due today, tomorrow, or overdue appear here.</p>
          </div>
        `}
      </div>
    `);

    const markAllBtn = document.getElementById("notif-mark-all");
    if (markAllBtn) {
      markAllBtn.onclick = () => {
        if (!Array.isArray(state.readNotifIds)) state.readNotifIds = [];
        items.forEach(n => {
          if (!state.readNotifIds.includes(n.id)) state.readNotifIds.push(n.id);
        });
        saveState();
        updateBellBadge();
        paintNotifSheet();
        showToast("All notifications marked read");
      };
    }

    const remToggle = document.getElementById("notif-reminders-toggle");
    if (remToggle) {
      remToggle.onclick = () => {
        state.notificationsEnabled = !state.notificationsEnabled;
        saveState();
        updateBellBadge();
        paintNotifSheet();
        showToast(state.notificationsEnabled ? "Automatic reminders enabled" : "Reminders paused");
      };
    }

    document.querySelectorAll("[data-rem-mins]").forEach(btn => {
      btn.onclick = () => {
        state.classReminderMinutes = Number(btn.dataset.remMins);
        saveState();
        paintNotifSheet();
        showToast(`Class alerts set to ${state.classReminderMinutes} min before`);
      };
    });

    document.querySelectorAll("[data-rem-hour]").forEach(btn => {
      btn.onclick = () => {
        state.dailySummaryHour = Number(btn.dataset.remHour);
        saveState();
        paintNotifSheet();
        showToast(state.dailySummaryHour === -1 ? "Daily summary turned off" : `Daily summary set to ${state.dailySummaryHour}:00 AM`);
      };
    });

    document.querySelectorAll("[data-notif-id]").forEach(card => {
      card.onclick = () => {
        const nid = card.dataset.notifId;
        const type = card.dataset.notifType;
        const targetId = Number(card.dataset.notifTarget);
        markNotificationRead(nid);
        if (type === "task") {
          openTaskDetailSheet(targetId);
        } else if (type === "subject") {
          openSubjectDetailSheet(targetId);
        }
      };
    });
  };

  paintNotifSheet();
}

function openDetailedTaskSheet(presetSubjectId = null) {
  let pickedKind = "assignment";
  let pickedDue = 0;
  let pinned = false;
  let pinnedManuallySet = false;

  openSheet(`
    <div class="sheet-header-row">
      <div class="sheet-icon-badge" id="dt-icon-badge">${SVGS[pickedKind]}</div>
      <div style="min-width:0;flex:1;">
        <h3 class="sheet-title">New Task</h3>
        <div class="row-sub" style="margin-top:2px;">Set type, subject, due date, and notes</div>
      </div>
    </div>

    <div class="field-label">Task title</div>
    <div class="input-card">
      <input id="dt-title" type="text" placeholder="e.g. Finish problem set 4" autocomplete="off" />
    </div>

    <div class="field-label">Task type</div>
    <div class="chip-row" id="dt-kind-row">
      ${TASK_KINDS.map(k => `
        <button type="button" class="mini-chip ${pickedKind === k.id ? "active" : ""}" data-dt-kind="${k.id}">
          ${SVGS[k.id]}<span>${k.label}</span>
        </button>
      `).join("")}
    </div>

    <div class="field-label">Subject</div>
    <div class="input-card select-card">
      <select id="dt-subject">
        <option value="" ${presetSubjectId === null ? "selected" : ""}>None (Personal)</option>
        ${state.subjects.map(s => `
          <option value="${s.id}" ${presetSubjectId === s.id ? "selected" : ""}>${esc(s.name)}${s.code ? ` (${esc(s.code)})` : ""}</option>
        `).join("")}
      </select>
      <span class="select-chevron">${SVGS.chevronRight}</span>
    </div>

    <div class="field-label">Due date</div>
    <div class="chip-row" id="dt-due-row" style="padding-bottom:10px;">
      ${[
        { v: 0, l: "Today" },
        { v: 1, l: "Tomorrow" },
        { v: 3, l: "In 3 days" },
        { v: 7, l: "In 7 days" },
        { v: 14, l: "In 14 days" },
        { v: null, l: "No date" },
      ].map(opt => `
        <button type="button" class="mini-chip ${pickedDue === opt.v ? "active" : ""}" data-dt-due="${opt.v === null ? "none" : opt.v}">
          ${opt.l}
        </button>
      `).join("")}
    </div>

    <div class="switch-row" id="dt-pin-toggle" style="margin-bottom:14px;">
      <div>
        <div class="switch-title">Pin countdown on Today</div>
        <div class="switch-sub">Show days left in the Today countdown strip</div>
      </div>
      <div class="switch-pill ${pinned ? "on" : ""}" id="dt-pin-pill"></div>
    </div>

    <div class="field-label">Notes</div>
    <div class="input-card">
      <textarea id="dt-notes" rows="3" placeholder="Add reminders, chapters, or study notes..."></textarea>
    </div>

    <div class="sheet-actions">
      <button type="button" class="btn-secondary" id="dt-cancel">Cancel</button>
      <button type="button" class="btn-primary" id="dt-create">Create Task</button>
    </div>
  `);

  const titleInput = document.getElementById("dt-title");
  const iconBadge = document.getElementById("dt-icon-badge");
  const subjectSelect = document.getElementById("dt-subject");
  const notesInput = document.getElementById("dt-notes");
  const pinToggle = document.getElementById("dt-pin-toggle");
  const pinPill = document.getElementById("dt-pin-pill");
  titleInput.focus();

  const syncPinUi = () => {
    if (pinPill) pinPill.classList.toggle("on", pinned);
  };

  if (pinToggle) {
    pinToggle.onclick = () => {
      pinned = !pinned;
      pinnedManuallySet = true;
      syncPinUi();
    };
  }

  document.querySelectorAll("[data-dt-kind]").forEach(btn => {
    btn.onclick = () => {
      pickedKind = btn.dataset.dtKind;
      document.querySelectorAll("[data-dt-kind]").forEach(b => b.classList.toggle("active", b === btn));
      if (iconBadge) iconBadge.innerHTML = SVGS[pickedKind] || SVGS.assignment;
      if (pickedKind === "exam" && !pinnedManuallySet) {
        pinned = true;
        syncPinUi();
      }
    };
  });

  document.querySelectorAll("[data-dt-due]").forEach(btn => {
    btn.onclick = () => {
      pickedDue = btn.dataset.dtDue === "none" ? null : Number(btn.dataset.dtDue);
      document.querySelectorAll("[data-dt-due]").forEach(b => b.classList.toggle("active", b === btn));
    };
  });

  document.getElementById("dt-cancel").onclick = closeSheet;

  const submit = () => {
    const val = titleInput.value.trim();
    if (!val) {
      titleInput.focus();
      showToast("Enter a task title");
      return;
    }
    const subjVal = subjectSelect.value;
    state.tasks.unshift({
      id: Date.now(),
      subjectId: subjVal ? Number(subjVal) : null,
      title: val,
      kind: pickedKind,
      dueOffset: pickedDue,
      notes: notesInput.value.trim(),
      done: false,
      pinned,
    });
    closeSheet();
    render();
    showToast(`Created task: ${val}`);
  };

  titleInput.onkeydown = e => { if (e.key === "Enter") submit(); };
  document.getElementById("dt-create").onclick = submit;
}

function openConfirmSheet({ title, message, confirmLabel, danger = true, onConfirm }) {
  openSheet(`
    <div class="sheet-header-row">
      <div class="sheet-icon-badge ${danger ? "danger" : ""}">${SVGS.alert}</div>
      <h3 class="sheet-title">${esc(title)}</h3>
    </div>
    <p class="sheet-desc">${esc(message)}</p>
    <div class="sheet-actions">
      <button type="button" class="btn-secondary" id="confirm-cancel">Cancel</button>
      <button type="button" class="${danger ? "btn-danger" : "btn-primary"}" id="confirm-ok">${esc(confirmLabel)}</button>
    </div>
  `);
  document.getElementById("confirm-cancel").onclick = closeSheet;
  document.getElementById("confirm-ok").onclick = () => {
    closeSheet();
    if (onConfirm) onConfirm();
  };
}

function openTaskDetailSheet(taskId) {
  const task = state.tasks.find(x => x.id === taskId);
  if (!task) return;
  let pickedKind = task.kind || "assignment";
  let pickedDue = task.dueOffset;
  let pinned = Boolean(task.pinned);

  const dueOptions = [
    { v: 0, l: "Today" },
    { v: 1, l: "Tomorrow" },
    { v: 3, l: "In 3 days" },
    { v: 7, l: "In 7 days" },
    { v: 14, l: "In 14 days" },
    { v: null, l: "No date" },
  ];
  if (
    pickedDue !== null &&
    pickedDue !== undefined &&
    !dueOptions.some(opt => opt.v === pickedDue)
  ) {
    const customLabel = pickedDue < 0 ? `${Math.abs(pickedDue)}d overdue` : `In ${pickedDue} days`;
    dueOptions.splice(dueOptions.length - 1, 0, { v: pickedDue, l: customLabel });
  }

  const subj = state.subjects.find(s => s.id === task.subjectId);
  openSheet(`
    <div class="sheet-header-row">
      <div class="sheet-icon-badge" id="td-icon-badge">${SVGS[pickedKind] || SVGS.assignment}</div>
      <div style="min-width:0;flex:1;">
        <h3 class="sheet-title">Edit Task</h3>
        <div class="row-sub" style="margin-top:2px;">${esc(subj ? subj.name : "Personal task")} · ${task.done ? "Completed" : "Open"}</div>
      </div>
    </div>

    <div class="field-label">Task title</div>
    <div class="input-card">
      <input id="td-title" value="${esc(task.title)}" autocomplete="off" />
    </div>

    <div class="field-label">Task type</div>
    <div class="chip-row">
      ${TASK_KINDS.map(k => `
        <button type="button" class="mini-chip ${pickedKind === k.id ? "active" : ""}" data-td-kind="${k.id}">
          ${SVGS[k.id]}<span>${k.label}</span>
        </button>
      `).join("")}
    </div>

    <div class="field-label">Subject</div>
    <div class="input-card select-card">
      <select id="td-subject">
        <option value="" ${!task.subjectId ? "selected" : ""}>None (Personal)</option>
        ${state.subjects.map(s => `
          <option value="${s.id}" ${task.subjectId === s.id ? "selected" : ""}>${esc(s.name)}${s.code ? ` (${esc(s.code)})` : ""}</option>
        `).join("")}
      </select>
      <span class="select-chevron">${SVGS.chevronRight}</span>
    </div>

    <div class="field-label">Due date</div>
    <div class="chip-row" style="padding-bottom:10px;">
      ${dueOptions.map(opt => `
        <button type="button" class="mini-chip ${pickedDue === opt.v ? "active" : ""}" data-td-due="${opt.v === null ? "none" : opt.v}">
          ${opt.l}
        </button>
      `).join("")}
    </div>

    <div class="switch-row" id="td-pin-toggle" style="margin-bottom:14px;">
      <div>
        <div class="switch-title">Pin countdown on Today</div>
        <div class="switch-sub">Show days left in the Today countdown strip</div>
      </div>
      <div class="switch-pill ${pinned ? "on" : ""}" id="td-pin-pill"></div>
    </div>

    <div class="field-label">Notes</div>
    <div class="input-card">
      <textarea id="td-notes" rows="3" placeholder="Add reminders, chapters, or study notes...">${esc(task.notes || "")}</textarea>
    </div>

    <div class="sheet-actions">
      <button type="button" class="btn-secondary" id="td-toggle-done">${task.done ? "Mark To Do" : "Mark Done"}</button>
      <button type="button" class="btn-primary" id="td-save">Save</button>
    </div>
    <button type="button" class="btn-danger-soft" id="td-delete">
      ${SVGS.trash}<span>Delete Task</span>
    </button>
  `);

  const input = document.getElementById("td-title");
  const iconBadge = document.getElementById("td-icon-badge");
  const subjectSelect = document.getElementById("td-subject");
  const notesInput = document.getElementById("td-notes");
  const pinToggle = document.getElementById("td-pin-toggle");
  const pinPill = document.getElementById("td-pin-pill");

  if (pinToggle) {
    pinToggle.onclick = () => {
      pinned = !pinned;
      if (pinPill) pinPill.classList.toggle("on", pinned);
    };
  }

  document.querySelectorAll("[data-td-kind]").forEach(btn => {
    btn.onclick = () => {
      pickedKind = btn.dataset.tdKind;
      document.querySelectorAll("[data-td-kind]").forEach(b => b.classList.toggle("active", b === btn));
      if (iconBadge) iconBadge.innerHTML = SVGS[pickedKind] || SVGS.assignment;
    };
  });
  document.querySelectorAll("[data-td-due]").forEach(btn => {
    btn.onclick = () => {
      pickedDue = btn.dataset.tdDue === "none" ? null : Number(btn.dataset.tdDue);
      document.querySelectorAll("[data-td-due]").forEach(b => b.classList.toggle("active", b === btn));
    };
  });
  document.getElementById("td-toggle-done").onclick = () => {
    task.done = !task.done;
    closeSheet();
    render();
    showToast(task.done ? "Task marked done" : "Task reopened");
  };
  document.getElementById("td-save").onclick = () => {
    const val = input.value.trim();
    if (!val) return;
    task.title = val;
    task.kind = pickedKind;
    task.subjectId = subjectSelect.value ? Number(subjectSelect.value) : null;
    task.dueOffset = pickedDue;
    task.notes = notesInput.value.trim();
    task.pinned = pinned;
    closeSheet();
    render();
    showToast("Task updated");
  };
  document.getElementById("td-delete").onclick = () => {
    const deletedTitle = task.title;
    state.tasks = state.tasks.filter(x => x.id !== task.id);
    closeSheet();
    render();
    showToast(`Deleted: ${deletedTitle}`);
  };
}

function openSubjectDetailSheet(subjectId) {
  const subj = state.subjects.find(x => x.id === subjectId);
  if (!subj) return;
  const catObj = CATEGORIES.find(c => c.id === subj.category) || CATEGORIES[CATEGORIES.length - 1];
  const linkedTasks = state.tasks.filter(t => t.subjectId === subj.id);
  const att = getAttendanceStats(subj);
  const pct = Math.min(100, Math.round((att.absent / att.max) * 100));
  const isRisk = att.remaining <= 1;
  const remLabel = att.remaining === 0 ? "Limit reached" : `${att.remaining} left`;

  openSheet(`
    <div class="sheet-header-row">
      <div class="sheet-icon-badge">${SVGS[subj.category] || SVGS.general}</div>
      <div style="min-width:0;flex:1;">
        <h3 class="sheet-title">${esc(subj.name)}</h3>
        <div class="row-sub" style="margin-top:2px;">${esc([subj.code, catObj.label].filter(Boolean).join(" · "))}</div>
      </div>
      <button type="button" class="sheet-edit-pill" id="sd-edit">Edit</button>
    </div>

    <div class="detail-meta-grid">
      <div class="detail-meta-box">
        <div class="detail-meta-label">Room</div>
        <div class="detail-meta-val">${esc(subj.room || "TBA")}</div>
      </div>
      <div class="detail-meta-box">
        <div class="detail-meta-label">Instructor</div>
        <div class="detail-meta-val">${esc(subj.professor || "Not set")}</div>
      </div>
    </div>

    <div class="field-label" style="margin-left:2px;">Attendance</div>
    <div class="att-card">
      <div class="att-top">
        <div class="att-ratio">Absences: ${att.absent} / ${att.max}</div>
        <span class="att-rem-badge ${isRisk ? "danger" : ""}">${remLabel}</span>
      </div>
      <div class="att-bar-track">
        <div class="att-bar-fill ${isRisk ? "danger" : ""}" style="width:${pct}%;"></div>
      </div>
      <div class="att-counts">${att.present} present · ${att.late} late · ${att.absent} absent</div>
      <div class="att-btn-row">
        <button type="button" class="att-log-btn present" data-log-att="Present">Present</button>
        <button type="button" class="att-log-btn" data-log-att="Late">Late</button>
        <button type="button" class="att-log-btn absent" data-log-att="Absent">Absent</button>
      </div>
      ${att.records.length ? `
        <div class="att-log-list">
          ${att.records.slice(0, 8).map(rec => `
            <div class="att-log-row">
              <span class="att-log-date">${esc(formatDateFromEpochDay(rec.epochDay, true))}</span>
              <span class="att-status-pill ${rec.status.toLowerCase()}">${esc(rec.status)}</span>
              <button type="button" class="att-del-btn" data-del-att="${rec.id}" aria-label="Delete log">${SVGS.trash}</button>
            </div>
          `).join("")}
        </div>
      ` : ""}
    </div>

    <div class="field-label" style="margin-left:2px;">Schedule (${subj.sessions.length})</div>
    <div class="session-pill-list">
      ${subj.sessions.length ? subj.sessions.map(sess => `
        <span class="session-pill">${DAYS[sess.day - 1]} · ${fmtTime(sess.start)}–${fmtTime(sess.end)}</span>
      `).join("") : `<span class="session-pill" style="color:var(--muted);">No class times set</span>`}
    </div>

    <p class="sheet-desc" style="margin-bottom:12px;">
      ${linkedTasks.length ? `${linkedTasks.length} linked ${linkedTasks.length === 1 ? "task" : "tasks"} in your Tasks tab. Deleting this subject keeps those tasks unassigned.` : "No linked tasks for this subject."}
    </p>

    <button type="button" class="btn-secondary" style="width:100%;" id="sd-close">Done</button>
    <button type="button" class="btn-danger-soft" id="sd-delete">
      ${SVGS.trash}<span>Delete Subject</span>
    </button>
  `);

  document.getElementById("sd-edit").onclick = () => {
    openSubjectEditorSheet(subj);
  };

  document.querySelectorAll("[data-log-att]").forEach(btn => {
    btn.onclick = () => {
      const status = btn.dataset.logAtt;
      logAttendance(subj.id, status);
      render();
      openSubjectDetailSheet(subj.id);
      showToast(`Logged ${status} for ${subj.name}`);
    };
  });

  document.querySelectorAll("[data-del-att]").forEach(btn => {
    btn.onclick = () => {
      const recId = Number(btn.dataset.delAtt);
      deleteAttendanceRecord(recId);
      render();
      openSubjectDetailSheet(subj.id);
      showToast("Attendance entry removed");
    };
  });

  document.getElementById("sd-close").onclick = closeSheet;
  document.getElementById("sd-delete").onclick = () => {
    openConfirmSheet({
      title: `Delete ${subj.name}?`,
      message: "This removes the subject, its scheduled class times, and its attendance logs. Linked tasks will stay in your Tasks tab.",
      confirmLabel: "Delete Subject",
      danger: true,
      onConfirm: () => {
        state.subjects = state.subjects.filter(x => x.id !== subj.id);
        state.attendance = (state.attendance || []).filter(a => a.subjectId !== subj.id);
        state.tasks = state.tasks.map(t => (t.subjectId === subj.id ? { ...t, subjectId: null } : t));
        if (state.activeCategoryFilter && !state.subjects.some(s => s.category === state.activeCategoryFilter)) {
          state.activeCategoryFilter = null;
        }
        render();
        showToast(`Deleted subject: ${subj.name}`);
      },
    });
  };
}

function openQuickAddTaskSheet() {
  let pickedKind = "assignment";
  let pickedDue = 0;

  const paintSheet = (keepText = "") => {
    openSheet(`
      <h3 class="sheet-title" style="margin-bottom:14px;">Quick Add Task</h3>
      <div class="input-card" style="background:var(--surface-alt);border:none;">
        <input id="qa-title" placeholder="What do you need to get done?" value="${esc(keepText)}" autocomplete="off" />
      </div>
      <div class="chip-row">
        ${TASK_KINDS.map(k => `
          <button type="button" class="mini-chip ${pickedKind === k.id ? "active" : ""}" data-qa-kind="${k.id}">
            ${SVGS[k.id]}<span>${k.label}</span>
          </button>
        `).join("")}
      </div>
      <div class="chip-row" style="padding-bottom:14px;">
        ${[{ v: 0, l: "Today" }, { v: 1, l: "Tomorrow" }, { v: null, l: "No date" }].map(opt => `
          <button type="button" class="mini-chip ${pickedDue === opt.v ? "active" : ""}" data-qa-due="${opt.v === null ? "none" : opt.v}">
            ${opt.l}
          </button>
        `).join("")}
      </div>
      <button type="button" class="btn-primary" style="width:100%;" id="qa-submit">Add Task</button>
    `);

    const input = document.getElementById("qa-title");
    input.focus();
    const submit = () => {
      const val = input.value.trim();
      if (!val) return;
      state.tasks.unshift({
        id: Date.now(),
        subjectId: null,
        title: val,
        kind: pickedKind,
        dueOffset: pickedDue,
        done: false,
        pinned: pickedKind === "exam",
      });
      closeSheet();
      render();
      showToast(`Added task: ${val}`);
    };
    input.onkeydown = e => { if (e.key === "Enter") submit(); };
    document.getElementById("qa-submit").onclick = submit;

    document.querySelectorAll("[data-qa-kind]").forEach(btn => {
      btn.onclick = () => { pickedKind = btn.dataset.qaKind; paintSheet(input.value); };
    });
    document.querySelectorAll("[data-qa-due]").forEach(btn => {
      btn.onclick = () => { pickedDue = btn.dataset.qaDue === "none" ? null : Number(btn.dataset.qaDue); paintSheet(input.value); };
    });
  };

  paintSheet();
}

function openSubjectEditorSheet(existingSubj = null) {
  const isEdit = Boolean(existingSubj);
  let pickedCat = existingSubj ? existingSubj.category || "general" : "math";
  let maxAbsences = existingSubj ? clampInt(existingSubj.maxAbsences, 1, 20, 5) : 5;

  openSheet(`
    <h3 class="sheet-title" style="margin-bottom:14px;">${isEdit ? "Edit Subject" : "New Subject"}</h3>
    <div class="field-label">Subject name</div>
    <div class="input-card"><input id="subj-name" placeholder="e.g. Biology or Economics" value="${esc(existingSubj ? existingSubj.name : "")}" /></div>
    <div class="field-label">Code & Room</div>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
      <div class="input-card"><input id="subj-code" placeholder="BIO 101" value="${esc(existingSubj ? existingSubj.code || "" : "")}" /></div>
      <div class="input-card"><input id="subj-room" placeholder="Room 205" value="${esc(existingSubj ? existingSubj.room || "" : "")}" /></div>
    </div>
    <div class="field-label">Instructor</div>
    <div class="input-card"><input id="subj-prof" placeholder="e.g. Prof. Santos" value="${esc(existingSubj ? existingSubj.professor || "" : "")}" /></div>
    <div class="field-label">Attendance limit</div>
    <div class="stepper-row">
      <div>
        <div class="switch-title">Max absences</div>
        <div class="switch-sub">Warn when 1 or fewer remain</div>
      </div>
      <div class="stepper-controls">
        <button type="button" class="stepper-btn" id="subj-abs-dec" aria-label="Decrease max absences" ${maxAbsences <= 1 ? "disabled" : ""}>-</button>
        <span class="stepper-val" id="subj-abs-val">${maxAbsences}</span>
        <button type="button" class="stepper-btn" id="subj-abs-inc" aria-label="Increase max absences" ${maxAbsences >= 20 ? "disabled" : ""}>+</button>
      </div>
    </div>
    <div class="field-label">Category SVG</div>
    <div class="cat-strip" id="sheet-cats">
      ${CATEGORIES.map(c => `
        <div class="cat-card ${c.id === pickedCat ? "active" : ""}" data-sheet-cat="${c.id}" style="min-width:74px;padding:10px 8px;">
          <div class="cat-card-icon" style="width:30px;height:30px;">${SVGS[c.id]}</div>
          <span>${c.label}</span>
        </div>
      `).join("")}
    </div>
    <div class="sheet-actions" style="margin-top:8px;">
      <button type="button" class="btn-secondary" id="sheet-cancel-subj">Cancel</button>
      <button type="button" class="btn-primary" id="sheet-save-subj">${isEdit ? "Save Changes" : "Add Subject"}</button>
    </div>
  `);

  const decBtn = document.getElementById("subj-abs-dec");
  const incBtn = document.getElementById("subj-abs-inc");
  const valEl = document.getElementById("subj-abs-val");
  const syncStepper = () => {
    valEl.textContent = String(maxAbsences);
    decBtn.disabled = maxAbsences <= 1;
    incBtn.disabled = maxAbsences >= 20;
  };
  decBtn.onclick = () => {
    if (maxAbsences > 1) {
      maxAbsences -= 1;
      syncStepper();
    }
  };
  incBtn.onclick = () => {
    if (maxAbsences < 20) {
      maxAbsences += 1;
      syncStepper();
    }
  };

  document.querySelectorAll("[data-sheet-cat]").forEach(el => {
    el.onclick = () => {
      pickedCat = el.dataset.sheetCat;
      document.querySelectorAll("[data-sheet-cat]").forEach(x => x.classList.toggle("active", x === el));
    };
  });

  document.getElementById("sheet-cancel-subj").onclick = () => {
    if (isEdit) openSubjectDetailSheet(existingSubj.id);
    else closeSheet();
  };

  document.getElementById("sheet-save-subj").onclick = () => {
    const name = document.getElementById("subj-name").value.trim();
    if (!name) {
      showToast("Enter a subject name");
      return;
    }
    if (isEdit) {
      existingSubj.name = name;
      existingSubj.code = document.getElementById("subj-code").value.trim();
      existingSubj.room = document.getElementById("subj-room").value.trim();
      existingSubj.professor = document.getElementById("subj-prof").value.trim();
      existingSubj.category = pickedCat;
      existingSubj.maxAbsences = maxAbsences;
      render();
      openSubjectDetailSheet(existingSubj.id);
      showToast(`Updated subject: ${name}`);
    } else {
      state.subjects.push({
        id: Date.now(),
        name,
        code: document.getElementById("subj-code").value.trim(),
        room: document.getElementById("subj-room").value.trim(),
        professor: document.getElementById("subj-prof").value.trim(),
        category: pickedCat,
        maxAbsences,
        sessions: [{ day: state.selectedDay, start: 600, end: 690 }],
      });
      closeSheet();
      render();
      showToast(`Added subject: ${name}`);
    }
  };
}

function openAddSubjectSheet() {
  openSubjectEditorSheet(null);
}

function openImportPreviewSheet(parsed, fileName) {
  const isSchedule = parsed.mode === "schedule";
  const title = isSchedule ? "Import Class Schedule?" : "Import Full Backup?";
  const desc = isSchedule
    ? "Replace updates your subjects and class schedule while keeping existing tasks. Add merges imported classes into your current schedule."
    : "Replace overwrites your current subjects, tasks, attendance, and profile. Add appends imported items alongside your existing data.";

  openSheet(`
    <div class="sheet-header-row">
      <div class="sheet-icon-badge">${SVGS.upload}</div>
      <div style="min-width:0;flex:1;">
        <h3 class="sheet-title">${title}</h3>
        <div class="row-sub" style="margin-top:2px;">${esc(fileName || "backup.json")}</div>
      </div>
    </div>

    <div class="import-stats-grid">
      <div class="import-stat-box">
        <div class="import-stat-num">${parsed.subjects.length}</div>
        <div class="import-stat-label">${parsed.subjects.length === 1 ? "Subject" : "Subjects"}</div>
      </div>
      <div class="import-stat-box">
        <div class="import-stat-num">${parsed.sessionsCount}</div>
        <div class="import-stat-label">${parsed.sessionsCount === 1 ? "Session" : "Sessions"}</div>
      </div>
      <div class="import-stat-box">
        <div class="import-stat-num">${parsed.tasks.length}</div>
        <div class="import-stat-label">${parsed.tasks.length === 1 ? "Task" : "Tasks"}</div>
      </div>
    </div>
    ${parsed.attendance.length ? `<div class="import-extra-note">Includes ${parsed.attendance.length} attendance ${parsed.attendance.length === 1 ? "log" : "logs"}.</div>` : ""}

    <p class="sheet-desc">${desc}</p>

    <div class="sheet-actions-stack">
      <button type="button" class="btn-lime" id="import-replace">Replace & Import</button>
      <button type="button" class="btn-primary" id="import-merge">Add to current</button>
      <button type="button" class="btn-secondary" id="import-cancel">Cancel</button>
    </div>
  `);

  document.getElementById("import-replace").onclick = () => {
    closeSheet();
    applyBackupImport(parsed, "replace");
  };
  document.getElementById("import-merge").onclick = () => {
    closeSheet();
    applyBackupImport(parsed, "merge");
  };
  document.getElementById("import-cancel").onclick = closeSheet;
}

/* ---------- Studio Controls ---------- */

function ensureReadyForStudioJump() {
  closeSheet();
  state.introPlayed = true;
  state.walkthroughDone = true;
  if (!state.onboardingDone) {
    state.onboardingDone = true;
    if (!state.profile.name) state.profile.name = "AL-DISON";
    if (!state.subjects.length) {
      const seeded = seedExamples(state.profile.schoolDays);
      state.subjects = seeded.subjects;
      state.tasks = seeded.tasks;
    }
  }
}

document.querySelectorAll("#time-toggle button").forEach(btn => {
  btn.addEventListener("click", () => {
    state.timeOfDay = btn.dataset.time;
    document.querySelectorAll("#time-toggle button").forEach(b => b.classList.toggle("active", b === btn));
    document.getElementById("clock-display").textContent =
      state.timeOfDay === "morning" ? "10:02" : state.timeOfDay === "afternoon" ? "2:15" : "7:30";
    render();
  });
});

document.getElementById("studio-widgets").addEventListener("click", () => {
  ensureReadyForStudioJump();
  widgetsReturnRoute = "tabs";
  state.route = "widgets";
  render();
});

document.getElementById("studio-settings").addEventListener("click", () => {
  ensureReadyForStudioJump();
  state.route = "settings";
  render();
});

document.getElementById("replay-intro").addEventListener("click", () => {
  state.introPlayed = false;
  state.onboardingDone = false;
  state.onboardingStep = 0;
  state.route = "tabs";
  render();
});

render();
