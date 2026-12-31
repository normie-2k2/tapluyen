(() => {
  "use strict";

  const APP_VERSION = "p1.6";
  const STORAGE_KEY = "nhiptap_web_state_v1";
  const WEEKDAYS = ["T2", "T3", "T4", "T5", "T6", "T7", "CN"];
  const DEFAULT_MUSCLES = ["Ngực", "Lưng", "Vai", "Tay", "Chân", "Bụng", "Mông"];
  const CATEGORIES = [
    { key: "FULL_BODY", label: "Toàn thân", accent: "neutral" },
    { key: "CARDIO", label: "Cardio", accent: "orange" },
    { key: "CORE", label: "Bụng", accent: "amber" },
    { key: "STRETCH", label: "Giãn cơ", accent: "emerald" }
  ];

  const SEED_WORKOUTS = [
    {
      id: "seed_morning",
      title: "Khởi động sáng",
      category: "FULL_BODY",
      durationMinutes: 7,
      calories: 55,
      sets: 2,
      workSeconds: 40,
      restSeconds: 15,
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
      workSeconds: 45,
      restSeconds: 15,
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
      workSeconds: 45,
      restSeconds: 15,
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
      workSeconds: 45,
      restSeconds: 15,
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
      workSeconds: 45,
      restSeconds: 15,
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
      workSeconds: 40,
      restSeconds: 20,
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
      workSeconds: 45,
      restSeconds: 15,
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
      workSeconds: 50,
      restSeconds: 10,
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
        soundEnabled: true,
        apkDownloadUrl: "",
        customMuscleGroups: [],
        reminder: { enabled: false, hour: 7, minute: 0, days: [1, 2, 3, 4, 5, 6, 7] }
      },
      workouts: SEED_WORKOUTS.map((w) => ({ ...w, exercises: [...w.exercises], muscleGroups: [...w.muscleGroups] })),
      logs: []
    };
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
        workouts: Array.isArray(parsed.workouts) && parsed.workouts.length ? parsed.workouts : base.workouts,
        logs: Array.isArray(parsed.logs) ? parsed.logs : []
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

    for (const log of state.logs) {
      minutesByDate[log.dateKey] = (minutesByDate[log.dateKey] || 0) + log.durationMinutes;
      (logsByDate[log.dateKey] ||= []).push(log);
      if (log.dateKey === todayKey) {
        todayMinutes += log.durationMinutes;
        todayCalories += log.caloriesBurned;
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

    return { todayKey, minutesByDate, logsByDate, todayMinutes, todayCalories, currentStreak, bestStreak };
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
    sheetBackdrop.classList.remove("hidden");
  }

  function closeSheet() {
    sheetBackdrop.classList.add("hidden");
    sheetBody.innerHTML = "";
  }

  sheetBackdrop.addEventListener("click", (e) => {
    if (e.target === sheetBackdrop) closeSheet();
  });

  function openWorkoutSummary(workout) {
    openSheet((body) => {
      const meta = catMeta(workout.category);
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
            el("div", { style: "font-size:12px;color:var(--orange);font-weight:700;margin-top:3px", text: meta.label })
          ])
        ]),
        pinBtn
      ]));

      if (workout.muscleGroups && workout.muscleGroups.length) {
        body.appendChild(el("div", { class: "chip-wrap" }, workout.muscleGroups.map((m) =>
          el("span", { class: "pill", style: "font-size:12px;padding:4px 10px", text: m })
        )));
      }

      const repsVal = workout.reps || 12;
      body.appendChild(el("div", { class: "stat-grid-4" }, [
        el("div", { class: "stat-box" }, [el("span", { text: "Số hiệp" }), el("strong", { class: "mono", text: String(workout.sets || 3) })]),
        el("div", { class: "stat-box" }, [el("span", { text: "Số lượng" }), el("strong", { class: "mono", text: String(repsVal) })]),
        el("div", { class: "stat-box" }, [el("span", { text: "Nghỉ" }), el("strong", { class: "mono", text: `${workout.restSeconds}s` })]),
        el("div", { class: "stat-box" }, [el("span", { text: `${workout.calories} kcal` }), el("strong", { class: "mono", text: `${workout.durationMinutes}p` })])
      ]));

      const exCard = el("div", { class: "card", style: "display:flex;flex-direction:column;gap:8px;padding:12px" });
      workout.exercises.forEach((ex, i) => {
        exCard.appendChild(el("div", { style: "display:flex;align-items:center;gap:10px" }, [
          el("span", { class: "pill mono", style: "width:26px;height:26px;padding:0;justify-content:center;font-size:11px", text: String(i + 1) }),
          el("span", { style: "flex:1;font-size:14px", text: ex }),
          el("span", {
            class: "mono",
            style: "font-size:12px;font-weight:800;color:var(--orange)",
            text: `${workout.sets || 3} × ${repsVal}`
          })
        ]));
      });
      body.appendChild(exCard);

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
    let reps = existing ? (existing.reps || 12) : 12;
    const workSec = existing ? existing.workSeconds : state.settings.defaultWorkSeconds;
    let restSec = existing ? existing.restSeconds : state.settings.defaultRestSeconds;
    let muscles = existing ? [...(existing.muscleGroups || [])] : [];
    let exercisesText = existing ? existing.exercises.join(", ") : "Squat, Push-up, Plank";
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

      const stepBox = el("div", { class: "card", style: "padding:10px 14px" }, [
        stepperRow("Số hiệp", String(sets), () => { sets = Math.max(1, sets - 1); renderForm(body); }, () => { sets = Math.min(20, sets + 1); renderForm(body); }),
        stepperRow("Số lượng", String(reps), () => { reps = Math.max(1, reps - 1); renderForm(body); }, () => { reps = Math.min(200, reps + 1); renderForm(body); }),
        stepperRow("Nghỉ", `${restSec}s`, () => { restSec = Math.max(5, restSec - 5); renderForm(body); }, () => { restSec = Math.min(180, restSec + 5); renderForm(body); })
      ]);
      body.appendChild(stepBox);

      const exInput = el("textarea", {
        class: "textarea",
        rows: 2,
        placeholder: "Động tác (,)",
        onInput: (e) => { exercisesText = e.target.value; }
      });
      exInput.value = exercisesText;
      body.appendChild(exInput);

      body.appendChild(el("button", {
        class: "btn-primary",
        onClick: () => {
          const cleanTitle = title.trim();
          if (!cleanTitle) { showToast("Nhập tên bài"); return; }
          const parsedEx = exercisesText.split(/[,\n]/).map((s) => s.trim()).filter(Boolean);
          const safeEx = parsedEx.length ? parsedEx : [cleanTitle];
          const computedDuration = Math.max(1, Math.min(180, Math.ceil((safeEx.length * sets * (workSec + restSec)) / 60)));
          if (existing) {
            Object.assign(existing, {
              title: cleanTitle,
              category,
              durationMinutes: computedDuration,
              calories: computedDuration * 8,
              sets,
              reps,
              workSeconds: workSec,
              restSeconds: restSec,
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
              reps,
              workSeconds: workSec,
              restSeconds: restSec,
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
        el("span", { class: "mono", style: "min-width:46px;text-align:center;font-weight:800;color:var(--orange)", text: value }),
        el("button", { class: "stepper-btn plus", onClick: onPlus, text: "+" })
      ])
    ]);
  }

  // Landscape Workout Session
  function startWorkout(wk) {
    const items = (wk.exercises.length ? wk.exercises : [wk.title]).map((ex, i, arr) => ({
      id: `${wk.id}_${i}`,
      title: ex,
      category: wk.category,
      sets: wk.sets || 3,
      reps: wk.reps || 12,
      workSeconds: wk.workSeconds || state.settings.defaultWorkSeconds,
      restSeconds: i === arr.length - 1 ? 0 : (wk.restSeconds || state.settings.defaultRestSeconds),
      imageData: wk.imageData,
      completed: false
    }));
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
    const items = list.map((wk, i) => ({
      id: `today_${wk.id}_${i}`,
      title: wk.title,
      category: wk.category,
      sets: wk.sets || 3,
      reps: wk.reps || 12,
      workSeconds: Math.max(30, wk.durationMinutes * 60),
      restSeconds: i === list.length - 1 ? 0 : state.settings.defaultRestSeconds,
      imageData: wk.imageData,
      completed: false
    }));
    beginSession("Hôm nay", list[0].category, list.reduce((a, b) => a + b.calories, 0), items);
  }

  function beginSession(title, category, caloriesEstimate, items) {
    session = {
      title,
      category,
      caloriesEstimate,
      items,
      index: 0,
      isRest: false,
      remaining: items[0].workSeconds,
      totalPhase: items[0].workSeconds,
      elapsed: 0,
      running: true
    };
    sessionOverlay.classList.remove("hidden");
    renderSession();
    startTimer();
  }

  function startTimer() {
    clearInterval(timerId);
    timerId = setInterval(() => {
      if (!session || !session.running) return;
      if (session.remaining > 1) {
        session.remaining--;
        session.elapsed++;
      } else {
        playBeep(true);
        const cur = session.items[session.index];
        if (!session.isRest && cur.restSeconds > 0 && session.index < session.items.length - 1) {
          cur.completed = true;
          session.isRest = true;
          session.remaining = cur.restSeconds;
          session.totalPhase = cur.restSeconds;
        } else if (session.index < session.items.length - 1) {
          if (!session.isRest) cur.completed = true;
          session.index++;
          session.isRest = false;
          session.remaining = session.items[session.index].workSeconds;
          session.totalPhase = session.remaining;
        } else {
          cur.completed = true;
          session.remaining = 0;
          session.running = false;
          clearInterval(timerId);
        }
        session.elapsed++;
      }
      renderSession();
    }, 1000);
  }

  function finishSession(saveLog) {
    clearInterval(timerId);
    if (saveLog && session) {
      const doneCount = Math.max(1, session.items.filter((i) => i.completed).length);
      const mins = Math.max(1, Math.ceil((session.elapsed >= 30 ? session.elapsed : session.items.reduce((a, b) => a + b.workSeconds, 0)) / 60));
      const cals = Math.max(5, Math.round(session.caloriesEstimate * Math.max(0.2, doneCount / session.items.length)));
      state.logs.unshift({
        id: `log_${Date.now()}`,
        title: session.title,
        category: session.category,
        durationMinutes: mins,
        caloriesBurned: cals,
        completedCount: doneCount,
        dateKey: dateKeyOf(new Date()),
        createdAt: Date.now()
      });
      saveState();
      playBeep(false);
      showToast(`Đã lưu +${mins}p`);
    }
    session = null;
    sessionOverlay.classList.add("hidden");
    render();
  }

  function renderSession() {
    if (!session) return;
    sessionOverlay.classList.toggle("rest-phase", session.isRest);
    const cur = session.items[session.index];
    const doneCount = session.items.filter((x) => x.completed).length;
    const overallPct = session.items.length ? (doneCount / session.items.length) * 100 : 0;
    const sweep = session.remaining / Math.max(1, session.totalPhase);
    const mm = String(Math.floor(session.remaining / 60)).padStart(2, "0");
    const ss = String(session.remaining % 60).padStart(2, "0");
    const color = session.isRest ? "var(--emerald)" : "var(--orange)";

    sessionOverlay.innerHTML = "";
    sessionOverlay.appendChild(el("div", { class: "session-bar" }, [
      el("div", { class: "session-bar-fill", style: `width:${overallPct}%` })
    ]));

    const clockWrap = el("div", { class: "clock-wrap" }, [
      createProgressSvg(sweep, 92, 12, color),
      el("div", { class: "clock-center" }, [
        el("div", { class: "clock-digits mono", text: `${mm}:${ss}` }),
        el("div", { class: "clock-ex", text: cur?.title || "" })
      ])
    ]);

    const left = el("div", { class: "session-left" }, [
      el("div", { class: "session-top" }, [
        el("button", { class: "icon-btn soft", "aria-label": "Thoát", onClick: () => finishSession(false) }, [ICONS.close(19)]),
        el("span", { class: `pill ${session.isRest ? "emerald" : ""}`, text: `${session.isRest ? "Nghỉ" : "Tập"} · ${session.index + 1}/${session.items.length}` }),
        el("button", { class: "icon-btn", style: "background:var(--emerald);color:#fff", "aria-label": "Xong", onClick: () => finishSession(true) }, [ICONS.check(20)])
      ]),
      clockWrap,
      el("div", { class: "transport" }, [
        el("button", {
          class: "icon-btn soft",
          style: "width:48px;height:48px",
          "aria-label": "Trước",
          onClick: () => {
            session.index = Math.max(0, session.index - 1);
            session.isRest = false;
            session.remaining = session.items[session.index].workSeconds;
            session.totalPhase = session.remaining;
            renderSession();
          }
        }, [ICONS.prev(20)]),
        el("button", {
          class: "play-big",
          "aria-label": session.running ? "Tạm dừng" : "Chạy",
          onClick: () => {
            session.running = !session.running;
            if (session.running) startTimer(); else clearInterval(timerId);
            renderSession();
          }
        }, [session.running ? ICONS.pause(24) : ICONS.play(26)]),
        el("button", {
          class: "icon-btn soft",
          style: "width:48px;height:48px",
          "aria-label": "Tiếp",
          onClick: () => {
            if (session.index < session.items.length - 1) {
              session.index++;
              session.isRest = false;
              session.remaining = session.items[session.index].workSeconds;
              session.totalPhase = session.remaining;
              renderSession();
            } else {
              finishSession(true);
            }
          }
        }, [ICONS.next(20)])
      ])
    ]);

    const listEl = el("div", { class: "session-list" });
    session.items.forEach((ex, i) => {
      const row = el("div", {
        class: `check-row ${i === session.index ? "active" : ""} ${ex.completed ? "done" : ""}`,
        onClick: () => {
          session.index = i;
          session.isRest = false;
          session.remaining = ex.workSeconds;
          session.totalPhase = ex.workSeconds;
          renderSession();
        }
      }, [
        thumbNode(ex, 38),
        el("div", { class: "row-info" }, [
          el("div", { class: "row-title", style: ex.completed ? "text-decoration:line-through;color:var(--muted)" : "", text: ex.title }),
          el("div", {
            class: "mono",
            style: "font-size:11px;color:var(--muted)",
            text: `${ex.sets} × ${ex.reps || 12}`
          })
        ]),
        el("button", {
          class: `check-box ${ex.completed ? "checked" : ""}`,
          style: "background:" + (ex.completed ? "var(--emerald)" : "transparent"),
          "aria-label": "Hoàn thành",
          onClick: (e) => {
            e.stopPropagation();
            ex.completed = !ex.completed;
            if (ex.completed) playBeep(true);
            renderSession();
          }
        }, ex.completed ? ["✓"] : [])
      ]);
      listEl.appendChild(row);
    });

    const right = el("div", { class: "session-right" }, [
      el("div", { style: "display:flex;align-items:center;justify-content:space-between;padding:14px 16px" }, [
        el("strong", { text: session.title }),
        el("span", { class: "pill mono", text: `${doneCount}/${session.items.length}` })
      ]),
      listEl
    ]);

    sessionOverlay.appendChild(el("div", { class: "session-grid" }, [left, right]));
  }

  // Screens
  function renderToday(snap) {
    const goal = Math.max(1, state.settings.dailyGoalMinutes);
    const pct = Math.min(1, snap.todayMinutes / goal);
    const goalMet = snap.todayMinutes >= goal;
    const todayList = state.workouts.filter((w) => w.inTodayPlan);
    const plannedMin = todayList.reduce((a, b) => a + b.durationMinutes, 0);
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
        el("div", {}, [
          el("div", { class: "hero-value" }, [
            el("span", { class: "hero-big mono", text: String(snap.todayMinutes) }),
            el("span", { class: "hero-unit mono", text: `/ ${goal}p` })
          ]),
          el("div", { class: "chip-row" }, [
            el("span", { class: "metric-chip mono" }, [ICONS.flame(13), String(snap.todayCalories)]),
            el("span", { class: `metric-chip mono ${goalMet ? "emerald" : "amber"}` }, [ICONS.timer(13), `${plannedMin}p`])
          ])
        ]),
        el("div", { class: "ring-wrap" }, [
          createProgressSvg(pct, 44, 10, goalMet ? "var(--emerald)" : "var(--orange)"),
          el("div", { class: "ring-center mono", style: goalMet ? "color:var(--emerald)" : "" }, [
            goalMet ? ICONS.check(28) : `${Math.round(pct * 100)}%`
          ])
        ])
      ]),
      el("button", { class: "btn-primary", onClick: startAllToday }, [ICONS.play(22), "Bắt đầu"])
    ]));

    // Elongated 7-day workout duration chart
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
    const maxScale = Math.max(goal, ...weekEntries.map((item) => item.mins), 10);
    const goalBottomPct = Math.min(100, Math.max(15, Math.round((goal / maxScale) * 100)));

    const weekCard = el("div", { class: "card week-card" });
    weekCard.appendChild(el("div", { class: "week-card-head" }, [
      el("div", { class: "week-card-meta" }, [
        el("span", { class: "metric-chip mono" }, [ICONS.timer(13), `${weeklyTotal}p`]),
        el("span", { class: "week-days-count mono", text: `${activeDays}/7` })
      ]),
      el("span", { class: "week-goal-mark mono", text: `${goal}p` })
    ]));

    const chartWrap = el("div", { class: "week-chart-wrap" });
    chartWrap.appendChild(el("div", {
      class: "week-goal-line",
      style: `bottom: calc(22px + (112px * ${goalBottomPct} / 100))`
    }));

    const strip = el("div", { class: "week-strip" });
    weekEntries.forEach(({ label, mins, isToday }) => {
      const metGoal = mins >= goal;
      const fillH = mins > 0 ? Math.max(14, Math.min(100, Math.round((mins / maxScale) * 100))) : 0;
      strip.appendChild(el("div", { class: "week-col" }, [
        el("span", {
          class: `week-min mono ${metGoal ? "met" : mins > 0 ? "has" : ""}`,
          text: `${mins}p`
        }),
        el("div", { class: `week-track ${isToday ? "today" : ""}` }, [
          fillH > 0 ? el("div", {
            class: `week-fill ${metGoal ? "met" : ""}`,
            style: `height:${fillH}%`
          }) : null
        ]),
        el("span", { class: `week-lbl ${isToday ? "today" : ""}`, text: label })
      ]));
    });
    chartWrap.appendChild(strip);
    weekCard.appendChild(chartWrap);
    screenRoot.appendChild(weekCard);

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
        const meta = catMeta(wk.category);
        screenRoot.appendChild(el("div", { class: "workout-row", onClick: () => openWorkoutSummary(wk) }, [
          el("span", { class: `accent-bar ${meta.accent}` }),
          thumbNode(wk, 50),
          el("div", { class: "row-info" }, [
            el("div", { class: "row-title", text: wk.title }),
            el("div", { class: "row-meta mono" }, [
              el("span", { class: "metric-chip", text: `${wk.durationMinutes}p` }),
              el("span", { text: `${wk.sets || 3}×${wk.reps || 12} · ${wk.restSeconds}s` })
            ])
          ]),
          el("button", {
            class: "icon-btn accent",
            style: "width:36px;height:36px;min-width:36px",
            "aria-label": "Bắt đầu",
            onClick: (e) => { e.stopPropagation(); startWorkout(wk); }
          }, [ICONS.play(17)]),
          el("button", {
            class: "icon-btn",
            "aria-label": "Xóa",
            onClick: (e) => {
              e.stopPropagation();
              wk.inTodayPlan = false;
              saveState();
              render();
            }
          }, [ICONS.close(16)])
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
    const goal = Math.max(1, state.settings.dailyGoalMinutes);

    const grid = el("div", { class: "heat-grid" });
    for (let i = 0; i < leadBlanks; i++) grid.appendChild(el("div", { class: "heat-cell blank" }));
    for (let d = 1; d <= daysInMonth; d++) {
      const k = `${prefix}-${String(d).padStart(2, "0")}`;
      const mins = snap.minutesByDate[k] || 0;
      const ratio = mins / goal;
      const lvl = mins <= 0 ? "" : ratio >= 1 ? "lvl-4" : ratio >= 0.65 ? "lvl-3" : ratio >= 0.35 ? "lvl-2" : "lvl-1";
      grid.appendChild(el("button", {
        class: `heat-cell ${lvl} ${k === snap.todayKey ? "today" : ""} ${k === selectedDateKey ? "selected" : ""}`,
        onClick: () => { selectedDateKey = k; render(); },
        text: String(d)
      }));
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

    // 7-day bar chart
    const mon = new Date();
    mon.setDate(mon.getDate() - ((mon.getDay() + 6) % 7));
    const weekVals = Array.from({ length: 7 }, (_, i) => {
      const d = new Date(mon);
      d.setDate(mon.getDate() + i);
      return { lbl: WEEKDAYS[i], mins: snap.minutesByDate[dateKeyOf(d)] || 0 };
    });
    const maxV = Math.max(goal, ...weekVals.map((v) => v.mins), 1);
    screenRoot.appendChild(el("div", { class: "card bar-chart" }, weekVals.map((v) =>
      el("div", { class: "bar-slot" }, [
        el("div", { class: "bar-track" }, [
          v.mins > 0 ? el("div", { class: "bar-fill", style: `height:${Math.max(12, (v.mins / maxV) * 100)}%` }) : null
        ]),
        el("span", { class: "week-lbl", text: v.lbl })
      ])
    )));

    const selLogs = snap.logsByDate[selectedDateKey] || [];
    const selMin = snap.minutesByDate[selectedDateKey] || 0;
    const selCal = selLogs.reduce((a, b) => a + b.caloriesBurned, 0);
    screenRoot.appendChild(el("div", { class: "card", style: "display:flex;justify-content:space-between;align-items:center;padding:12px 16px" }, [
      el("strong", { class: "mono", text: formatShortDate(selectedDateKey) }),
      el("div", { style: "display:flex;gap:8px" }, [
        el("span", { class: "metric-chip mono" }, [ICONS.timer(13), `${selMin}p`]),
        el("span", { class: "metric-chip amber mono" }, [ICONS.flame(13), String(selCal)])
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
      el("span", { class: "pill mono", text: String(shown.length) })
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
              }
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
              el("span", { text: `${wk.sets || 3}×${wk.reps || 12} · ${wk.restSeconds}s` })
            ])
          ]),
          ...actions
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
      ICONS.flag(),
      "",
      "Mục tiêu",
      `${s.dailyGoalMinutes}p`,
      () => openSheet((body) => {
        body.appendChild(el("h3", { style: "margin:0;font-size:20px", text: `Mục tiêu · ${s.dailyGoalMinutes}p` }));
        body.appendChild(el("div", { class: "chip-wrap" }, [10, 15, 20, 30, 45, 60, 90].map((m) =>
          el("button", {
            class: `chip mono ${s.dailyGoalMinutes === m ? "active" : ""}`,
            onClick: () => { s.dailyGoalMinutes = m; saveState(); closeSheet(); render(); },
            text: `${m}p`
          })
        )));
      })
    ));

    screenRoot.appendChild(tile(
      ICONS.timer(19),
      "amber",
      "Nhịp tập & nghỉ",
      `${s.defaultWorkSeconds}/${s.defaultRestSeconds}s`,
      () => openSheet((body) => {
        const paint = () => {
          body.innerHTML = "";
          body.appendChild(el("h3", { style: "margin:0;font-size:20px", text: "Nhịp tập & nghỉ" }));
          body.appendChild(el("div", { class: "card", style: "padding:10px 14px" }, [
            stepperRow("Tập", `${s.defaultWorkSeconds}s`, () => { s.defaultWorkSeconds = Math.max(15, s.defaultWorkSeconds - 5); saveState(); paint(); }, () => { s.defaultWorkSeconds = Math.min(180, s.defaultWorkSeconds + 5); saveState(); paint(); }),
            stepperRow("Nghỉ", `${s.defaultRestSeconds}s`, () => { s.defaultRestSeconds = Math.max(5, s.defaultRestSeconds - 5); saveState(); paint(); }, () => { s.defaultRestSeconds = Math.min(90, s.defaultRestSeconds + 5); saveState(); paint(); })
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
    const prevHeight = screenRoot.offsetHeight;
    if (prevHeight > 0) screenRoot.style.minHeight = `${prevHeight}px`;
    screenRoot.replaceChildren();
    const snap = statsSnapshot();
    if (currentTab === "today") renderToday(snap);
    else if (currentTab === "progress") renderProgress(snap);
    else if (currentTab === "workouts") renderWorkouts();
    else renderSettings();
    screenRoot.style.minHeight = "";
  }

  document.querySelectorAll(".nav-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      const targetTab = btn.dataset.tab;
      if (targetTab === currentTab) return;
      currentTab = targetTab;
      render();
      window.scrollTo(0, 0);
    });
  });

  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  render();
})();
