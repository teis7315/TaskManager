import {
  updateSubtaskStatus,
  getTasks, createTask, updateTask, deleteTask,
  getComments, addComment, deleteComment,
  getSubtasks, createSubtask, deleteSubtask,
  getTags, createTag, deleteTag, addTagToTask, removeTagFromTask
} from "./api.js";

// ─── State ────────────────────────────────────────────────────────────────────
let tasks        = [];
let allTags      = [];
let activeTaskId = null;
let filterStatus   = "";
let filterPriority = "";
let filterTag      = "";
let searchQuery    = "";
let sortBy         = "createdAt";
let dragSrcIndex   = null;
let currentDisplayList = [];

// ─── DOM refs ─────────────────────────────────────────────────────────────────
const taskList           = document.getElementById("task-list");
const taskForm           = document.getElementById("task-form");
const formTitle          = document.getElementById("form-title");
const taskModal          = document.getElementById("task-modal");
const detailPanel        = document.getElementById("detail-panel");
const detailTitle        = document.getElementById("detail-title");
const detailTagsEl       = document.getElementById("detail-tags");
const commentList        = document.getElementById("comment-list");
const commentInput       = document.getElementById("comment-input");
const commentForm        = document.getElementById("comment-form");
const subtaskList        = document.getElementById("subtask-list");
const subtaskInput       = document.getElementById("subtask-input");
const subtaskForm        = document.getElementById("subtask-form");
const filterStatusEl     = document.getElementById("filter-status");
const filterPriorityEl   = document.getElementById("filter-priority");
const filterTagEl        = document.getElementById("filter-tag");
const sortByEl           = document.getElementById("sort-by");
const searchEl           = document.getElementById("search-input");
const tagManagerEl       = document.getElementById("tag-manager");
const tagListEl          = document.getElementById("tag-list");
const newTagNameEl       = document.getElementById("new-tag-name");
const newTagColorEl      = document.getElementById("new-tag-color");
const tagForm            = document.getElementById("tag-form");
const formTagsEl         = document.getElementById("form-tags");
const globalProgress     = document.getElementById("global-progress");
const globalProgressText = document.getElementById("global-progress-text");
const statsPanel         = document.getElementById("stats-panel");
const toastContainer     = document.getElementById("toast-container");

// ─── Bootstrap ────────────────────────────────────────────────────────────────
document.addEventListener("DOMContentLoaded", async () => {
  loadTheme();
  await loadTags();
  await loadTasks();

  document.getElementById("btn-new-task").addEventListener("click", openNewTaskModal);
  document.getElementById("btn-close-modal").addEventListener("click", closeModal);
  document.getElementById("btn-cancel").addEventListener("click", closeModal);
  document.getElementById("btn-close-detail").addEventListener("click", closeDetail);
  document.getElementById("btn-toggle-tags").addEventListener("click", toggleTagManager);
  document.getElementById("btn-toggle-stats").addEventListener("click", toggleStats);
  document.getElementById("btn-theme").addEventListener("click", toggleTheme);
  document.getElementById("btn-export-csv").addEventListener("click", exportCSV);
  taskForm.addEventListener("submit", handleTaskSubmit);
  commentForm.addEventListener("submit", handleCommentSubmit);
  subtaskForm.addEventListener("submit", handleSubtaskSubmit);
  tagForm.addEventListener("submit", handleTagCreate);
  document.getElementById("btn-close-status-modal").addEventListener("click", closeStatusModal);
  document.getElementById("btn-cancel-status-modal").addEventListener("click", closeStatusModal);
  document.getElementById("btn-save-status-modal").addEventListener("click", handleStatusModalSave);
  filterStatusEl.addEventListener("change", applyFilters);
  filterPriorityEl.addEventListener("change", applyFilters);
  filterTagEl.addEventListener("change", applyFilters);
  sortByEl.addEventListener("change", applyFilters);
  searchEl.addEventListener("input", applyFilters);
});

// ─── Theme ────────────────────────────────────────────────────────────────────
function loadTheme() {
  const saved = localStorage.getItem("theme") || "dark";
  document.documentElement.setAttribute("data-theme", saved);
  document.getElementById("btn-theme").textContent = saved === "dark" ? "🌙" : "☀️";
}

function toggleTheme() {
  const current = document.documentElement.getAttribute("data-theme");
  const next = current === "dark" ? "light" : "dark";
  document.documentElement.setAttribute("data-theme", next);
  localStorage.setItem("theme", next);
  document.getElementById("btn-theme").textContent = next === "dark" ? "🌙" : "☀️";
}

// ─── Toasts ───────────────────────────────────────────────────────────────────
function showToast(message, type = "success") {
  const toast = document.createElement("div");
  toast.className = `toast toast--${type}`;
  toast.textContent = message;
  toastContainer.appendChild(toast);
  requestAnimationFrame(() => toast.classList.add("toast--visible"));
  setTimeout(() => {
    toast.classList.remove("toast--visible");
    setTimeout(() => toast.remove(), 300);
  }, 2500);
}

function showError(message) {
  showToast(message, "error");
}

// ─── Stats ────────────────────────────────────────────────────────────────────
async function toggleStats() {
  const isOpen = statsPanel.classList.toggle("active");
  if (isOpen) await loadStats();
}

async function loadStats() {
  try {
    const response = await fetch("http://localhost:8080/api/stats");
    const stats = await response.json();
    document.getElementById("stat-total").textContent      = stats.totalTasks;
    document.getElementById("stat-todo").textContent       = stats.todo;
    document.getElementById("stat-inprogress").textContent = stats.inProgress;
    document.getElementById("stat-done").textContent       = stats.done;
    document.getElementById("stat-high").textContent       = stats.highPriority;
    document.getElementById("stat-overdue").textContent    = stats.overdue;
    document.getElementById("stat-subtasks").textContent   = stats.totalSubtasks;
    document.getElementById("stat-tags").textContent       = stats.totalTags;
  } catch (err) {
    showError("Could not load stats");
  }
}

// ─── CSV Export ───────────────────────────────────────────────────────────────
function exportCSV() {
  if (tasks.length === 0) { showToast("No tasks to export", "error"); return; }
  const headers = ["ID","Title","Description","Status","Priority","Due Date","Tags","Subtasks","Created At"];
  const rows = tasks.map(t => [
    t.id,
    `"${(t.title || "").replace(/"/g,'""')}"`,
    `"${(t.description || "").replace(/"/g,'""')}"`,
    t.status, t.priority,
    t.dueDate || "",
    `"${(t.tags || []).map(tag => tag.name).join(", ")}"`,
    (t.subtasks || []).length,
    t.createdAt ? new Date(t.createdAt).toLocaleDateString() : ""
  ]);
  const csv  = [headers, ...rows].map(r => r.join(",")).join("\n");
  const blob = new Blob([csv], { type: "text/csv" });
  const url  = URL.createObjectURL(blob);
  const a    = document.createElement("a");
  a.href = url;
  a.download = `tasks_${new Date().toISOString().slice(0,10)}.csv`;
  a.click();
  URL.revokeObjectURL(url);
  showToast("CSV exported ✓");
}

// ─── Tags ─────────────────────────────────────────────────────────────────────
async function loadTags() {
  try {
    allTags = await getTags();
    renderTagFilter();
    renderTagManager();
    renderFormTags();
  } catch (err) { showError(err.message); }
}

function renderTagFilter() {
  filterTagEl.innerHTML = '<option value="">All tags</option>';
  allTags.forEach(tag => {
    const opt = document.createElement("option");
    opt.value = tag.id;
    opt.textContent = tag.name;
    filterTagEl.appendChild(opt);
  });
}

function renderTagManager() {
  tagListEl.innerHTML = "";
  if (allTags.length === 0) { tagListEl.innerHTML = '<p class="empty-state">No tags yet.</p>'; return; }
  allTags.forEach(tag => {
    const el = document.createElement("div");
    el.className = "tag-item";
    el.innerHTML = `
      <span class="tag-pill" style="background:${tag.color}20;color:${tag.color};border-color:${tag.color}40">${escapeHtml(tag.name)}</span>
      <button class="btn btn--xs btn--danger">Delete</button>`;
    el.querySelector("button").addEventListener("click", () => handleTagDelete(tag.id));
    tagListEl.appendChild(el);
  });
}

function renderFormTags() {
  formTagsEl.innerHTML = "";
  allTags.forEach(tag => {
    const label = document.createElement("label");
    label.className = "tag-checkbox";
    label.innerHTML = `
      <input type="checkbox" name="tag" value="${tag.id}" />
      <span class="tag-pill" style="background:${tag.color}20;color:${tag.color};border-color:${tag.color}40">${escapeHtml(tag.name)}</span>`;
    formTagsEl.appendChild(label);
  });
}

async function handleTagCreate(e) {
  e.preventDefault();
  const name = newTagNameEl.value.trim();
  if (!name) return;
  try {
    await createTag({ name, color: newTagColorEl.value });
    newTagNameEl.value = "";
    await loadTags();
    showToast(`Tag "${name}" created ✓`);
  } catch (err) { showError(err.message); }
}

async function handleTagDelete(tagId) {
  try {
    await deleteTag(tagId);
    await loadTags();
    await loadTasks();
    showToast("Tag deleted");
  } catch (err) { showError(err.message); }
}

function toggleTagManager() { tagManagerEl.classList.toggle("active"); }

// ─── Tasks ────────────────────────────────────────────────────────────────────
async function loadTasks() {
  try {
    const params = {};
    if (filterStatus)   params.status   = filterStatus;
    if (filterPriority) params.priority = filterPriority;
    tasks = await getTasks(params);
    applyClientFilters();
  } catch (err) { showError(err.message); }
}

function applyClientFilters() {
  let list = [...tasks];
  if (searchQuery.trim()) {
    const q = searchQuery.trim().toLowerCase();
    list = list.filter(t => t.title.toLowerCase().includes(q));
  }
  if (filterTag) {
    list = list.filter(t => t.tags && t.tags.some(tag => String(tag.id) === filterTag));
  }
  list = sortTasks(list, sortBy);
  currentDisplayList = list;
  renderTaskList(list);
  renderGlobalProgress();
}

function sortTasks(list, by) {
  return [...list].sort((a, b) => {
    switch (by) {
      case "title":    return a.title.localeCompare(b.title);
      case "priority": return ({"HIGH":0,"MEDIUM":1,"LOW":2}[a.priority]??1) - ({"HIGH":0,"MEDIUM":1,"LOW":2}[b.priority]??1);
      case "status":   return ({"TODO":0,"IN_PROGRESS":1,"DONE":2}[a.status]??0) - ({"TODO":0,"IN_PROGRESS":1,"DONE":2}[b.status]??0);
      case "dueDate":
        if (!a.dueDate && !b.dueDate) return 0;
        if (!a.dueDate) return 1;
        if (!b.dueDate) return -1;
        return new Date(a.dueDate) - new Date(b.dueDate);
      default: return new Date(a.createdAt) - new Date(b.createdAt);
    }
  });
}

function renderGlobalProgress() {
  const total = tasks.length;
  const done  = tasks.filter(t => t.status === "DONE").length;
  const pct   = total === 0 ? 0 : Math.round((done / total) * 100);
  globalProgress.style.width = pct + "%";
  globalProgress.style.background = pct === 100 ? "var(--success)" : "var(--accent)";
  globalProgressText.textContent = total === 0 ? "No tasks yet" : `${done} of ${total} tasks done (${pct}%)`;
}

// ─── Render + Drag & Drop ─────────────────────────────────────────────────────
function openStatusModal(task) {
  const modal = document.getElementById("status-modal");
  const select = document.getElementById("status-modal-select");
  select.value = task.status;
  modal.dataset.taskId = task.id;
  modal.classList.add("active");
}

function closeStatusModal() {
  document.getElementById("status-modal").classList.remove("active");
}

async function handleStatusModalSave() {
  const modal   = document.getElementById("status-modal");
  const taskId  = Number(modal.dataset.taskId);
  const newStatus = document.getElementById("status-modal-select").value;
  try {
    const getResp = await fetch("http://localhost:8080/api/tasks/" + taskId);
    if (!getResp.ok) { showError("Could not load task"); return; }
    const task = await getResp.json();
    const putResp = await fetch("http://localhost:8080/api/tasks/" + taskId, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        title: task.title,
        description: task.description || "",
        status: newStatus,
        priority: task.priority,
        dueDate: task.dueDate || null
      })
    });
    if (!putResp.ok) {
      const err = await putResp.json().catch(() => ({}));
      showError("Failed: " + (err.error || putResp.status));
      return;
    }
    closeStatusModal();
    await loadTasks();
    showToast("Status updated ✓");
  } catch (err) { showError(err.message); }
}

async function handleDelete(id) {
  if (!confirm("Delete this task and all its subtasks and comments?")) return;
  try {
    await deleteTask(id);
    if (activeTaskId === id) closeDetail();
    await loadTasks();
    showToast("Task deleted");
  } catch (err) { showError(err.message); }
}

async function openDetail(task) {
  activeTaskId = task.id;
  detailTitle.textContent = task.title;
  detailTagsEl.innerHTML = (task.tags || []).map(tag =>
    "<span class='tag-pill' style='background:" + tag.color + "20;color:" + tag.color + ";border-color:" + tag.color + "40'>" + escapeHtml(tag.name) + "</span>"
  ).join("") || '<span class="empty-state" style="font-size:.8rem">No tags</span>';
  detailPanel.classList.add("active");
  await Promise.all([loadComments(), loadSubtasks()]);
}

function closeDetail() { detailPanel.classList.remove("active"); activeTaskId = null; }

function openNewTaskModal() {
  taskForm.reset();
  taskForm.dataset.editId = "";
  formTitle.textContent = "New Task";
  formTagsEl.querySelectorAll("input[type=checkbox]").forEach(cb => cb.checked = false);
  openModal();
}

function openEditModal(task) {
  taskForm.reset();
  taskForm.dataset.editId = task.id;
  formTitle.textContent = "Edit Task";
  document.getElementById("field-title").value       = task.title       || "";
  document.getElementById("field-description").value = task.description || "";
  document.getElementById("field-priority").value    = task.priority    || "MEDIUM";
  document.getElementById("field-due-date").value    = task.dueDate     || "";
  const taskTagIds = new Set((task.tags || []).map(t => String(t.id)));
  formTagsEl.querySelectorAll("input[type=checkbox]").forEach(cb => { cb.checked = taskTagIds.has(cb.value); });
  openModal();
}

function openModal()  { taskModal.classList.add("active"); }
function closeModal() { taskModal.classList.remove("active"); }

async function handleTaskSubmit(e) {
  e.preventDefault();
  const payload = {
    title:       document.getElementById("field-title").value.trim(),
    description: document.getElementById("field-description").value.trim(),
    status:      "TODO",
    priority:    document.getElementById("field-priority").value,
    dueDate:     document.getElementById("field-due-date").value || null,
  };
  const editId = taskForm.dataset.editId;
  const checkedTagIds = [...formTagsEl.querySelectorAll("input[type=checkbox]:checked")].map(cb => Number(cb.value));
  try {
    let savedTask;
    if (editId) {
      // Keep existing status when editing
      const getResp = await fetch("http://localhost:8080/api/tasks/" + editId);
      const existing = await getResp.json();
      payload.status = existing.status;
      savedTask = await updateTask(editId, payload);
    } else {
      savedTask = await createTask(payload);
    }
    const taskId     = savedTask.id;
    const prevTagIds = new Set((savedTask.tags || []).map(t => t.id));
    const nextTagIds = new Set(checkedTagIds);
    for (const tagId of nextTagIds) { if (!prevTagIds.has(tagId)) await addTagToTask(tagId, taskId); }
    for (const tagId of prevTagIds) { if (!nextTagIds.has(tagId)) await removeTagFromTask(tagId, taskId); }
    closeModal();
    await loadTasks();
    showToast(editId ? "Task updated ✓" : "Task created ✓");
  } catch (err) { showError(err.message); }
}

async function loadComments() {
  if (activeTaskId === null) return;
  try {
    const comments = await getComments(activeTaskId);
    commentList.innerHTML = "";
    if (comments.length === 0) { commentList.innerHTML = '<p class="empty-state">No comments yet.</p>'; return; }
    comments.forEach(c => {
      const el = document.createElement("div");
      el.className = "comment";
      el.innerHTML = "<p class='comment__content'>" + escapeHtml(c.content) + "</p><div class='comment__footer'><span class='comment__date'>" + formatDateTime(c.createdAt) + "</span><button class='btn btn--xs btn--danger'>Delete</button></div>";
      el.querySelector("button").addEventListener("click", () => handleDeleteComment(c.id));
      commentList.appendChild(el);
    });
  } catch (err) { showError(err.message); }
}

async function handleCommentSubmit(e) {
  e.preventDefault();
  const content = commentInput.value.trim();
  if (!content) return;
  try {
    await addComment(activeTaskId, { content });
    commentInput.value = "";
    await loadComments();
    showToast("Comment added ✓");
  } catch (err) { showError(err.message); }
}

function renderTaskList(list) {
  taskList.innerHTML = "";
  if (list.length === 0) { taskList.innerHTML = '<p class="empty-state">No tasks found.</p>'; return; }
  list.forEach((task, index) => taskList.appendChild(buildTaskCard(task, index)));
}

function isOverdue(task) {
  if (!task.dueDate || task.status === "DONE") return false;
  return new Date(task.dueDate) < new Date(new Date().toDateString());
}

function buildTaskCard(task, index) {
  const overdue = isOverdue(task);
  const card    = document.createElement("div");
  card.className   = "task-card priority-" + task.priority.toLowerCase() + (overdue ? " overdue" : "");
  card.dataset.id    = task.id;
  card.dataset.index = index;
  card.draggable     = true;

  // Drag handle
  const dragHandle = document.createElement("div");
  dragHandle.className = "task-card__drag-handle";
  dragHandle.title = "Drag to reorder";
  dragHandle.textContent = "⠿";
  card.appendChild(dragHandle);

  // Header row
  const header = document.createElement("div");
  header.className = "task-card__header";
  const titleSpan = document.createElement("span");
  titleSpan.className = "task-card__title";
  titleSpan.textContent = task.title;
  if (overdue) {
    const badge = document.createElement("span");
    badge.className = "overdue-badge";
    badge.textContent = "Overdue";
    titleSpan.appendChild(badge);
  }
  const statusBadge = document.createElement("span");
  statusBadge.className = "badge badge--" + task.status.toLowerCase().replace("_", "-");
  statusBadge.textContent = formatStatus(task.status);
  header.appendChild(titleSpan);
  header.appendChild(statusBadge);
  card.appendChild(header);

  // Meta row
  const meta = document.createElement("div");
  meta.className = "task-card__meta";
  const dot = document.createElement("span");
  dot.className = "priority-dot";
  dot.title = task.priority;
  const priorityText = document.createElement("span");
  priorityText.textContent = task.priority;
  meta.appendChild(dot);
  meta.appendChild(priorityText);
  if (task.dueDate) {
    const due = document.createElement("span");
    due.className = "due-date" + (overdue ? " due-date--overdue" : "");
    due.textContent = "📅 " + task.dueDate;
    meta.appendChild(due);
  }
  card.appendChild(meta);

  // Subtask progress bar
  const subtasks = task.subtasks || [];
  const stTotal  = subtasks.length;
  const stDone   = subtasks.filter(s => s.status === "DONE").length;
  const stPct    = stTotal === 0 ? 0 : Math.round((stDone / stTotal) * 100);
  if (stTotal > 0) {
    const prog = document.createElement("div");
    prog.className = "subtask-progress";
    const bar = document.createElement("div");
    bar.className = "subtask-progress__bar";
    const fill = document.createElement("div");
    fill.className = "subtask-progress__fill";
    fill.style.width = stPct + "%";
    fill.style.background = stPct === 100 ? "var(--success)" : "var(--accent)";
    bar.appendChild(fill);
    const label = document.createElement("span");
    label.className = "subtask-progress__label";
    label.textContent = stDone + "/" + stTotal + " subtasks (" + stPct + "%)";
    prog.appendChild(bar);
    prog.appendChild(label);
    card.appendChild(prog);
  }

  // Tags
  const tags = task.tags || [];
  if (tags.length > 0) {
    const tagsRow = document.createElement("div");
    tagsRow.className = "task-card__tags";
    tags.forEach(tag => {
      const pill = document.createElement("span");
      pill.className = "tag-pill tag-pill--sm";
      pill.style.background = tag.color + "20";
      pill.style.color = tag.color;
      pill.style.borderColor = tag.color + "40";
      pill.textContent = tag.name;
      tagsRow.appendChild(pill);
    });
    card.appendChild(tagsRow);
  }



  // Action buttons
  const actions = document.createElement("div");
  actions.className = "task-card__actions";
  const btnView   = document.createElement("button");
  btnView.className = "btn btn--sm btn--secondary";
  btnView.textContent = "View";
  btnView.addEventListener("click", () => openDetail(task));
  const btnStatus = document.createElement("button");
  btnStatus.className = "btn btn--sm btn--status";
  btnStatus.textContent = formatStatus(task.status);
  btnStatus.addEventListener("click", () => openStatusModal(task));
  const btnEdit   = document.createElement("button");
  btnEdit.className = "btn btn--sm btn--primary";
  btnEdit.textContent = "Edit";
  btnEdit.addEventListener("click", () => openEditModal(task));
  const btnDelete = document.createElement("button");
  btnDelete.className = "btn btn--sm btn--danger";
  btnDelete.textContent = "Delete";
  btnDelete.addEventListener("click", () => handleDelete(task.id));
  actions.appendChild(btnView);
  actions.appendChild(btnStatus);
  actions.appendChild(btnEdit);
  actions.appendChild(btnDelete);
  card.appendChild(actions);

  // Drag & Drop
  card.addEventListener("dragstart", (e) => {
    dragSrcIndex = index;
    card.classList.add("dragging");
    e.dataTransfer.effectAllowed = "move";
  });
  card.addEventListener("dragend",  () => card.classList.remove("dragging"));
  card.addEventListener("dragover",  (e) => { e.preventDefault(); card.classList.add("drag-over"); });
  card.addEventListener("dragleave", () => card.classList.remove("drag-over"));
  card.addEventListener("drop", (e) => {
    e.preventDefault();
    card.classList.remove("drag-over");
    const targetIndex = parseInt(card.dataset.index);
    if (dragSrcIndex !== null && dragSrcIndex !== targetIndex) {
      const [moved] = currentDisplayList.splice(dragSrcIndex, 1);
      currentDisplayList.splice(targetIndex, 0, moved);
      taskList.innerHTML = "";
      currentDisplayList.forEach((t, i) => taskList.appendChild(buildTaskCard(t, i)));
    }
    dragSrcIndex = null;
  });

  return card;
}


async function handleDeleteComment(commentId) {
  try {
    await deleteComment(activeTaskId, commentId);
    await loadComments();
  } catch (err) { showError(err.message); }
}

// ─── Subtasks ─────────────────────────────────────────────────────────────────
async function loadSubtasks() {
  if (activeTaskId === null) return;
  try {
    const subtasks = await getSubtasks(activeTaskId);
    const total = subtasks.length;
    const done  = subtasks.filter(s => s.status === "DONE").length;
    const pct   = total === 0 ? 0 : Math.round((done / total) * 100);
    const progressEl = document.getElementById("detail-subtask-progress");
    if (total > 0) {
      progressEl.style.display = "block";
      progressEl.querySelector(".subtask-progress__fill").style.width = pct + "%";
      progressEl.querySelector(".subtask-progress__fill").style.background = pct === 100 ? "var(--success)" : "var(--accent)";
      progressEl.querySelector(".subtask-progress__label").textContent = `${done} of ${total} subtasks done (${pct}%)`;
    } else {
      progressEl.style.display = "none";
    }
    subtaskList.innerHTML = "";
    if (subtasks.length === 0) { subtaskList.innerHTML = '<p class="empty-state">No subtasks yet.</p>'; return; }
    subtasks.forEach(s => {
      const el = document.createElement("div");
      el.className = "subtask";
      const isDone = s.status === "DONE";
      el.innerHTML = `
        <button class="subtask__toggle ${isDone?'done':''}" title="${isDone?'Unmark':'Mark as done'}">${isDone?"✓ Done":"Mark done"}</button>
        <span class="subtask__title ${isDone?"done":""}">${escapeHtml(s.title)}</span>
        <span class="badge badge--${s.status.toLowerCase().replace("_","-")}" style="font-size:.65rem">${formatStatus(s.status)}</span>
        <button class="btn btn--xs btn--danger" style="margin-left:auto">✕</button>`;
      el.querySelector(".btn--danger").addEventListener("click", () => handleDeleteSubtask(s.id));
      el.querySelector(".subtask__toggle").addEventListener("click", () => handleToggleSubtask(s.id, s.status));
      subtaskList.appendChild(el);
    });
  } catch (err) { showError(err.message); }
}

async function handleSubtaskSubmit(e) {
  e.preventDefault();
  const title = subtaskInput.value.trim();
  if (!title) return;
  try {
    await createSubtask(activeTaskId, { title, status: "TODO", priority: "MEDIUM" });
    subtaskInput.value = "";
    await loadSubtasks();
    await loadTasks();
    showToast("Subtask added ✓");
  } catch (err) { showError(err.message); }
}

async function handleDeleteSubtask(subtaskId) {
  try {
    await deleteSubtask(activeTaskId, subtaskId);
    await loadSubtasks();
    await loadTasks();
  } catch (err) { showError(err.message); }
}

// ─── Toggle subtask status ───────────────────────────────────────────────────
async function handleToggleSubtask(subtaskId, currentStatus) {
  const nextStatus = currentStatus === "DONE" ? "TODO" : "DONE";
  try {
    await updateSubtaskStatus(activeTaskId, subtaskId, nextStatus);
    await loadSubtasks();
    await loadTasks();
  } catch (err) { showError(err.message); }
}

// ─── Filters ──────────────────────────────────────────────────────────────────
function applyFilters() {
  filterStatus   = filterStatusEl.value;
  filterPriority = filterPriorityEl.value;
  filterTag      = filterTagEl.value;
  sortBy         = sortByEl.value;
  searchQuery    = searchEl.value;
  loadTasks();
}

// ─── Helpers ──────────────────────────────────────────────────────────────────
function escapeHtml(str) {
  const el = document.createElement("div");
  el.textContent = str;
  return el.innerHTML;
}
function formatStatus(s) { return {TODO:"To Do",IN_PROGRESS:"In Progress",DONE:"Done"}[s] ?? s; }
function formatDateTime(iso) { return iso ? new Date(iso).toLocaleString() : ""; }
