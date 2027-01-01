(() => {
  "use strict";

  const APP_VERSION = "p3.0";
  const STORAGE_KEY = "nhiptap_web_state_v1";
  const WEEKDAYS = ["T2", "T3", "T4", "T5", "T6", "T7", "CN"];
  const DEFAULT_MUSCLES = ["Ngực", "Lưng", "Vai", "Tay", "Chân", "Bụng", "Mông"];
  const CATEGORIES = [
    { key: "FULL_BODY", label: "Toàn thân", accent: "neutral" },
    { key: "CARDIO", label: "Cardio", accent: "orange" },
    { key: "CORE", label: "Bụng", accent: "amber" },
    { key: "STRETCH", label: "Giãn cơ", accent: "emerald" }
  ];

  function distributeRepsPerSet(totalReps, sets) {
    const safeSets = Math.max(1, Math.min(20, Math.round(Number(sets) || 3)));
    const safeTotal = Math.max(1, Math.min(2000, Math.round(Number(totalReps) || 36)));
    const base = Math.floor(safeTotal / safeSets);
    const rem = safeTotal % safeSets;
    return Array.from({ length: safeSets }, (_, i) => base + (i < rem ? 1 : 0));
  }

  function formatRepsDistribution(totalReps, sets) {
    const parts = distributeRepsPerSet(totalReps, sets);
    const first = parts[0] || 0;
    return parts.every((v) => v === first) ? `${parts.length} × ${first}` : parts.join(" · ");
  }

  function normalizeWorkout(w) {
    const sets = Math.max(1, Math.min(20, Number(w.sets) || 3));
    const totalReps = Math.max(1, Math.min(2000, Number(w.totalReps) || ((Number(w.reps) || 12) * sets)));
    const restSeconds = Math.max(5, Math.min(180, Number(w.restSeconds) || 15));
    const betweenWorkoutRestSeconds = Math.max(10, Math.min(300, Number(w.betweenWorkoutRestSeconds) || 60));
    return {
      ...w,
      sets,
      totalReps,
      restSeconds,
      betweenWorkoutRestSeconds,
      exercises: Array.isArray(w.exercises) ? [...w.exercises] : [w.title || "Bài tập"],
      muscleGroups: Array.isArray(w.muscleGroups) ? [...w.muscleGroups] : []
    };
  }

  const SEED_WORKOUTS = [
    {
      id: "seed_morning",
      title: "Khởi động sáng",
      category: "FULL_BODY",
      durationMinutes: 7,
      calories: 55,
      sets: 2,
      totalReps: 24,
      workSeconds: 40,
      restSeconds: 15,
      betweenWorkoutRestSeconds: 45,
      muscleGroups: ["Vai", "Chân", "Bụng"],
      exercises: ["Xoay vai", "Jumping Jacks", "Squat", "Chống đẩy", "Plank", "Giãn lưng"],
      imageData: null,
      builtIn: true,
      inPrivateLibrary: true,
      inTodayPlan: true
    },
    {
      id: "seed_hiit",
      title: "HIIT 12 phút",
      category: "CARDIO",
      durationMinutes: 12,
      calories: 145,
      sets: 3,
      totalReps: 45,
      workSeconds: 45,
      restSeconds: 15,
      betweenWorkoutRestSeconds: 60,
      muscleGroups: ["Chân", "Bụng", "Vai"],
      exercises: ["Nâng cao đùi", "Jump Squat", "Mountain Climbers", "Burpees", "Jumping Jacks", "Plank chạm vai"],
      imageData: null,
      builtIn: true,
      inPrivateLibrary: true,
      inTodayPlan: true
    },
    {
      id: "seed_core",
      title: "Cơ bụng 10 phút",
      category: "CORE",
      durationMinutes: 10,
      calories: 90,
      sets: 3,
      totalReps: 45,
      workSeconds: 45,
      restSeconds: 15,
      betweenWorkoutRestSeconds: 60,
      muscleGroups: ["Bụng"],
      exercises: ["Crunch", "Bicycle Crunch", "Leg Raise", "Russian Twist", "Side Plank", "Dead Bug"],
      imageData: null,
      builtIn: true,
      inPrivateLibrary: true,
      inTodayPlan: false
    },
    {
      id: "seed_strength",
      title: "Sức mạnh toàn thân",
      category: "FULL_BODY",
      durationMinutes: 15,
      calories: 135,
      sets: 3,
      totalReps: 36,
      workSeconds: 45,
      restSeconds: 20,
      betweenWorkoutRestSeconds: 60,
      muscleGroups: ["Ngực", "Chân", "Lưng", "Mông"],
      exercises: ["Push-up", "Lunge", "Glute Bridge", "Diamond Push-up", "Sumo Squat", "Superman", "Forearm Plank"],
      imageData: null,
      builtIn: true,
      inPrivateLibrary: false,
      inTodayPlan: false
    },
    {
      id: "seed_cardio_home",
      title: "Cardio tại nhà",
      category: "CARDIO",
      durationMinutes: 14,
      calories: 160,
      sets: 3,
      totalReps: 45,
      workSeconds: 45,
      restSeconds: 15,
      betweenWorkoutRestSeconds: 60,
      muscleGroups: ["Chân", "Tay"],
      exercises: ["Đi bộ nhanh", "Butt Kicks", "Side Steps", "Shadow Boxing", "Jump Rope", "Thả lỏng"],
      imageData: null,
      builtIn: true,
      inPrivateLibrary: false,
      inTodayPlan: false
    },
    {
      id: "seed_upper",
      title: "Thân trên nhanh",
      category: "FULL_BODY",
      durationMinutes: 10,
      calories: 85,
      sets: 3,
      totalReps: 36,
      workSeconds: 40,
      restSeconds: 20,
      betweenWorkoutRestSeconds: 60,
      muscleGroups: ["Ngực", "Vai", "Tay"],
      exercises: ["Arm Circles", "Wide Push-up", "Tricep Dips", "Shoulder Tap", "Pike Push-up"],
      imageData: null,
      builtIn: true,
      inPrivateLibrary: false,
      inTodayPlan: false
    },
    {
      id: "seed_lower",
      title: "Chân & mông",
      category: "FULL_BODY",
      durationMinutes: 12,
      calories: 110,
      sets: 4,
      totalReps: 48,
      workSeconds: 45,
      restSeconds: 20,
      betweenWorkoutRestSeconds: 60,
      muscleGroups: ["Chân", "Mông"],
      exercises: ["Bodyweight Squat", "Reverse Lunge", "Glute Bridge", "Calf Raise", "Wall Sit"],
      imageData: null,
      builtIn: true,
      inPrivateLibrary: false,
      inTodayPlan: false
    },
    {
      id: "seed_stretch",
      title: "Giãn cơ tối",
      category: "STRETCH",
      durationMinutes: 8,
      calories: 35,
      sets: 2,
      totalReps: 20,
      workSeconds: 50,
      restSeconds: 10,
      betweenWorkoutRestSeconds: 30,
      muscleGroups: ["Lưng", "Vai", "Chân"],
      exercises: ["Giãn cổ vai", "Cat - Cow", "Child's Pose", "Giãn gân kheo", "Vặn mình"],
      imageData: null,
      builtIn: true,
      inPrivateLibrary: true,
      inTodayPlan: false
    }
  ];

  function defaultState() {
    return {
      settings: {
        isDarkTheme: true,
        dailyGoalMinutes: 20,
        defaultWorkSeconds: 45,
        defaultRestSeconds: 15,
        defaultBetweenWorkoutRestSeconds: 60,
        soundEnabled: true,
        apkDownloadUrl: "",
        customMuscleGroups: [],
        reminder: { enabled: false, hour: 7, minute: 0, days: [1, 2, 3, 4, 5, 6, 7] }
      },
      workouts: SEED_WORKOUTS.map(normalizeWorkout),
      logs: [],
      dayPlans: {}
    };
  }

  function normalizeDayPlans(raw) {
    if (!raw || typeof raw !== "object" || Array.isArray(raw)) return {};
    const out = {};
    for (const [dateKey, ids] of Object.entries(raw)) {
      if (typeof dateKey !== "string" || !Array.isArray(ids)) continue;
      const clean = Array.from(new Set(ids.filter((id) => typeof id === "string" && id.trim())));
      if (clean.length) out[dateKey] = clean;
    }
    return out;
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const base = defaultState();
      return {
        settings: {
          ...base.settings,
          ...(parsed.settings || {}),
          reminder: { ...base.settings.reminder, ...((parsed.settings && parsed.settings.reminder) || {}) },
          customMuscleGroups: Array.isArray(parsed.settings?.customMuscleGroups) ? parsed.settings.customMuscleGroups : []
        },
        workouts: Array.isArray(parsed.workouts) && parsed.workouts.length
          ? parsed.workouts.map(normalizeWorkout)
          : base.workouts,
        logs: Array.isArray(parsed.logs) ? parsed.logs : [],
        dayPlans: normalizeDayPlans(parsed.dayPlans)
      };
    } catch {
      return defaultState();
    }
  }

  let state = loadState();
  let currentTab = "today";
  let workoutsSegment = "private";
  let filterCat = null;
  let filterMuscle = null;
  let calYear = new Date().getFullYear();
  let calMonth = new Date().getMonth();
  let selectedDateKey = dateKeyOf(new Date());
  let session = null;
  let timerId = null;
  let toastTimer = null;

  const screenRoot = document.getElementById("screen-root");
  const sessionOverlay = document.getElementById("session-overlay");
  const sheetBackdrop = document.getElementById("sheet-backdrop");
  const sheetBody = document.getElementById("sheet-body");
  const toastEl = document.getElementById("toast");

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      showToast("Bộ nhớ đầy");
    }
  }

  function applyTheme() {
    const mode = state.settings.isDarkTheme ? "dark" : "light";
    document.documentElement.setAttribute("data-theme", mode);
    const meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute("content", mode === "dark" ? "#0A0A0B" : "#F6F6F8");
  }

  function allMuscleGroups() {
    return Array.from(new Set([...DEFAULT_MUSCLES, ...state.settings.customMuscleGroups]));
  }

  function catMeta(key) {
    return CATEGORIES.find((c) => c.key === key) || CATEGORIES[0];
  }

  function dateKeyOf(d) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function formatShortDate(key) {
    const p = key.split("-");
    return p.length === 3 ? `${p[2]}/${p[1]}/${p[0]}` : key;
  }

  function isSafeHttpUrl(url) {
    try {
      const parsed = new URL(url.trim());
      return parsed.protocol === "https:" || parsed.protocol === "http:";
    } catch {
      return false;
    }
  }

  function showToast(msg) {
    toastEl.textContent = msg;
    toastEl.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.add("hidden"), 2100);
  }

  function playBeep(short = true) {
    if (!state.settings.soundEnabled) return;
    try {
      const AudioCtx = window.AudioContext || window.webkitAudioContext;
      if (!AudioCtx) return;
      const ctx = new AudioCtx();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = "sine";
      osc.frequency.value = short ? 880 : 660;
      gain.gain.value = 0.08;
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      setTimeout(() => {
        osc.stop();
        ctx.close().catch(() => {});
      }, short ? 120 : 260);
    } catch {
      // ignore audio failures
    }
  }

  // Safe DOM helpers (never interpolate untrusted text as HTML)
  function el(tag, attrs = {}, children = []) {
    const node = document.createElement(tag);
    for (const [k, v] of Object.entries(attrs)) {
      if (v === null || v === undefined || v === false) continue;
      if (k === "class") node.className = v;
      else if (k === "text") node.textContent = String(v);
      else if (k.startsWith("on") && typeof v === "function") {
        node.addEventListener(k.slice(2).toLowerCase(), v);
      } else {
        node.setAttribute(k, v === true ? "" : String(v));
      }
    }
    for (const child of children) {
      if (child === null || child === undefined || child === false) continue;
      node.appendChild(typeof child === "string" || typeof child === "number" ? document.createTextNode(String(child)) : child);
    }
    return node;
  }

  function svgIcon(paths, size = 20, fill = "none", strokeWidth = 2) {
    const ns = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(ns, "svg");
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("width", String(size));
    svg.setAttribute("height", String(size));
    svg.setAttribute("fill", fill);
    svg.setAttribute("stroke", fill === "none" ? "currentColor" : "none");
    svg.setAttribute("stroke-width", String(strokeWidth));
    svg.setAttribute("stroke-linecap", "round");
    svg.setAttribute("stroke-linejoin", "round");
    paths.forEach((p) => {
      const node = document.createElementNS(ns, p.tag || "path");
      for (const [k, v] of Object.entries(p)) {
        if (k !== "tag") node.setAttribute(k, String(v));
      }
      svg.appendChild(node);
    });
    return svg;
  }

  const ICONS = {
    bolt: (s = 20, fill = "currentColor") => svgIcon([{ d: "M13 2L4 14h7l-2 8 9-12h-7l2-8z" }], s, fill),
    play: (s = 20) => svgIcon([{ d: "M6 4l14 8-14 8V4z" }], s, "currentColor"),
    pause: (s = 20) => svgIcon([{ tag: "rect", x: 6, y: 4, width: 4, height: 16, rx: 1 }, { tag: "rect", x: 14, y: 4, width: 4, height: 16, rx: 1 }], s, "currentColor"),
    prev: (s = 20) => svgIcon([{ d: "M19 20L9 12l10-8v16z" }, { d: "M5 19V5" }], s, "none", 2.2),
    next: (s = 20) => svgIcon([{ d: "M5 4l10 8-10 8V4z" }, { d: "M19 5v14" }], s, "none", 2.2),
    check: (s = 20) => svgIcon([{ d: "M20 6L9 17l-5-5" }], s, "none", 2.6),
    close: (s = 18) => svgIcon([{ d: "M18 6L6 18M6 6l12 12" }], s, "none", 2.2),
    plus: (s = 20) => svgIcon([{ d: "M12 5v14M5 12h14" }], s, "none", 2.4),
    flame: (s = 16) => svgIcon([{ d: "M12 2c1 4-1 5 2 8 1 1 3 0 3-2 2 2 3 5 3 7a8 8 0 01-16 0c0-4 3-7 5-9 0 2 1 3 2 3 0-3 0-5 1-7z" }], s, "currentColor"),
    timer: (s = 16) => svgIcon([{ tag: "circle", cx: 12, cy: 13, r: 8 }, { d: "M12 9v4l2.5 2M9 2h6" }], s),
    trophy: (s = 18) => svgIcon([{ d: "M6 9H4a2 2 0 01-2-2V5h4M18 9h2a2 2 0 002-2V5h-4M8 21h8M12 17v4M6 4h12v6a6 6 0 01-12 0V4z" }], s),
    bookmark: (s = 20, filled = false) => svgIcon([{ d: "M6 3h12a1 1 0 011 1v17l-7-4-7 4V4a1 1 0 011-1z" }], s, filled ? "currentColor" : "none"),
    trash: (s = 18) => svgIcon([{ d: "M3 6h18M8 6V4h8v2M6 6l1 14h10l1-14" }], s),
    edit: (s = 18) => svgIcon([{ d: "M12 20h9M16.5 3.5a2.1 2.1 0 013 3L7 19l-4 1 1-4L16.5 3.5z" }], s),
    chevronR: (s = 18) => svgIcon([{ d: "M9 18l6-6-6-6" }], s),
    chevronL: (s = 18) => svgIcon([{ d: "M15 18l-6-6 6-6" }], s),
    dumbbell: (s = 20) => svgIcon([{ d: "M3 10v4M6 7v10M18 7v10M21 10v4M6 12h12" }], s),
    moon: (s = 19) => svgIcon([{ d: "M21 12.8A9 9 0 1111.2 3a7 7 0 009.8 9.8z" }], s, "currentColor"),
    sun: (s = 19) => svgIcon([{ tag: "circle", cx: 12, cy: 12, r: 4 }, { d: "M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" }], s),
    flag: (s = 19) => svgIcon([{ d: "M4 22V4h11l-1 4h6l-1 4h-5l1 4H4" }], s),
    grid: (s = 18) => svgIcon([{ tag: "rect", x: 3, y: 3, width: 7, height: 7, rx: 1.5 }, { tag: "rect", x: 14, y: 3, width: 7, height: 7, rx: 1.5 }, { tag: "rect", x: 3, y: 14, width: 7, height: 7, rx: 1.5 }, { tag: "rect", x: 14, y: 14, width: 7, height: 7, rx: 1.5 }], s),
    bell: (s = 19) => svgIcon([{ d: "M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9M13.7 21a2 2 0 01-3.4 0" }], s),
    download: (s = 19) => svgIcon([{ d: "M12 3v12m0 0l-5-5m5 5l5-5M4 20h16" }], s),
    upload: (s = 19) => svgIcon([{ d: "M12 15V3m0 0l-5 5m5-5l5 5M4 20h16" }], s),
    share: (s = 18) => svgIcon([{ tag: "circle", cx: 18, cy: 5, r: 3 }, { tag: "circle", cx: 6, cy: 12, r: 3 }, { tag: "circle", cx: 18, cy: 19, r: 3 }, { d: "M8.6 13.5l6.8 4M15.4 6.5l-6.8 4" }], s),
    copy: (s = 18) => svgIcon([{ tag: "rect", x: 9, y: 9, width: 13, height: 13, rx: 2 }, { d: "M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1" }], s),
    info: (s = 19) => svgIcon([{ tag: "circle", cx: 12, cy: 12, r: 9 }, { d: "M12 16v-4M12 8h.01" }], s),
    circle: (s = 22) => svgIcon([{ tag: "circle", cx: 12, cy: 12, r: 9 }], s),
    checkCircle: (s = 22) => svgIcon([{ tag: "circle", cx: 12, cy: 12, r: 9 }, { d: "M8.5 12.5l2.5 2.5 4.5-5" }], s)
  };

  function thumbNode(workout, size = 50) {
    const meta = catMeta(workout.category);
    if (workout.imageData) {
      const img = el("img", { class: "thumb", src: workout.imageData, alt: workout.title });
      img.style.width = `${size}px`;
      img.style.height = `${size}px`;
      img.style.minWidth = `${size}px`;
      return img;
    }
    const box = el("div", { class: `thumb ${meta.accent}` }, [
      workout.category === "CARDIO" ? ICONS.flame(size * 0.48)
        : workout.category === "CORE" ? ICONS.bolt(size * 0.48)
        : workout.category === "STRETCH" ? ICONS.sun(size * 0.48)
        : ICONS.dumbbell(size * 0.48)
    ]);
    box.style.width = `${size}px`;
    box.style.height = `${size}px`;
    box.style.minWidth = `${size}px`;
    return box;
  }

  function statsSnapshot() {
    const todayKey = dateKeyOf(new Date());
    const minutesByDate = {};
    const logsByDate = {};
    let todayMinutes = 0;
    let todayCalories = 0;
    let todaySessionsCount = 0;

    for (const log of state.logs) {
      minutesByDate[log.dateKey] = (minutesByDate[log.dateKey] || 0) + log.durationMinutes;
      (logsByDate[log.dateKey] ||= []).push(log);
      if (log.dateKey === todayKey) {
        todayMinutes += log.durationMinutes;
        todayCalories += log.caloriesBurned;
        todaySessionsCount += 1;
      }
    }

    const activeDates = new Set(Object.entries(minutesByDate).filter(([, m]) => m > 0).map(([k]) => k));
    let currentStreak = 0;
    if (activeDates.size) {
      const cursor = new Date();
      if (!activeDates.has(dateKeyOf(cursor))) cursor.setDate(cursor.getDate() - 1);
      while (activeDates.has(dateKeyOf(cursor))) {
        currentStreak++;
        cursor.setDate(cursor.getDate() - 1);
      }
    }

    const sorted = Array.from(activeDates).sort();
    let bestStreak = currentStreak;
    let cur = 0;
    let prevTime = null;
    for (const k of sorted) {
      const t = new Date(`${k}T00:00:00`).getTime();
      if (prevTime !== null && Math.round((t - prevTime) / 86400000) === 1) cur++;
      else cur = 1;
      if (cur > bestStreak) bestStreak = cur;
      prevTime = t;
    }

    return { todayKey, minutesByDate, logsByDate, todayMinutes, todayCalories, todaySessionsCount, currentStreak, bestStreak };
  }

  function createProgressSvg(fraction, radius, stroke, color) {
    const ns = "http://www.w3.org/2000/svg";
    const size = (radius + stroke) * 2;
    const svg = document.createElementNS(ns, "svg");
    svg.setAttribute("viewBox", `0 0 ${size} ${size}`);
    const cx = size / 2;
    const circ = 2 * Math.PI * radius;

    const track = document.createElementNS(ns, "circle");
    track.setAttribute("cx", cx);
    track.setAttribute("cy", cx);
    track.setAttribute("r", radius);
    track.setAttribute("fill", "none");
    track.setAttribute("stroke", "rgba(142,142,152,0.18)");
    track.setAttribute("stroke-width", stroke);
    svg.appendChild(track);

    const arc = document.createElementNS(ns, "circle");
    arc.setAttribute("cx", cx);
    arc.setAttribute("cy", cx);
    arc.setAttribute("r", radius);
    arc.setAttribute("fill", "none");
    arc.setAttribute("stroke", color);
    arc.setAttribute("stroke-width", stroke);
    arc.setAttribute("stroke-linecap", "round");
    arc.setAttribute("stroke-dasharray", `${circ}`);
    arc.setAttribute("stroke-dashoffset", `${circ * (1 - Math.max(0, Math.min(1, fraction)))}`);
    svg.appendChild(arc);

    return svg;
  }

  // Sheets
  function openSheet(renderFn) {
    sheetBody.innerHTML = "";
    renderFn(sheetBody);
    document.body.classList.add("sheet-open");
    sheetBackdrop.classList.remove("hidden");
  }

  function closeSheet() {
    sheetBackdrop.classList.add("hidden");
    document.body.classList.remove("sheet-open");
    document.documentElement.classList.remove("kb-open");
    document.documentElement.style.setProperty("--kb-inset", "0px");
    sheetBody.innerHTML = "";
  }

  sheetBackdrop.addEventListener("click", (e) => {
    if (e.target === sheetBackdrop) closeSheet();
  });

  function openWorkoutSummary(workout) {
    openSheet((body) => {
      const setsCount = workout.sets || 3;
      const totalRepsVal = workout.totalReps || ((workout.reps || 12) * setsCount);
      const perSet = distributeRepsPerSet(totalRepsVal, setsCount);
      const distLabel = formatRepsDistribution(totalRepsVal, setsCount);

      const pinBtn = el("button", {
        class: "icon-btn",
        "aria-label": "Hôm nay",
        onClick: () => {
          workout.inTodayPlan = !workout.inTodayPlan;
          if (workout.inTodayPlan) workout.inPrivateLibrary = true;
          saveState();
          render();
          openWorkoutSummary(workout);
          showToast(workout.inTodayPlan ? "Đã thêm vào Hôm nay" : "Đã bỏ khỏi Hôm nay");
        }
      }, [ICONS.bookmark(20, workout.inTodayPlan)]);
      if (workout.inTodayPlan) pinBtn.style.color = "var(--orange)";

      body.appendChild(el("div", { class: "top-header" }, [
        el("div", { class: "brand-group", style: "flex:1;min-width:0" }, [
          thumbNode(workout, 60),
          el("div", { style: "min-width:0" }, [
            el("h3", { style: "margin:0;font-size:19px", text: workout.title }),
            el("div", { class: "mono", style: "font-size:12px;color:var(--orange);font-weight:700;margin-top:3px", text: `${workout.durationMinutes}p · ${distLabel}` })
          ])
        ]),
        pinBtn
      ]));

      if (workout.muscleGroups && workout.muscleGroups.length) {
        body.appendChild(el("div", { class: "chip-wrap" }, workout.muscleGroups.map((m) =>
          el("span", { class: "pill", style: "font-size:12px;padding:4px 10px", text: m })
        )));
      }

      body.appendChild(el("div", { class: "stat-grid-3" }, [
        el("div", { class: "stat-box" }, [el("span", { text: "Số hiệp" }), el("strong", { class: "mono", text: String(setsCount) })]),
        el("div", { class: "stat-box" }, [el("span", { text: "Tổng SL" }), el("strong", { class: "mono", text: String(totalRepsVal) })]),
        el("div", { class: "stat-box" }, [el("span", { text: "Nghỉ hiệp" }), el("strong", { class: "mono", text: `${workout.restSeconds}s` })])
      ]));

      body.appendChild(el("div", { class: "chip-wrap" }, perSet.map((cnt, idx) =>
        el("span", { class: "per-set-pill mono", text: `H${idx + 1}: ${cnt}` })
      )));

      body.appendChild(el("div", { style: "display:grid;grid-template-columns:1fr 1.3fr;gap:10px" }, [
        el("button", {
          class: "btn-outline",
          onClick: () => openWorkoutEditor(workout)
        }, [ICONS.edit(17), "Chỉnh sửa"]),
        el("button", {
          class: "btn-primary",
          onClick: () => {
            closeSheet();
            startWorkout(workout);
          }
        }, [ICONS.play(18), "Bắt đầu"])
      ]));
    });
  }

  function openWorkoutEditor(existing = null) {
    let title = existing ? existing.title : "";
    const category = existing ? existing.category : "FULL_BODY";
    let sets = existing ? (existing.sets || 3) : 3;
    let totalReps = existing ? (existing.totalReps || ((existing.reps || 12) * sets)) : 36;
    const workSec = existing ? existing.workSeconds : state.settings.defaultWorkSeconds;
    let restSec = existing ? existing.restSeconds : state.settings.defaultRestSeconds;
    const globalBetweenRestSec = state.settings.defaultBetweenWorkoutRestSeconds || 60;
    let muscles = existing ? [...(existing.muscleGroups || [])] : [];
    let imageData = existing ? existing.imageData : null;
    const keepInToday = existing ? existing.inTodayPlan : false;

    const renderForm = (body) => {
      body.innerHTML = "";
      body.appendChild(el("h3", { style: "margin:0;font-size:21px", text: existing ? "Chỉnh sửa" : "Tạo bài" }));

      const fileInput = el("input", { type: "file", accept: "image/*", style: "display:none" });
      fileInput.addEventListener("change", () => {
        const file = fileInput.files?.[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
          const img = new Image();
          img.onload = () => {
            const canvas = document.createElement("canvas");
            const maxDim = 240;
            const scale = Math.min(1, maxDim / Math.max(img.width, img.height));
            canvas.width = Math.max(1, Math.round(img.width * scale));
            canvas.height = Math.max(1, Math.round(img.height * scale));
            canvas.getContext("2d").drawImage(img, 0, 0, canvas.width, canvas.height);
            imageData = canvas.toDataURL("image/jpeg", 0.72);
            renderForm(body);
          };
          img.src = reader.result;
        };
        reader.readAsDataURL(file);
      });

      const picker = el("div", { class: "photo-picker", onClick: () => fileInput.click() }, [
        imageData ? el("img", { src: imageData, alt: "Ảnh" }) : "Ảnh"
      ]);
      const titleInput = el("input", {
        class: "input",
        placeholder: "Tên bài tập",
        maxlength: 60,
        value: title,
        onInput: (e) => { title = e.target.value; }
      });
      body.appendChild(el("div", { style: "display:flex;gap:12px;align-items:center" }, [fileInput, picker, titleInput]));

      const allM = allMuscleGroups();
      body.appendChild(el("div", { style: "font-size:12px;color:var(--muted);font-weight:700", text: "Nhóm cơ" }));
      body.appendChild(el("div", { class: "chip-wrap" }, allM.map((m) => {
        const active = muscles.includes(m);
        return el("button", {
          class: `chip ${active ? "active" : ""}`,
          onClick: () => {
            muscles = active ? muscles.filter((x) => x !== m) : [...muscles, m];
            renderForm(body);
          },
          text: m
        });
      })));

      const previewWrap = el("div", { class: "per-set-preview" });
      const updatePreview = () => {
        previewWrap.innerHTML = "";
        const dist = distributeRepsPerSet(totalReps, sets);
        previewWrap.appendChild(el("div", { class: "per-set-preview-lbl", text: `Mỗi hiệp (${dist.length} hiệp)` }));
        previewWrap.appendChild(el("div", { class: "chip-wrap" }, dist.map((cnt, idx) =>
          el("span", { class: "per-set-pill mono", text: `H${idx + 1}: ${cnt}` })
        )));
      };
      updatePreview();

      const totalRepsInput = el("input", {
        type: "text",
        inputmode: "numeric",
        pattern: "[0-9]*",
        maxlength: 4,
        class: "total-reps-input",
        value: String(totalReps),
        onInput: (e) => {
          const digits = e.target.value.replace(/\D/g, "").slice(0, 4);
          if (e.target.value !== digits) e.target.value = digits;
          const val = parseInt(digits, 10);
          totalReps = Number.isNaN(val) ? 1 : Math.max(1, Math.min(2000, val));
          updatePreview();
        },
        onBlur: (e) => {
          totalReps = Math.max(1, Math.min(2000, Number(totalReps) || 1));
          e.target.value = String(totalReps);
          updatePreview();
        }
      });

      const totalRepsRow = el("div", { class: "stepper-row" }, [
        el("span", { style: "font-weight:700;font-size:14px", text: "Tổng số lượng" }),
        el("div", { class: "stepper-ctrl" }, [
          el("button", {
            type: "button",
            class: "stepper-btn",
            onClick: () => {
              totalReps = Math.max(1, totalReps - 1);
              totalRepsInput.value = String(totalReps);
              updatePreview();
            },
            text: "−"
          }),
          totalRepsInput,
          el("button", {
            type: "button",
            class: "stepper-btn plus",
            onClick: () => {
              totalReps = Math.min(2000, totalReps + 1);
              totalRepsInput.value = String(totalReps);
              updatePreview();
            },
            text: "+"
          })
        ])
      ]);

      const stepBox = el("div", { class: "card", style: "padding:10px 14px" }, [
        stepperRow("Số hiệp", String(sets), () => { sets = Math.max(1, sets - 1); renderForm(body); }, () => { sets = Math.min(20, sets + 1); renderForm(body); }),
        totalRepsRow,
        previewWrap,
        stepperRow("Nghỉ giữa hiệp", `${restSec}s`, () => { restSec = Math.max(5, restSec - 5); renderForm(body); }, () => { restSec = Math.min(180, restSec + 5); renderForm(body); })
      ]);
      body.appendChild(stepBox);

      body.appendChild(el("button", {
        class: "btn-primary",
        onClick: () => {
          const cleanTitle = title.trim();
          if (!cleanTitle) { showToast("Nhập tên bài"); return; }
          const safeEx = [cleanTitle];
          const safeTotalReps = Math.max(1, Math.min(2000, Number(totalReps) || 36));
          const totalSec = sets * workSec + Math.max(0, sets - 1) * restSec;
          const computedDuration = Math.max(1, Math.min(180, Math.ceil(totalSec / 60)));
          if (existing) {
            Object.assign(existing, {
              title: cleanTitle,
              category,
              durationMinutes: computedDuration,
              calories: computedDuration * 8,
              sets,
              totalReps: safeTotalReps,
              workSeconds: workSec,
              restSeconds: restSec,
              betweenWorkoutRestSeconds: globalBetweenRestSec,
              muscleGroups: muscles,
              exercises: safeEx,
              imageData,
              inTodayPlan: keepInToday,
              inPrivateLibrary: existing.inPrivateLibrary
            });
            showToast("Đã cập nhật");
          } else {
            state.workouts.unshift({
              id: `custom_${Date.now()}`,
              title: cleanTitle,
              category,
              durationMinutes: computedDuration,
              calories: computedDuration * 8,
              sets,
              totalReps: safeTotalReps,
              workSeconds: workSec,
              restSeconds: restSec,
              betweenWorkoutRestSeconds: globalBetweenRestSec,
              muscleGroups: muscles,
              exercises: safeEx,
              imageData,
              builtIn: false,
              inPrivateLibrary: true,
              inTodayPlan: false
            });
            workoutsSegment = "private";
            showToast("Đã lưu bài tập");
          }
          saveState();
          closeSheet();
          render();
        },
        text: "Lưu"
      }));
    };

    openSheet(renderForm);
  }

  function stepperRow(label, value, onMinus, onPlus) {
    return el("div", { class: "stepper-row" }, [
      el("span", { style: "font-weight:700;font-size:14px", text: label }),
      el("div", { class: "stepper-ctrl" }, [
        el("button", { class: "stepper-btn", onClick: onMinus, text: "−" }),
        el("span", { class: "stepper-val mono", text: value }),
        el("button", { class: "stepper-btn plus", onClick: onPlus, text: "+" })
      ])
    ]);
  }

  // Landscape 3-Zone Workout Session (Left 50%: Sets 25% + Workouts 25% | Right 50%: Clock)
  function startWorkout(wk) {
    const safeSets = Math.max(1, Math.min(20, wk.sets || 3));
    const safeTotal = Math.max(1, Math.min(2000, wk.totalReps || ((wk.reps || 12) * safeSets)));
    const targets = distributeRepsPerSet(safeTotal, safeSets);
    const setRest = wk.restSeconds || state.settings.defaultRestSeconds || 15;
    const workoutRest = state.settings.defaultBetweenWorkoutRestSeconds || 60;
    const items = [{
      id: `${wk.id}_0`,
      title: wk.title,
      category: wk.category,
      sets: safeSets,
      totalReps: safeTotal,
      setTargets: [...targets],
      completedSets: Array(safeSets).fill(false),
      workSeconds: wk.workSeconds || state.settings.defaultWorkSeconds,
      setRestSeconds: setRest,
      betweenWorkoutRestSeconds: workoutRest,
      imageData: wk.imageData
    }];
    beginSession(wk.title, wk.category, wk.calories || wk.durationMinutes * 8, items);
  }

  function startAllToday() {
    const list = state.workouts.filter((w) => w.inTodayPlan);
    if (!list.length) {
      if (state.workouts[0]) startWorkout(state.workouts[0]);
      return;
    }
    if (list.length === 1) {
      startWorkout(list[0]);
      return;
    }
    const globalWorkoutRest = state.settings.defaultBetweenWorkoutRestSeconds || 60;
    const items = list.map((wk, i) => {
      const safeSets = Math.max(1, Math.min(20, wk.sets || 3));
      const safeTotal = Math.max(1, Math.min(2000, wk.totalReps || ((wk.reps || 12) * safeSets)));
      return {
        id: `today_${wk.id}_${i}`,
        title: wk.title,
        category: wk.category,
        sets: safeSets,
        totalReps: safeTotal,
        setTargets: distributeRepsPerSet(safeTotal, safeSets),
        completedSets: Array(safeSets).fill(false),
        workSeconds: wk.workSeconds || state.settings.defaultWorkSeconds,
        setRestSeconds: wk.restSeconds || state.settings.defaultRestSeconds || 15,
        betweenWorkoutRestSeconds: globalWorkoutRest,
        imageData: wk.imageData
      };
    });
    beginSession("Hôm nay", list[0].category, list.reduce((a, b) => a + b.calories, 0), items);
  }

  function syncTodayPlanToCalendar() {
    state.dayPlans ||= {};
    const todayKey = dateKeyOf(new Date());
    const ids = state.workouts.filter((w) => w.inTodayPlan).map((w) => w.id);
    if (ids.length) state.dayPlans[todayKey] = ids;
    else delete state.dayPlans[todayKey];
  }

  function removeWorkoutFromAllDayPlans(workoutId) {
    if (!state.dayPlans) return;
    for (const key of Object.keys(state.dayPlans)) {
      const filtered = (state.dayPlans[key] || []).filter((id) => id !== workoutId);
      if (filtered.length) state.dayPlans[key] = filtered;
      else delete state.dayPlans[key];
    }
  }

  function getDayPlanIds(dateKey) {
    const todayKey = dateKeyOf(new Date());
    if (dateKey === todayKey) {
      return state.workouts.filter((w) => w.inTodayPlan).map((w) => w.id);
    }
    const raw = (state.dayPlans && state.dayPlans[dateKey]) || [];
    const validIds = new Set(state.workouts.map((w) => w.id));
    return raw.filter((id) => validIds.has(id));
  }

  function toggleWorkoutForDate(dateKey, wk) {
    const todayKey = dateKeyOf(new Date());
    state.dayPlans ||= {};
    if (dateKey === todayKey) {
      const next = !wk.inTodayPlan;
      wk.inTodayPlan = next;
      if (next) wk.inPrivateLibrary = true;
      syncTodayPlanToCalendar();
    } else {
      const current = getDayPlanIds(dateKey);
      const next = current.includes(wk.id)
        ? current.filter((id) => id !== wk.id)
        : [...current, wk.id];
      if (next.length) state.dayPlans[dateKey] = next;
      else delete state.dayPlans[dateKey];
    }
    saveState();
  }

  function startWorkoutsForDate(dateKey) {
    const ids = getDayPlanIds(dateKey);
    const byId = new Map(state.workouts.map((w) => [w.id, w]));
    const list = ids.map((id) => byId.get(id)).filter(Boolean);
    if (!list.length) return;
    if (list.length === 1) {
      startWorkout(list[0]);
      return;
    }
    const globalWorkoutRest = state.settings.defaultBetweenWorkoutRestSeconds || 60;
    const items = list.map((wk, i) => {
      const safeSets = Math.max(1, Math.min(20, wk.sets || 3));
      const safeTotal = Math.max(1, Math.min(2000, wk.totalReps || ((wk.reps || 12) * safeSets)));
      return {
        id: `day_${dateKey}_${wk.id}_${i}`,
        title: wk.title,
        category: wk.category,
        sets: safeSets,
        totalReps: safeTotal,
        setTargets: distributeRepsPerSet(safeTotal, safeSets),
        completedSets: Array(safeSets).fill(false),
        workSeconds: wk.workSeconds || state.settings.defaultWorkSeconds,
        setRestSeconds: wk.restSeconds || state.settings.defaultRestSeconds || 15,
        betweenWorkoutRestSeconds: globalWorkoutRest,
        imageData: wk.imageData
      };
    });
    const title = dateKey === dateKeyOf(new Date()) ? "Hôm nay" : formatShortDate(dateKey);
    beginSession(title, list[0].category, list.reduce((a, b) => a + b.calories, 0), items);
  }

  function setAllWorkoutsForDate(dateKey, selectAll) {
    const todayKey = dateKeyOf(new Date());
    const privateList = state.workouts.filter((w) => w.inPrivateLibrary);
    state.dayPlans ||= {};
    if (dateKey === todayKey) {
      state.workouts.forEach((w) => {
        if (w.inPrivateLibrary) w.inTodayPlan = selectAll;
        else if (!selectAll) w.inTodayPlan = false;
      });
      syncTodayPlanToCalendar();
    } else {
      if (selectAll && privateList.length) {
        state.dayPlans[dateKey] = privateList.map((w) => w.id);
      } else {
        delete state.dayPlans[dateKey];
      }
    }
    saveState();
  }

  function adjustWorkoutTotalReps(wk, delta) {
    const current = Number(wk.totalReps) || 1;
    const next = Math.max(1, Math.min(2000, current + delta));
    if (next === current) return;
    wk.totalReps = next;
    saveState();
    render();
  }

  function openCalendarDaySheet(dateKey) {
    openSheet((body) => {
      const paint = () => {
        body.innerHTML = "";
        const snap = statsSnapshot();
        const isToday = dateKey === snap.todayKey;
        const selectedIds = new Set(getDayPlanIds(dateKey));
        const privateWorkouts = state.workouts.filter((w) => w.inPrivateLibrary);
        const selectedPrivateCount = privateWorkouts.filter((w) => selectedIds.has(w.id)).length;
        const allSelected = privateWorkouts.length > 0 && selectedPrivateCount === privateWorkouts.length;
        const dayLogs = snap.logsByDate[dateKey] || [];
        const dayMinutes = snap.minutesByDate[dateKey] || 0;

        const subtitleParts = [`${selectedPrivateCount} bài đã chọn`];
        if (dayMinutes > 0) subtitleParts.push(`${dayMinutes}p đã tập`);

        body.appendChild(el("div", { class: "day-sheet-head" }, [
          el("div", { class: "day-sheet-title-wrap" }, [
            el("div", { class: "day-sheet-title-row" }, [
              el("h3", { class: "day-sheet-date mono", text: formatShortDate(dateKey) }),
              isToday ? el("span", { class: "pill", style: "font-size:11px;padding:3px 9px", text: "Hôm nay" }) : null
            ]),
            el("div", { class: "day-sheet-sub mono", text: subtitleParts.join(" · ") })
          ]),
          el("button", {
            class: "icon-btn soft",
            style: "width:40px;height:40px;min-width:40px",
            "aria-label": "Đóng",
            onClick: () => closeSheet()
          }, [ICONS.close(18)])
        ]));

        if (selectedIds.size > 0) {
          body.appendChild(el("button", {
            class: "btn-primary",
            onClick: () => {
              closeSheet();
              startWorkoutsForDate(dateKey);
            }
          }, [ICONS.play(18), `Bắt đầu (${selectedIds.size} bài)`]));
        }

        body.appendChild(el("div", { class: "day-sheet-section-head" }, [
          el("div", { class: "day-sheet-section-left" }, [
            el("span", { class: "day-sheet-section-title", text: "Kho riêng" }),
            el("span", { class: "pill mono", style: "font-size:11px;padding:3px 9px", text: `${selectedPrivateCount}/${privateWorkouts.length}` })
          ]),
          privateWorkouts.length ? el("button", {
            type: "button",
            class: `day-select-all-btn ${allSelected ? "active" : ""}`,
            onClick: () => {
              setAllWorkoutsForDate(dateKey, !allSelected);
              render();
              paint();
            }
          }, [
            allSelected ? ICONS.checkCircle(16) : ICONS.circle(16),
            allSelected ? "Bỏ chọn hết" : "Chọn hết"
          ]) : null
        ]));

        if (!privateWorkouts.length) {
          body.appendChild(el("div", {
            class: "card",
            style: "text-align:center;padding:22px 16px;color:var(--muted);cursor:pointer",
            onClick: () => {
              closeSheet();
              currentTab = "workouts";
              workoutsSegment = "private";
              render();
            },
            text: "Kho riêng chưa có bài tập. Nhấn để thêm bài."
          }));
        } else {
          const listWrap = el("div", { class: "day-sheet-list" });
          privateWorkouts.forEach((wk) => {
            const checked = selectedIds.has(wk.id);
            const meta = catMeta(wk.category);
            const checkNode = el("span", { class: `day-sheet-check ${checked ? "checked" : ""}` }, [
              checked ? ICONS.checkCircle(24) : ICONS.circle(24)
            ]);
            listWrap.appendChild(el("button", {
              type: "button",
              class: `workout-row day-sheet-item ${checked ? "selected-lib" : ""}`,
              onClick: () => {
                toggleWorkoutForDate(dateKey, wk);
                render();
                paint();
              }
            }, [
              el("span", { class: `accent-bar ${meta.accent}` }),
              thumbNode(wk, 46),
              el("div", { class: "row-info" }, [
                el("div", { class: "row-title", text: wk.title }),
                el("div", { class: "row-meta mono" }, [
                  el("span", { class: "metric-chip", text: `${wk.durationMinutes}p` }),
                  el("span", { class: "row-meta-text", text: `${formatRepsDistribution(wk.totalReps, wk.sets)} · ${wk.restSeconds}s` })
                ])
              ]),
              checkNode
            ]));
          });
          body.appendChild(listWrap);
        }

        if (dayLogs.length) {
          body.appendChild(el("div", { class: "day-sheet-section-head", style: "margin-top:4px" }, [
            el("span", { class: "day-sheet-section-title", text: "Đã tập ngày này" }),
            el("span", { class: "metric-chip emerald mono", text: `${dayMinutes}p` })
          ]));
          const logsWrap = el("div", { class: "day-sheet-list" });
          dayLogs.forEach((log) => {
            logsWrap.appendChild(el("div", { class: "workout-row", style: "cursor:default;padding:9px 6px 9px 12px" }, [
              el("span", { class: `accent-bar ${catMeta(log.category).accent}` }),
              el("div", { class: "row-info" }, [
                el("div", { class: "row-title", text: log.title }),
                el("div", { class: "row-meta mono", text: `${log.durationMinutes}p · ${log.caloriesBurned} kcal` })
              ]),
              el("button", {
                class: "icon-btn",
                "aria-label": "Xóa",
                onClick: () => {
                  state.logs = state.logs.filter((x) => x.id !== log.id);
                  saveState();
                  render();
                  paint();
                }
              }, [ICONS.trash(17)])
            ]));
          });
          body.appendChild(logsWrap);
        }
      };
      paint();
    });
  }

  function buildPrivateWorkoutsExportJson() {
    const privateList = state.workouts.filter((w) => w.inPrivateLibrary);
    const payload = {
      app: "NhipTap",
      version: 1,
      exportedAt: new Date().toISOString(),
      workouts: privateList.map((wk) => ({
        code: wk.id,
        title: wk.title,
        category: wk.category,
        durationMinutes: wk.durationMinutes,
        calories: wk.calories,
        sets: wk.sets,
        totalReps: wk.totalReps,
        workSeconds: wk.workSeconds,
        restSeconds: wk.restSeconds,
        betweenWorkoutRestSeconds: wk.betweenWorkoutRestSeconds,
        muscleGroups: Array.isArray(wk.muscleGroups) ? [...wk.muscleGroups] : [],
        exercises: Array.isArray(wk.exercises) ? [...wk.exercises] : [wk.title],
        inTodayPlan: Boolean(wk.inTodayPlan),
        ...(wk.imageData ? { imageBase64: wk.imageData } : {})
      }))
    };
    return {
      count: privateList.length,
      json: JSON.stringify(payload, null, 2),
      fileName: `nhiptap-kho-rieng-${dateKeyOf(new Date()).replace(/-/g, "")}.json`
    };
  }

  function importPrivateWorkoutsFromJson(rawJson) {
    try {
      const trimmed = String(rawJson || "").trim();
      if (!trimmed) { showToast("Dữ liệu trống"); return false; }
      const parsed = JSON.parse(trimmed);
      const list = Array.isArray(parsed) ? parsed : (parsed && Array.isArray(parsed.workouts) ? parsed.workouts : null);
      if (!list || !list.length) { showToast("Tệp không có bài tập hợp lệ"); return false; }

      const validCats = new Set(CATEGORIES.map((c) => c.key));
      let imported = 0;
      const cap = Math.min(list.length, 200);
      for (let i = 0; i < cap; i++) {
        const item = list[i];
        if (!item || typeof item !== "object") continue;
        const cleanTitle = String(item.title || "").trim().slice(0, 60);
        if (!cleanTitle) continue;

        const code = String(item.code || "").trim().slice(0, 80);
        const cat = validCats.has(String(item.category || "").toUpperCase())
          ? String(item.category).toUpperCase()
          : "FULL_BODY";
        const sets = Math.max(1, Math.min(20, Number(item.sets) || 3));
        const totalReps = Math.max(1, Math.min(2000, Number(item.totalReps) || ((Number(item.reps) || 12) * sets)));
        const workSeconds = Math.max(10, Math.min(300, Number(item.workSeconds) || state.settings.defaultWorkSeconds));
        const restSeconds = Math.max(5, Math.min(180, Number(item.restSeconds) || state.settings.defaultRestSeconds));
        const betweenWorkoutRestSeconds = Math.max(10, Math.min(300, Number(item.betweenWorkoutRestSeconds) || 60));
        const durationMinutes = Math.max(1, Math.min(180, Number(item.durationMinutes) || 10));
        const calories = Math.max(1, Math.min(3000, Number(item.calories) || durationMinutes * 8));
        const muscleGroups = Array.isArray(item.muscleGroups)
          ? Array.from(new Set(item.muscleGroups.map((m) => String(m || "").trim().slice(0, 30)).filter(Boolean))).slice(0, 20)
          : [];
        const exercises = Array.isArray(item.exercises) && item.exercises.length
          ? item.exercises.map((e) => String(e || "").trim().slice(0, 60)).filter(Boolean).slice(0, 50)
          : [cleanTitle];
        const rawImg = typeof item.imageBase64 === "string" ? item.imageBase64
          : (typeof item.imageData === "string" ? item.imageData : null);
        const safeImg = rawImg && rawImg.startsWith("data:image/") && rawImg.length < 3_000_000 ? rawImg : null;

        const existing = state.workouts.find((w) =>
          (code && w.id === code) || w.title.trim().toLowerCase() === cleanTitle.toLowerCase()
        );
        if (existing) {
          Object.assign(existing, {
            title: cleanTitle,
            category: cat,
            durationMinutes,
            calories,
            sets,
            totalReps,
            workSeconds,
            restSeconds,
            betweenWorkoutRestSeconds,
            muscleGroups,
            exercises: exercises.length ? exercises : [cleanTitle],
            imageData: safeImg || existing.imageData,
            inPrivateLibrary: true,
            inTodayPlan: existing.inTodayPlan || Boolean(item.inTodayPlan)
          });
        } else {
          state.workouts.unshift(normalizeWorkout({
            id: code && !state.workouts.some((w) => w.id === code) ? code : `custom_${Date.now()}_${i}`,
            title: cleanTitle,
            category: cat,
            durationMinutes,
            calories,
            sets,
            totalReps,
            workSeconds,
            restSeconds,
            betweenWorkoutRestSeconds,
            muscleGroups,
            exercises: exercises.length ? exercises : [cleanTitle],
            imageData: safeImg,
            builtIn: false,
            inPrivateLibrary: true,
            inTodayPlan: Boolean(item.inTodayPlan)
          }));
        }
        imported++;
      }

      if (!imported) { showToast("Tệp không có bài tập hợp lệ"); return false; }
      syncTodayPlanToCalendar();
      saveState();
      render();
      showToast(`Đã nhập ${imported} bài vào kho riêng`);
      return true;
    } catch {
      showToast("Tệp JSON không hợp lệ");
      return false;
    }
  }

  async function copyTextSafe(text) {
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        await navigator.clipboard.writeText(text);
        return true;
      }
    } catch {}
    try {
      const ta = document.createElement("textarea");
      ta.value = text;
      ta.setAttribute("readonly", "");
      ta.style.position = "fixed";
      ta.style.opacity = "0";
      document.body.appendChild(ta);
      ta.select();
      const ok = document.execCommand("copy");
      document.body.removeChild(ta);
      return ok;
    } catch {
      return false;
    }
  }

  function openPrivateExportSheet() {
    openSheet((body) => {
      const { count, json, fileName } = buildPrivateWorkoutsExportJson();
      let pasteDraft = "";
      let showPasteBox = false;

      const paint = () => {
        body.innerHTML = "";
        body.appendChild(el("div", { class: "day-sheet-head" }, [
          el("div", { class: "day-sheet-title-wrap" }, [
            el("h3", { style: "margin:0;font-size:20px;font-weight:800", text: "Xuất bài tập riêng tư" }),
            el("div", { class: "day-sheet-sub mono", text: `${count} bài trong kho riêng · định dạng JSON` })
          ]),
          el("button", {
            class: "icon-btn soft",
            style: "width:40px;height:40px;min-width:40px",
            "aria-label": "Đóng",
            onClick: () => closeSheet()
          }, [ICONS.close(18)])
        ]));

        body.appendChild(el("button", {
          type: "button",
          class: "btn-primary",
          disabled: count === 0,
          style: count === 0 ? "opacity:0.45;pointer-events:none" : "",
          onClick: () => {
            const blob = new Blob([json], { type: "application/json;charset=utf-8" });
            const url = URL.createObjectURL(blob);
            const a = document.createElement("a");
            a.href = url;
            a.download = fileName;
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            setTimeout(() => URL.revokeObjectURL(url), 1000);
            showToast(`Đã xuất ${count} bài tập riêng tư`);
            closeSheet();
          }
        }, [ICONS.download(19), `Tải tệp JSON (${count} bài)`]));

        body.appendChild(el("div", { style: "display:grid;grid-template-columns:1fr 1fr;gap:10px" }, [
          el("button", {
            type: "button",
            class: "btn-outline",
            disabled: count === 0,
            style: count === 0 ? "opacity:0.45;pointer-events:none" : "",
            onClick: async () => {
              if (navigator.share) {
                try {
                  const file = new File([json], fileName, { type: "application/json" });
                  if (navigator.canShare && navigator.canShare({ files: [file] })) {
                    await navigator.share({ title: "Kho bài tập riêng tư", files: [file] });
                    return;
                  }
                  await navigator.share({ title: "Kho bài tập riêng tư", text: json });
                  return;
                } catch {}
              }
              const ok = await copyTextSafe(json);
              showToast(ok ? "Đã sao chép JSON kho riêng" : "Không thể chia sẻ");
            }
          }, [ICONS.share(17), "Chia sẻ"]),
          el("button", {
            type: "button",
            class: "btn-outline",
            disabled: count === 0,
            style: count === 0 ? "opacity:0.45;pointer-events:none" : "",
            onClick: async () => {
              const ok = await copyTextSafe(json);
              showToast(ok ? "Đã sao chép JSON kho riêng" : "Không sao chép được");
            }
          }, [ICONS.copy(17), "Sao chép"])
        ]));

        body.appendChild(el("div", { style: "height:1px;background:var(--border);margin:2px 0" }));
        body.appendChild(el("div", { class: "day-sheet-section-title", text: "Nhập lại kho riêng" }));

        const fileInput = el("input", { type: "file", accept: ".json,application/json,text/plain", style: "display:none" });
        fileInput.addEventListener("change", () => {
          const f = fileInput.files?.[0];
          if (!f) return;
          const reader = new FileReader();
          reader.onload = () => {
            if (importPrivateWorkoutsFromJson(reader.result)) closeSheet();
          };
          reader.readAsText(f);
        });
        body.appendChild(fileInput);

        body.appendChild(el("div", { style: "display:grid;grid-template-columns:1fr 1fr;gap:10px" }, [
          el("button", {
            type: "button",
            class: "btn-outline",
            onClick: () => fileInput.click()
          }, [ICONS.upload(17), "Chọn tệp"]),
          el("button", {
            type: "button",
            class: "btn-outline",
            onClick: () => {
              showPasteBox = !showPasteBox;
              paint();
            }
          }, [ICONS.copy(17), "Dán JSON"])
        ]));

        if (showPasteBox) {
          const ta = el("textarea", {
            class: "textarea mono",
            rows: 4,
            placeholder: "Dán nội dung JSON kho riêng vào đây...",
            style: "font-size:13px;resize:vertical",
            onInput: (e) => { pasteDraft = e.target.value; }
          });
          ta.value = pasteDraft;
          body.appendChild(ta);
          body.appendChild(el("button", {
            type: "button",
            class: "btn-primary",
            onClick: () => {
              if (importPrivateWorkoutsFromJson(pasteDraft)) closeSheet();
            },
            text: "Nhập từ JSON đã dán"
          }));
        }

        body.appendChild(el("div", {
          class: "card",
          style: "padding:12px;font-size:12px;color:var(--muted);line-height:1.45",
          text: "Tệp JSON bao gồm toàn bộ bài tập riêng tư (số hiệp, tổng số lượng, thời gian nghỉ, nhóm cơ và ảnh) và tương thích cả Android lẫn bản Web."
        }));
      };
      paint();
    });
  }

  function beginSession(title, category, caloriesEstimate, items) {
    session = {
      title,
      category,
      caloriesEstimate,
      items,
      index: 0,
      setIndex: 0,
      phase: "WORK",
      setElapsed: 0,
      remaining: 0,
      totalPhase: 1,
      totalElapsed: 0,
      running: true
    };
    sessionOverlay.classList.remove("hidden");
    renderSession();
    startTimer();
  }

  function isExDone(ex) {
    return ex.completedSets.length > 0 && ex.completedSets.every(Boolean);
  }

  function startTimer() {
    clearInterval(timerId);
    timerId = setInterval(() => {
      if (!session || !session.running || session.phase === "COMPLETED") return;
      if (session.phase === "WORK") {
        session.setElapsed++;
        session.totalElapsed++;
      } else if (session.phase === "SET_REST" || session.phase === "WORKOUT_REST") {
        if (session.remaining > 1) {
          session.remaining--;
          session.totalElapsed++;
        } else {
          playBeep(true);
          session.phase = "WORK";
          session.setElapsed = 0;
          session.remaining = 0;
          session.totalPhase = 1;
          session.totalElapsed++;
        }
      }
      renderSession();
    }, 1000);
  }

  function completeCurrentSet() {
    if (!session) return;
    if (session.phase === "SET_REST" || session.phase === "WORKOUT_REST") {
      skipSessionRest();
      return;
    }
    if (session.phase === "COMPLETED") {
      finishSession(true);
      return;
    }
    const cur = session.items[session.index];
    if (!cur) return;
    const sIdx = Math.max(0, Math.min(cur.sets - 1, session.setIndex));
    cur.completedSets[sIdx] = true;

    let nextSet = -1;
    for (let i = sIdx + 1; i < cur.sets; i++) {
      if (!cur.completedSets[i]) { nextSet = i; break; }
    }
    if (nextSet === -1) nextSet = cur.completedSets.findIndex((d) => !d);

    if (nextSet >= 0) {
      playBeep(true);
      session.setIndex = nextSet;
      if (cur.setRestSeconds > 0) {
        session.phase = "SET_REST";
        session.remaining = cur.setRestSeconds;
        session.totalPhase = cur.setRestSeconds;
      } else {
        session.phase = "WORK";
        session.remaining = 0;
        session.totalPhase = 1;
      }
      session.setElapsed = 0;
      session.running = true;
      startTimer();
      renderSession();
      return;
    }

    let nextExIdx = -1;
    for (let i = session.index + 1; i < session.items.length; i++) {
      if (!isExDone(session.items[i])) { nextExIdx = i; break; }
    }
    if (nextExIdx === -1) nextExIdx = session.items.findIndex((ex) => !isExDone(ex));

    if (nextExIdx >= 0) {
      playBeep(true);
      const nextEx = session.items[nextExIdx];
      const nextExSet = Math.max(0, nextEx.completedSets.findIndex((d) => !d));
      session.index = nextExIdx;
      session.setIndex = nextExSet;
      if (cur.betweenWorkoutRestSeconds > 0) {
        session.phase = "WORKOUT_REST";
        session.remaining = cur.betweenWorkoutRestSeconds;
        session.totalPhase = cur.betweenWorkoutRestSeconds;
      } else {
        session.phase = "WORK";
        session.remaining = 0;
        session.totalPhase = 1;
      }
      session.setElapsed = 0;
      session.running = true;
      startTimer();
      renderSession();
      return;
    }

    clearInterval(timerId);
    playBeep(false);
    session.phase = "COMPLETED";
    session.running = false;
    session.remaining = 0;
    renderSession();
  }

  function skipSessionRest() {
    if (!session) return;
    if (session.phase !== "SET_REST" && session.phase !== "WORKOUT_REST") return;
    playBeep(true);
    session.phase = "WORK";
    session.setElapsed = 0;
    session.remaining = 0;
    session.totalPhase = 1;
    session.running = true;
    startTimer();
    renderSession();
  }

  function onTapSessionSet(setIdx) {
    if (!session) return;
    const cur = session.items[session.index];
    if (!cur || setIdx < 0 || setIdx >= cur.sets) return;
    if (session.phase === "WORK" && setIdx === session.setIndex && !cur.completedSets[setIdx]) {
      completeCurrentSet();
      return;
    }
    if (cur.completedSets[setIdx]) {
      cur.completedSets[setIdx] = false;
    }
    session.setIndex = setIdx;
    session.phase = "WORK";
    session.setElapsed = 0;
    session.remaining = 0;
    session.totalPhase = 1;
    session.running = true;
    startTimer();
    renderSession();
  }

  function selectSessionExercise(exIdx) {
    if (!session || !session.items[exIdx]) return;
    const target = session.items[exIdx];
    const firstOpen = target.completedSets.findIndex((d) => !d);
    session.index = exIdx;
    session.setIndex = firstOpen >= 0 ? firstOpen : 0;
    session.phase = "WORK";
    session.setElapsed = 0;
    session.remaining = 0;
    session.totalPhase = 1;
    session.running = true;
    startTimer();
    renderSession();
  }

  function finishSession(saveLog) {
    clearInterval(timerId);
    if (saveLog && session) {
      const doneEx = session.items.filter(isExDone).length;
      const doneSets = session.items.reduce((acc, ex) => acc + ex.completedSets.filter(Boolean).length, 0);
      const totalSets = Math.max(1, session.items.reduce((acc, ex) => acc + ex.sets, 0));
      const elapsedSec = Math.max(1, Math.round(session.totalElapsed || 0));
      const mins = Math.max(1, Math.min(360, Math.floor((elapsedSec + 30) / 60)));
      const mm = String(Math.floor(elapsedSec / 60)).padStart(2, "0");
      const ss = String(elapsedSec % 60).padStart(2, "0");
      const cals = Math.max(5, Math.round(session.caloriesEstimate * Math.max(0.2, doneSets / totalSets)));
      state.logs.unshift({
        id: `log_${Date.now()}`,
        title: session.title,
        category: session.category,
        durationMinutes: mins,
        caloriesBurned: cals,
        completedCount: Math.max(1, doneEx),
        dateKey: dateKeyOf(new Date()),
        createdAt: Date.now()
      });
      saveState();
      playBeep(false);
      showToast(`Đã lưu ${mm}:${ss} · +${mins}p`);
    }
    session = null;
    sessionOverlay.classList.add("hidden");
    render();
  }

  function renderSession() {
    if (!session) return;
    const isSetRest = session.phase === "SET_REST";
    const isWorkoutRest = session.phase === "WORKOUT_REST";
    const isRest = isSetRest || isWorkoutRest;
    const isCompleted = session.phase === "COMPLETED";

    sessionOverlay.classList.toggle("phase-work", session.phase === "WORK");
    sessionOverlay.classList.toggle("phase-set-rest", isSetRest);
    sessionOverlay.classList.toggle("phase-workout-rest", isWorkoutRest);
    sessionOverlay.classList.toggle("phase-completed", isCompleted);

    const cur = session.items[session.index];
    const safeSetIdx = cur ? Math.max(0, Math.min(cur.sets - 1, session.setIndex)) : 0;
    const curTargetReps = cur ? (cur.setTargets[safeSetIdx] || 0) : 0;
    const totalSetsAll = Math.max(1, session.items.reduce((a, b) => a + b.sets, 0));
    const doneSetsAll = session.items.reduce((a, b) => a + b.completedSets.filter(Boolean).length, 0);
    const doneWorkouts = session.items.filter(isExDone).length;
    const overallPct = (doneSetsAll / totalSetsAll) * 100;

    const color = isSetRest || isCompleted ? "var(--emerald)" : isWorkoutRest ? "var(--amber)" : "var(--orange)";
    const badgeCls = isSetRest || isCompleted ? "emerald" : isWorkoutRest ? "amber" : "";
    const sweep = isRest
      ? session.remaining / Math.max(1, session.totalPhase)
      : isCompleted
        ? 1
        : Math.max(0.15, Math.min(1, ((cur ? cur.completedSets.filter(Boolean).length : 0) + 0.35) / Math.max(1, cur?.sets || 1)));
    const showSec = isRest ? session.remaining : isCompleted ? session.totalElapsed : session.setElapsed;
    const mm = String(Math.floor(showSec / 60)).padStart(2, "0");
    const ss = String(showSec % 60).padStart(2, "0");

    sessionOverlay.innerHTML = "";
    sessionOverlay.appendChild(el("div", { class: "session-bar" }, [
      el("div", { class: "session-bar-fill", style: `width:${overallPct}%` })
    ]));

    // FAR-LEFT 1/4: SETS PANEL
    const setsListEl = el("div", { class: "session-list" });
    if (cur) {
      cur.setTargets.forEach((repsVal, sIdx) => {
        const isDone = Boolean(cur.completedSets[sIdx]);
        const isActive = sIdx === safeSetIdx && !isCompleted;
        setsListEl.appendChild(el("button", {
          class: `set-row ${isActive ? "active" : ""} ${isDone ? "done" : ""}`,
          onClick: () => onTapSessionSet(sIdx)
        }, [
          el("div", { style: "flex:1;min-width:0" }, [
            el("div", {
              style: `font-size:13px;font-weight:700;${isDone ? "text-decoration:line-through;color:var(--muted)" : "color:var(--text)"}`,
              text: `Hiệp ${sIdx + 1}`
            }),
            isActive && isRest ? el("div", { style: `font-size:10px;font-weight:700;color:${color}`, text: "Sắp tập" }) : null
          ]),
          el("span", { class: "set-reps-badge mono", text: String(repsVal) }),
          el("span", {
            style: `color:${isDone ? "var(--emerald)" : isActive ? color : "var(--muted)"};display:inline-flex`,
            title: isDone ? "Đã xong" : "Chưa xong"
          }, [isDone ? ICONS.checkCircle(18) : ICONS.circle(18)])
        ]));
      });
    }
    const setsPanel = el("div", { class: "session-panel" }, [
      el("div", { class: "session-panel-head" }, [
        el("span", { text: "Các hiệp" }),
        el("span", { class: `pill ${badgeCls} mono`, style: "padding:2px 8px;font-size:11px", text: cur ? `${cur.completedSets.filter(Boolean).length}/${cur.sets}` : "0/0" })
      ]),
      setsListEl,
      cur ? el("div", { class: "session-panel-foot mono" }, [
        el("span", { style: "color:var(--emerald)", text: `Hiệp ${cur.setRestSeconds}s` }),
        el("span", { style: "color:var(--amber)", text: `Bài ${cur.betweenWorkoutRestSeconds}s` })
      ]) : null
    ]);

    // MID-LEFT 1/4: WORKOUTS QUEUE PANEL
    const workoutsListEl = el("div", { class: "session-list" });
    session.items.forEach((ex, i) => {
      const done = isExDone(ex);
      const doneCountEx = ex.completedSets.filter(Boolean).length;
      const isActive = i === session.index;
      workoutsListEl.appendChild(el("button", {
        class: `check-row ${isActive ? "active" : ""} ${done ? "done" : ""}`,
        onClick: () => selectSessionExercise(i)
      }, [
        el("span", { class: "mono", style: `font-size:11px;font-weight:700;color:${isActive ? color : "var(--muted)"}`, text: String(i + 1).padStart(2, "0") }),
        el("div", { class: "row-info" }, [
          el("div", {
            class: "row-title",
            style: `font-size:13px;${done ? "text-decoration:line-through;color:var(--muted)" : "color:var(--text)"}`,
            text: ex.title
          }),
          el("div", { class: "mono", style: `font-size:11px;color:${isActive ? color : "var(--muted)"}`, text: `${doneCountEx}/${ex.sets} · ${ex.totalReps}` })
        ]),
        done ? el("span", { style: "color:var(--emerald);display:inline-flex" }, [ICONS.checkCircle(16)]) : null
      ]));
    });
    const workoutsPanel = el("div", { class: "session-panel" }, [
      el("div", { class: "session-panel-head" }, [
        el("span", { text: "Bài tập" }),
        el("span", { class: `pill ${doneWorkouts === session.items.length ? "emerald" : ""} mono`, style: "padding:2px 8px;font-size:11px", text: `${doneWorkouts}/${session.items.length}` })
      ]),
      workoutsListEl
    ]);

    const leftSplit = el("div", { class: "session-left-split" }, [setsPanel, workoutsPanel]);

    // RIGHT HALF (50%): PRECISION CLOCK & PHASE CONTROLS
    const phaseLabel = isSetRest
      ? "Nghỉ giữa hiệp"
      : isWorkoutRest
        ? "Nghỉ giữa bài"
        : isCompleted
          ? "Hoàn thành"
          : `Tập · H${safeSetIdx + 1}/${cur?.sets || 1}`;
    const clockSub = isSetRest
      ? `Tiếp: H${safeSetIdx + 1} · ${curTargetReps}`
      : isWorkoutRest
        ? `Bài tiếp · H${safeSetIdx + 1} (${curTargetReps})`
        : isCompleted
          ? `${doneSetsAll}/${totalSetsAll} hiệp`
          : `${curTargetReps} lần`;

    const clockWrap = el("div", { class: "clock-wrap" }, [
      createProgressSvg(sweep, 86, 11, color),
      el("div", { class: "clock-center" }, [
        el("div", { class: "clock-digits mono", text: `${mm}:${ss}` }),
        el("div", { class: `clock-badge mono ${badgeCls}`, text: clockSub }),
        el("div", { class: "clock-ex", text: cur?.title || "" })
      ])
    ]);

    let controlsEl;
    if (isCompleted) {
      controlsEl = el("div", { class: "phase-action-row" }, [
        el("button", { class: "btn-phase-main emerald", onClick: () => finishSession(true) }, [ICONS.check(20), "Lưu buổi tập"])
      ]);
    } else if (isRest) {
      controlsEl = el("div", { class: "phase-action-row" }, [
        el("button", {
          class: "btn-outline mono",
          style: "min-height:50px;padding:0 12px",
          onClick: () => {
            session.remaining = Math.min(600, session.remaining + 10);
            session.totalPhase = Math.max(session.totalPhase, session.remaining);
            renderSession();
          },
          text: "+10s"
        }),
        el("button", {
          class: `btn-phase-main ${badgeCls}`,
          onClick: skipSessionRest
        }, [ICONS.next(18), "Bỏ qua nghỉ"]),
        el("button", {
          class: "icon-btn soft",
          style: "width:42px;height:42px;min-width:42px",
          "aria-label": session.running ? "Tạm dừng" : "Chạy",
          onClick: () => {
            session.running = !session.running;
            if (session.running) startTimer(); else clearInterval(timerId);
            renderSession();
          }
        }, [session.running ? ICONS.pause(19) : ICONS.play(20)])
      ]);
    } else {
      controlsEl = el("div", { class: "phase-action-row" }, [
        el("button", {
          class: "icon-btn soft",
          style: "width:40px;height:40px;min-width:40px",
          "aria-label": "Bài trước",
          onClick: () => selectSessionExercise(Math.max(0, session.index - 1))
        }, [ICONS.prev(18)]),
        el("button", {
          class: "btn-phase-main",
          onClick: completeCurrentSet
        }, [ICONS.check(19), "Xong hiệp"]),
        el("button", {
          class: "icon-btn soft",
          style: "width:40px;height:40px;min-width:40px",
          "aria-label": session.running ? "Tạm dừng" : "Chạy",
          onClick: () => {
            session.running = !session.running;
            if (session.running) startTimer(); else clearInterval(timerId);
            renderSession();
          }
        }, [session.running ? ICONS.pause(18) : ICONS.play(20)]),
        el("button", {
          class: "icon-btn soft",
          style: "width:40px;height:40px;min-width:40px",
          "aria-label": "Bài tiếp",
          onClick: () => {
            if (session.index < session.items.length - 1) selectSessionExercise(session.index + 1);
            else finishSession(true);
          }
        }, [ICONS.next(18)])
      ]);
    }

    const rightClockPane = el("div", { class: "session-clock-pane" }, [
      el("div", { class: "session-top" }, [
        el("button", { class: "icon-btn soft", "aria-label": "Thoát", onClick: () => finishSession(false) }, [ICONS.close(19)]),
        el("span", { class: `pill ${badgeCls}`, text: phaseLabel }),
        el("button", { class: "icon-btn", style: "background:var(--emerald);color:#fff", "aria-label": "Xong", onClick: () => finishSession(true) }, [ICONS.check(20)])
      ]),
      clockWrap,
      controlsEl
    ]);

    sessionOverlay.appendChild(el("div", { class: "session-grid" }, [leftSplit, rightClockPane]));
  }

  function buildWeeklyDurationChart(snap) {
    const mon = new Date();
    const diff = (mon.getDay() + 6) % 7;
    mon.setDate(mon.getDate() - diff);
    const weekEntries = [];
    for (let i = 0; i < 7; i++) {
      const d = new Date(mon);
      d.setDate(mon.getDate() + i);
      const k = dateKeyOf(d);
      weekEntries.push({
        label: WEEKDAYS[i],
        mins: snap.minutesByDate[k] || 0,
        isToday: k === snap.todayKey
      });
    }
    const weeklyTotal = weekEntries.reduce((sum, item) => sum + item.mins, 0);
    const activeDays = weekEntries.filter((item) => item.mins > 0).length;
    const peakMinutes = Math.max(0, ...weekEntries.map((item) => item.mins));
    const maxScale = Math.max(peakMinutes, 10);

    const weekCard = el("div", { class: "card week-card" });
    weekCard.appendChild(el("div", { class: "week-card-head" }, [
      el("div", { class: "week-card-meta" }, [
        el("span", { class: "metric-chip mono" }, [ICONS.timer(13), `${weeklyTotal}p`]),
        el("span", { class: "week-days-count mono", text: `${activeDays}/7 ngày` })
      ]),
      el("span", { class: "week-peak-mark mono", text: peakMinutes > 0 ? `Đỉnh ${peakMinutes}p` : "Tuần này" })
    ]));

    const strip = el("div", { class: "week-strip" });
    weekEntries.forEach(({ label, mins, isToday }) => {
      const isPeak = peakMinutes > 0 && mins === peakMinutes;
      const fillH = mins > 0 ? Math.max(14, Math.min(100, Math.round((mins / maxScale) * 100))) : 0;
      strip.appendChild(el("div", { class: "week-col" }, [
        el("span", {
          class: `week-min mono ${isPeak ? "met" : mins > 0 ? "has" : ""}`,
          text: `${mins}p`
        }),
        el("div", { class: `week-track ${isToday ? "today" : ""}` }, [
          fillH > 0 ? el("div", {
            class: `week-fill ${isPeak || isToday ? "met" : ""}`,
            style: `height:${fillH}%`
          }) : null
        ]),
        el("span", { class: `week-lbl ${isToday ? "today" : ""}`, text: label })
      ]));
    });
    weekCard.appendChild(strip);
    return weekCard;
  }

  // Screens
  function renderToday(snap) {
    const todayList = state.workouts.filter((w) => w.inTodayPlan);
    const now = new Date();
    const dateBadge = `${String(now.getDate()).padStart(2, "0")}/${String(now.getMonth() + 1).padStart(2, "0")}`;

    screenRoot.appendChild(el("div", { class: "top-header" }, [
      el("div", { class: "brand-group" }, [
        el("div", { class: "brand-mark" }, [ICONS.bolt(22)]),
        el("div", {}, [
          el("h1", { class: "page-title", text: "Hôm nay" }),
          el("div", { class: "page-sub mono", text: dateBadge })
        ])
      ]),
      el("span", { class: "pill amber mono" }, [ICONS.flame(16), String(snap.currentStreak)])
    ]));

    screenRoot.appendChild(el("div", { class: "hero-card" }, [
      el("div", { class: "hero-row" }, [
        el("div", { style: "min-width:0;flex:1" }, [
          el("div", { class: "hero-label", text: "Thời gian tập hôm nay" }),
          el("div", { class: "hero-value" }, [
            el("span", { class: "hero-big mono", text: String(snap.todayMinutes) }),
            el("span", { class: "hero-unit", text: "phút" })
          ]),
          el("div", { class: "chip-row" }, [
            el("span", { class: "metric-chip emerald mono" }, [ICONS.checkCircle(13), `${snap.todaySessionsCount} buổi`]),
            el("span", { class: "metric-chip mono" }, [ICONS.flame(13), String(snap.todayCalories)])
          ])
        ]),
        el("div", { class: "hero-timer-badge" }, [ICONS.timer(30)])
      ]),
      el("button", { class: "btn-primary", onClick: startAllToday }, [ICONS.play(22), "Bắt đầu"])
    ]));

    screenRoot.appendChild(el("div", { class: "section-head" }, [
      el("div", { class: "section-head-left" }, [
        el("h2", { class: "section-title", text: "Bài tập" }),
        el("span", { class: "pill mono", style: "padding:2px 9px;font-size:12px", text: String(todayList.length) })
      ]),
      el("button", {
        class: "icon-btn soft",
        "aria-label": "Bài tập",
        onClick: () => { currentTab = "workouts"; render(); }
      }, [ICONS.plus(19)])
    ]));

    if (!todayList.length) {
      screenRoot.appendChild(el("div", {
        class: "card",
        style: "text-align:center;padding:28px;color:var(--muted);cursor:pointer",
        onClick: () => { currentTab = "workouts"; render(); },
        text: "Chưa có bài"
      }));
    } else {
      todayList.forEach((wk) => {
        screenRoot.appendChild(el("div", { class: "workout-row today-reps-row", onClick: () => openWorkoutSummary(wk) }, [
          thumbNode(wk, 60),
          el("div", { class: "today-reps-info" }, [
            el("div", { class: "today-reps-total mono", text: String(wk.totalReps) }),
            el("div", { class: "today-reps-split mono", text: formatRepsDistribution(wk.totalReps, wk.sets) })
          ]),
          el("div", { class: "today-reps-ctrl" }, [
            el("button", {
              type: "button",
              class: "today-step-btn",
              "aria-label": "Giảm số lượng",
              onClick: (e) => {
                e.stopPropagation();
                adjustWorkoutTotalReps(wk, -1);
              },
              text: "−"
            }),
            el("button", {
              type: "button",
              class: "today-step-btn plus",
              "aria-label": "Tăng số lượng",
              onClick: (e) => {
                e.stopPropagation();
                adjustWorkoutTotalReps(wk, 1);
              },
              text: "+"
            })
          ])
        ]));
      });
    }
  }

  function renderProgress(snap) {
    const prefix = `${calYear}-${String(calMonth + 1).padStart(2, "0")}`;
    const monthEntries = Object.entries(snap.minutesByDate).filter(([k, m]) => k.startsWith(prefix) && m > 0);
    const monthMin = monthEntries.reduce((a, [, m]) => a + m, 0);

    screenRoot.appendChild(el("div", { class: "banner-card" }, [
      el("div", {}, [
        el("h1", { class: "page-title", text: "Tiến độ" }),
        el("div", { class: "chip-row" }, [
          el("span", { class: "metric-chip mono" }, [ICONS.timer(13), `${monthMin}p`]),
          el("span", { class: "metric-chip emerald mono", text: `${monthEntries.length} ngày` })
        ])
      ]),
      el("div", { class: "icon-badge", style: "width:44px;height:44px" }, [ICONS.trophy(22)])
    ]));

    // Heatmap
    const firstDay = new Date(calYear, calMonth, 1);
    const leadBlanks = (firstDay.getDay() + 6) % 7;
    const daysInMonth = new Date(calYear, calMonth + 1, 0).getDate();
    const monthMax = Math.max(0, ...monthEntries.map(([, m]) => m));

    const grid = el("div", { class: "heat-grid" });
    for (let i = 0; i < leadBlanks; i++) grid.appendChild(el("div", { class: "heat-cell blank" }));
    for (let d = 1; d <= daysInMonth; d++) {
      const k = `${prefix}-${String(d).padStart(2, "0")}`;
      const mins = snap.minutesByDate[k] || 0;
      const ratio = monthMax > 0 ? mins / monthMax : 0;
      const lvl = mins <= 0 ? "" : ratio > 0.80 ? "lvl-4" : ratio > 0.55 ? "lvl-3" : ratio > 0.25 ? "lvl-2" : "lvl-1";
      const hasPlan = getDayPlanIds(k).length > 0;
      grid.appendChild(el("button", {
        class: `heat-cell ${lvl} ${k === snap.todayKey ? "today" : ""} ${k === selectedDateKey ? "selected" : ""} ${hasPlan ? "has-plan" : ""}`,
        onClick: () => {
          selectedDateKey = k;
          render();
          openCalendarDaySheet(k);
        }
      }, [
        el("span", { text: String(d) }),
        hasPlan ? el("span", { class: "heat-dot" }) : null
      ]));
    }

    screenRoot.appendChild(el("div", { class: "card" }, [
      el("div", { class: "heat-header" }, [
        el("button", {
          class: "icon-btn soft",
          style: "width:38px;height:38px;min-width:38px",
          onClick: () => {
            if (calMonth === 0) { calMonth = 11; calYear--; } else calMonth--;
            render();
          }
        }, [ICONS.chevronL(18)]),
        el("span", { class: "pill mono", text: `${String(calMonth + 1).padStart(2, "0")} / ${calYear}` }),
        el("button", {
          class: "icon-btn soft",
          style: "width:38px;height:38px;min-width:38px",
          onClick: () => {
            if (calMonth === 11) { calMonth = 0; calYear++; } else calMonth++;
            render();
          }
        }, [ICONS.chevronR(18)])
      ]),
      el("div", { class: "heat-weekdays" }, WEEKDAYS.map((w) => el("div", { text: w }))),
      grid,
      el("div", { class: "heat-legend" }, [0, 1, 2, 3, 4].map((lv) =>
        el("span", { class: "swatch", style: `background:var(--heat-${lv})` })
      ))
    ]));

    screenRoot.appendChild(el("div", { class: "kpi-grid" }, [
      el("div", { class: "kpi-card" }, [el("div", { class: "icon-badge" }, [ICONS.flame(17)]), el("span", { class: "kpi-val mono", text: String(snap.currentStreak) })]),
      el("div", { class: "kpi-card" }, [el("div", { class: "icon-badge amber" }, [ICONS.trophy(17)]), el("span", { class: "kpi-val mono", text: String(snap.bestStreak) })]),
      el("div", { class: "kpi-card" }, [el("div", { class: "icon-badge emerald" }, [ICONS.timer(17)]), el("span", { class: "kpi-val mono", text: `${monthMin}p` })])
    ]));

    // Unified 7-day weekly training duration chart
    screenRoot.appendChild(buildWeeklyDurationChart(snap));

    const selLogs = snap.logsByDate[selectedDateKey] || [];
    const selMin = snap.minutesByDate[selectedDateKey] || 0;
    const selCal = selLogs.reduce((a, b) => a + b.caloriesBurned, 0);
    const selPlanCount = getDayPlanIds(selectedDateKey).length;
    screenRoot.appendChild(el("button", {
      type: "button",
      class: "card day-summary-btn",
      onClick: () => openCalendarDaySheet(selectedDateKey)
    }, [
      el("strong", { class: "mono", text: formatShortDate(selectedDateKey) }),
      el("div", { style: "display:flex;gap:8px;align-items:center" }, [
        selPlanCount > 0 ? el("span", { class: "metric-chip mono", text: `${selPlanCount} bài` }) : null,
        el("span", { class: "metric-chip mono" }, [ICONS.timer(13), `${selMin}p`]),
        el("span", { class: "metric-chip amber mono" }, [ICONS.flame(13), String(selCal)]),
        ICONS.chevronR(16)
      ])
    ]));

    const showLogs = selLogs.length ? selLogs : state.logs.slice(0, 12);
    showLogs.forEach((log) => {
      screenRoot.appendChild(el("div", { class: "workout-row", style: "cursor:default" }, [
        el("span", { class: `accent-bar ${catMeta(log.category).accent}` }),
        el("div", { class: "row-info" }, [
          el("div", { class: "row-title", text: log.title }),
          el("div", { class: "row-meta mono", text: `${log.durationMinutes}p · ${log.caloriesBurned} · ${formatShortDate(log.dateKey)}` })
        ]),
        el("button", {
          class: "icon-btn",
          "aria-label": "Xóa",
          onClick: () => {
            state.logs = state.logs.filter((x) => x.id !== log.id);
            saveState();
            render();
          }
        }, [ICONS.trash(18)])
      ]));
    });
  }

  function renderWorkouts() {
    const privateList = state.workouts.filter((w) => w.inPrivateLibrary);
    const libList = state.workouts.filter((w) => w.builtIn);
    const base = workoutsSegment === "private" ? privateList : libList;
    const shown = base.filter((w) =>
      !filterMuscle || (w.muscleGroups || []).includes(filterMuscle)
    );

    screenRoot.appendChild(el("div", { class: "top-header" }, [
      el("h1", { class: "page-title", text: "Bài tập" }),
      el("div", { style: "display:flex;align-items:center;gap:8px" }, [
        workoutsSegment === "private" ? el("button", {
          type: "button",
          class: "day-select-all-btn",
          onClick: () => openPrivateExportSheet()
        }, [ICONS.share(15), "Xuất"]) : null,
        el("span", { class: "pill mono", text: String(shown.length) })
      ])
    ]));

    screenRoot.appendChild(el("div", { class: "segmented" }, [
      el("button", {
        class: `seg-btn ${workoutsSegment === "private" ? "active" : ""}`,
        onClick: () => { workoutsSegment = "private"; render(); },
        text: `Riêng tư (${privateList.length})`
      }),
      el("button", {
        class: `seg-btn ${workoutsSegment === "library" ? "active" : ""}`,
        onClick: () => { workoutsSegment = "library"; render(); },
        text: `Kho sẵn (${libList.length})`
      })
    ]));

    const filters = el("div", { class: "h-scroll" }, [
      el("button", {
        class: `chip ${!filterMuscle ? "active" : ""}`,
        onClick: () => { filterMuscle = null; render(); }
      }, [ICONS.grid(14), "Tất cả"]),
      ...allMuscleGroups().map((m) => el("button", {
        class: `chip ${filterMuscle === m ? "active" : ""}`,
        onClick: () => { filterMuscle = filterMuscle === m ? null : m; render(); },
        text: m
      }))
    ]);
    screenRoot.appendChild(filters);

    if (!shown.length) {
      screenRoot.appendChild(el("div", {
        class: "card",
        style: "text-align:center;padding:28px;color:var(--muted);cursor:pointer",
        onClick: () => openWorkoutEditor(null),
        text: "Tạo bài"
      }));
    } else {
      shown.forEach((wk) => {
        const meta = catMeta(wk.category);
        const actions = [];
        if (workoutsSegment === "private") {
          const pin = el("button", {
            class: "icon-btn",
            "aria-label": "Hôm nay",
            onClick: (e) => {
              e.stopPropagation();
              wk.inTodayPlan = !wk.inTodayPlan;
              syncTodayPlanToCalendar();
              saveState();
              render();
            }
          }, [ICONS.bookmark(19, wk.inTodayPlan)]);
          if (wk.inTodayPlan) pin.style.color = "var(--orange)";
          actions.push(pin);
          actions.push(el("button", {
            class: "icon-btn",
            "aria-label": "Xóa",
            onClick: (e) => {
              e.stopPropagation();
              if (wk.builtIn) {
                wk.inPrivateLibrary = false;
                wk.inTodayPlan = false;
              } else {
                state.workouts = state.workouts.filter((x) => x.id !== wk.id);
                removeWorkoutFromAllDayPlans(wk.id);
              }
              syncTodayPlanToCalendar();
              saveState();
              render();
            }
          }, [ICONS.trash(18)]));
        } else {
          actions.push(el("button", {
            class: "icon-btn soft",
            style: "width:36px;height:36px;min-width:36px",
            "aria-label": "Bắt đầu",
            onClick: (e) => { e.stopPropagation(); startWorkout(wk); }
          }, [ICONS.play(17)]));
          const chk = el("button", {
            class: "icon-btn",
            "aria-label": "Kho riêng",
            onClick: (e) => {
              e.stopPropagation();
              wk.inPrivateLibrary = !wk.inPrivateLibrary;
              if (!wk.inPrivateLibrary) wk.inTodayPlan = false;
              syncTodayPlanToCalendar();
              saveState();
              render();
            }
          }, [wk.inPrivateLibrary ? ICONS.checkCircle(24) : ICONS.circle(24)]);
          if (wk.inPrivateLibrary) chk.style.color = "var(--orange)";
          actions.push(chk);
        }

        screenRoot.appendChild(el("div", {
          class: `workout-row ${workoutsSegment === "library" && wk.inPrivateLibrary ? "selected-lib" : ""}`,
          onClick: () => openWorkoutSummary(wk)
        }, [
          el("span", { class: `accent-bar ${meta.accent}` }),
          thumbNode(wk, 50),
          el("div", { class: "row-info" }, [
            el("div", { class: "row-title", text: wk.title }),
            el("div", { class: "row-meta mono" }, [
              el("span", { class: "metric-chip", text: `${wk.durationMinutes}p` }),
              el("span", { class: "row-meta-text", text: `${formatRepsDistribution(wk.totalReps, wk.sets)} · ${wk.restSeconds}s` })
            ])
          ]),
          el("div", { class: "row-actions" }, actions)
        ]));
      });
    }

    screenRoot.appendChild(el("button", {
      class: "fab",
      "aria-label": "Tạo bài",
      onClick: () => openWorkoutEditor(null)
    }, [ICONS.plus(26)]));
  }

  function renderSettings() {
    const s = state.settings;
    let hostLabel = "URL";
    if (isSafeHttpUrl(s.apkDownloadUrl)) {
      try { hostLabel = new URL(s.apkDownloadUrl).host; } catch {}
    }

    screenRoot.appendChild(el("div", { class: "top-header" }, [
      el("h1", { class: "page-title", text: "Cài đặt" }),
      el("span", { class: "pill mono", text: APP_VERSION })
    ]));

    const tile = (iconNode, badgeCls, title, val, onClick) => el("button", { class: "setting-tile", onClick }, [
      el("div", { class: `icon-badge ${badgeCls}` }, [iconNode]),
      el("span", { class: "setting-tile-title", text: title }),
      el("span", { class: "setting-val mono", text: val }),
      ICONS.chevronR(18)
    ]);

    screenRoot.appendChild(tile(
      s.isDarkTheme ? ICONS.moon() : ICONS.sun(),
      "",
      "Giao diện",
      s.isDarkTheme ? "Tối" : "Sáng",
      () => openSheet((body) => {
        body.appendChild(el("h3", { style: "margin:0;font-size:20px", text: "Giao diện" }));
        body.appendChild(el("div", { class: "theme-grid" }, [
          el("button", {
            class: `theme-swatch dark ${s.isDarkTheme ? "active" : ""}`,
            onClick: () => { s.isDarkTheme = true; saveState(); applyTheme(); closeSheet(); render(); }
          }, [el("span", { class: "swatch-dot" }), "Tối"]),
          el("button", {
            class: `theme-swatch light ${!s.isDarkTheme ? "active" : ""}`,
            onClick: () => { s.isDarkTheme = false; saveState(); applyTheme(); closeSheet(); render(); }
          }, [el("span", { class: "swatch-dot" }), "Sáng"])
        ]));
      })
    ));

    screenRoot.appendChild(tile(
      ICONS.timer(19),
      "amber",
      "Nghỉ giữa bài",
      `${s.defaultBetweenWorkoutRestSeconds || 60}s`,
      () => openSheet((body) => {
        const paint = () => {
          body.innerHTML = "";
          body.appendChild(el("h3", { style: "margin:0;font-size:20px", text: `Nghỉ giữa bài · ${s.defaultBetweenWorkoutRestSeconds || 60}s` }));
          body.appendChild(el("div", { class: "card", style: "padding:10px 14px" }, [
            stepperRow("Nghỉ giữa bài", `${s.defaultBetweenWorkoutRestSeconds || 60}s`, () => { s.defaultBetweenWorkoutRestSeconds = Math.max(10, (s.defaultBetweenWorkoutRestSeconds || 60) - 5); saveState(); paint(); render(); }, () => { s.defaultBetweenWorkoutRestSeconds = Math.min(300, (s.defaultBetweenWorkoutRestSeconds || 60) + 5); saveState(); paint(); render(); })
          ]));
          body.appendChild(el("div", { class: "card", style: "display:flex;justify-content:space-between;align-items:center;padding:12px 14px" }, [
            el("span", { style: "font-weight:700", text: "Âm báo" }),
            el("button", {
              class: `switch ${s.soundEnabled ? "on" : ""}`,
              onClick: () => { s.soundEnabled = !s.soundEnabled; saveState(); paint(); render(); }
            })
          ]));
        };
        paint();
      })
    ));

    screenRoot.appendChild(tile(
      ICONS.grid(19),
      "emerald",
      "Nhóm cơ",
      String(allMuscleGroups().length),
      () => openSheet((body) => {
        let draft = "";
        const paint = () => {
          body.innerHTML = "";
          body.appendChild(el("h3", { style: "margin:0;font-size:20px", text: "Nhóm cơ" }));
          const inp = el("input", {
            class: "input",
            placeholder: "Nhóm cơ",
            maxlength: 30,
            value: draft,
            onInput: (e) => { draft = e.target.value; }
          });
          body.appendChild(el("div", { style: "display:flex;gap:8px" }, [
            inp,
            el("button", {
              class: "btn-primary",
              style: "width:auto;padding:0 18px;min-height:48px",
              onClick: () => {
                const clean = draft.trim().replace(/[|,]/g, " ");
                if (!clean) return;
                if (allMuscleGroups().some((x) => x.toLowerCase() === clean.toLowerCase())) {
                  showToast("Nhóm cơ đã tồn tại");
                  return;
                }
                s.customMuscleGroups.push(clean);
                draft = "";
                saveState();
                paint();
                render();
                showToast("Đã thêm nhóm cơ");
              }
            }, [ICONS.plus(19)])
          ]));
          body.appendChild(el("div", { class: "chip-wrap" }, allMuscleGroups().map((m) => {
            const isDef = DEFAULT_MUSCLES.includes(m);
            const node = el("span", { class: `chip ${isDef ? "" : "soft-active"}`, style: "cursor:default" }, [m]);
            if (!isDef) {
              node.appendChild(el("button", {
                style: "border:none;background:transparent;color:var(--orange);cursor:pointer;padding:0 0 0 4px;font-weight:800",
                "aria-label": "Xóa",
                onClick: () => {
                  s.customMuscleGroups = s.customMuscleGroups.filter((x) => x !== m);
                  saveState();
                  paint();
                  render();
                },
                text: "×"
              }));
            }
            return node;
          })));
        };
        paint();
      })
    ));

    screenRoot.appendChild(tile(
      ICONS.bell(),
      s.reminder.enabled ? "" : "neutral",
      "Nhắc nhở",
      s.reminder.enabled ? `${String(s.reminder.hour).padStart(2, "0")}:${String(s.reminder.minute).padStart(2, "0")}` : "Tắt",
      () => openSheet((body) => {
        const paint = () => {
          body.innerHTML = "";
          body.appendChild(el("h3", { style: "margin:0;font-size:20px", text: "Nhắc nhở" }));
          body.appendChild(el("div", { style: "display:flex;justify-content:space-between;align-items:center" }, [
            el("span", { class: "mono", style: "font-size:28px;font-weight:800", text: `${String(s.reminder.hour).padStart(2, "0")}:${String(s.reminder.minute).padStart(2, "0")}` }),
            el("button", {
              class: `switch ${s.reminder.enabled ? "on" : ""}`,
              onClick: () => {
                s.reminder.enabled = !s.reminder.enabled;
                if (s.reminder.enabled && "Notification" in window && Notification.permission === "default") {
                  Notification.requestPermission().catch(() => {});
                }
                saveState();
                paint();
                render();
              }
            })
          ]));
          const timeInp = el("input", {
            type: "time",
            class: "input mono",
            value: `${String(s.reminder.hour).padStart(2, "0")}:${String(s.reminder.minute).padStart(2, "0")}`,
            onChange: (e) => {
              const [h, m] = e.target.value.split(":").map(Number);
              if (!Number.isNaN(h) && !Number.isNaN(m)) {
                s.reminder.hour = h;
                s.reminder.minute = m;
                saveState();
                paint();
                render();
              }
            }
          });
          body.appendChild(timeInp);
          body.appendChild(el("div", { class: "weekday-row" }, WEEKDAYS.map((lbl, idx) => {
            const dayNum = idx + 1;
            const on = s.reminder.days.includes(dayNum);
            return el("button", {
              class: `day-pill ${on ? "on" : ""}`,
              onClick: () => {
                if (on && s.reminder.days.length > 1) s.reminder.days = s.reminder.days.filter((x) => x !== dayNum);
                else if (!on) s.reminder.days = [...s.reminder.days, dayNum].sort();
                saveState();
                paint();
              },
              text: lbl
            });
          })));
        };
        paint();
      })
    ));

    screenRoot.appendChild(tile(
      ICONS.download(),
      "",
      "Tải APK",
      hostLabel,
      () => openSheet((body) => {
        let draftUrl = s.apkDownloadUrl;
        body.appendChild(el("h3", { style: "margin:0;font-size:20px", text: "Tải APK" }));
        const inp = el("input", {
          class: "input",
          placeholder: "https://...",
          value: draftUrl,
          onInput: (e) => { draftUrl = e.target.value; }
        });
        body.appendChild(inp);
        body.appendChild(el("div", { style: "display:grid;grid-template-columns:1fr 1fr;gap:10px" }, [
          el("button", {
            class: "btn-outline",
            onClick: () => { s.apkDownloadUrl = draftUrl.trim(); saveState(); closeSheet(); render(); showToast("Đã lưu"); },
            text: "Lưu"
          }),
          el("button", {
            class: "btn-primary",
            onClick: () => {
              const clean = draftUrl.trim();
              if (!isSafeHttpUrl(clean)) { showToast("URL không hợp lệ"); return; }
              s.apkDownloadUrl = clean;
              saveState();
              window.open(clean, "_blank", "noopener,noreferrer");
            },
            text: "Mở"
          })
        ]));
      })
    ));

    screenRoot.appendChild(el("div", { class: "setting-tile", style: "cursor:default" }, [
      el("div", { class: "icon-badge emerald" }, [ICONS.info()]),
      el("span", { class: "setting-tile-title", text: "Phiên bản" }),
      el("span", { class: "pill mono" }, [ICONS.bolt(13), APP_VERSION])
    ]));
  }

  function render() {
    applyTheme();
    document.querySelectorAll(".nav-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.tab === currentTab);
    });
    screenRoot.replaceChildren();
    const snap = statsSnapshot();
    if (currentTab === "today") renderToday(snap);
    else if (currentTab === "progress") renderProgress(snap);
    else if (currentTab === "workouts") renderWorkouts();
    else renderSettings();
  }

  document.querySelectorAll(".nav-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      const targetTab = btn.dataset.tab;
      if (targetTab === currentTab) return;
      currentTab = targetTab;
      render();
      screenRoot.scrollTop = 0;
    });
  });

  document.addEventListener("dblclick", (e) => {
    e.preventDefault();
  }, { passive: false });

  document.addEventListener("gesturestart", (e) => {
    e.preventDefault();
  });

  function syncViewportHeight() {
    const isStandalone = window.navigator.standalone === true
      || (window.matchMedia && (
        window.matchMedia("(display-mode: standalone)").matches
        || window.matchMedia("(display-mode: fullscreen)").matches
      ));
    document.documentElement.classList.toggle("pwa-standalone", isStandalone);

    const isIOS = /iPad|iPhone|iPod/.test(navigator.userAgent)
      || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);

    if (isStandalone && isIOS && window.screen) {
      const isLandscape = window.matchMedia
        ? window.matchMedia("(orientation: landscape)").matches
        : window.innerWidth > window.innerHeight;
      const expectedW = isLandscape
        ? Math.max(window.screen.width, window.screen.height)
        : Math.min(window.screen.width, window.screen.height);
      const expectedH = isLandscape
        ? Math.min(window.screen.width, window.screen.height)
        : Math.max(window.screen.width, window.screen.height);

      if (Math.abs(window.innerWidth - expectedW) <= 4 && expectedH > 0) {
        document.documentElement.style.setProperty("--app-height", `${expectedH}px`);
      } else {
        document.documentElement.style.removeProperty("--app-height");
      }
    } else {
      document.documentElement.style.removeProperty("--app-height");
    }
  }

  function syncKeyboardInset() {
    const vv = window.visualViewport;
    if (!vv) {
      document.documentElement.style.setProperty("--kb-inset", "0px");
      document.documentElement.classList.remove("kb-open");
      return;
    }
    const baseHeight = Math.max(window.innerHeight, document.documentElement.clientHeight || 0);
    const kb = Math.max(0, Math.round(baseHeight - vv.height - vv.offsetTop));
    const isKbOpen = kb > 60;
    document.documentElement.style.setProperty("--kb-inset", isKbOpen ? `${kb}px` : "0px");
    document.documentElement.classList.toggle("kb-open", isKbOpen);

    if (
      isKbOpen
      && document.activeElement
      && sheetBackdrop
      && !sheetBackdrop.classList.contains("hidden")
      && sheetBackdrop.contains(document.activeElement)
    ) {
      requestAnimationFrame(() => {
        document.activeElement?.scrollIntoView({ block: "center", behavior: "nearest" });
      });
    }
  }

  sheetBody.addEventListener("focusin", (e) => {
    const target = e.target;
    if (!target || !target.matches("input, textarea")) return;
    [120, 320].forEach((ms) => {
      setTimeout(() => {
        syncKeyboardInset();
        if (document.activeElement === target) {
          target.scrollIntoView({ block: "center", behavior: "smooth" });
        }
      }, ms);
    });
  });

  if (window.visualViewport) {
    window.visualViewport.addEventListener("resize", syncKeyboardInset);
    window.visualViewport.addEventListener("scroll", syncKeyboardInset);
  }

  syncViewportHeight();
  syncKeyboardInset();
  window.addEventListener("resize", () => {
    syncViewportHeight();
    syncKeyboardInset();
  });
  window.addEventListener("orientationchange", () => setTimeout(() => {
    syncViewportHeight();
    syncKeyboardInset();
  }, 80));
  window.addEventListener("pageshow", () => {
    syncViewportHeight();
    syncKeyboardInset();
  });
  window.addEventListener("focusout", () => {
    setTimeout(() => {
      if (!document.activeElement || !document.activeElement.matches("input, textarea")) {
        window.scrollTo(0, 0);
        document.documentElement.style.setProperty("--kb-inset", "0px");
        document.documentElement.classList.remove("kb-open");
        syncViewportHeight();
      }
    }, 100);
  });

  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  render();
})();
