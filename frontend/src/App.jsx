
import { useEffect, useMemo, useState } from "react";
import "./App.css";

const API = "http://localhost:8080/tasks";

function App() {
  const [tasks, setTasks] = useState([]);
  const [title, setTitle] = useState("");
  const [filter, setFilter] = useState("all");
  const [editingId, setEditingId] = useState(null);
  const [editingTitle, setEditingTitle] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function loadTasks() {
    try {
      setError("");
      const response = await fetch(API);
      if (!response.ok) throw new Error("Could not load tasks.");
      setTasks(await response.json());
    } catch {
      setError("Couldn't connect to Spring Boot. Make sure the backend is running.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadTasks();
  }, []);

  async function addTask(event) {
    event.preventDefault();
    const cleanTitle = title.trim();
    if (!cleanTitle) return;

    const nextId = Math.max(0, ...tasks.map((task) => task.id)) + 1;

    try {
      const response = await fetch(API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ id: nextId, title: cleanTitle, completed: false }),
      });
      if (!response.ok) throw new Error("Could not add task.");
      setTitle("");
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  async function toggleTask(task) {
    try {
      const response = await fetch(`${API}/${task.id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          id: task.id,
          title: task.title,
          completed: !task.completed,
        }),
      });
      if (!response.ok) throw new Error("Could not update task.");
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  async function deleteTask(id) {
    try {
      const response = await fetch(`${API}/${id}`, { method: "DELETE" });
      if (!response.ok) throw new Error("Could not delete task.");
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  async function saveEdit(id) {
    const cleanTitle = editingTitle.trim();
    if (!cleanTitle) return;

    const task = tasks.find((item) => item.id === id);
    if (!task) return;

    try {
      const response = await fetch(`${API}/${id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          id,
          title: cleanTitle,
          completed: task.completed,
        }),
      });
      if (!response.ok) throw new Error("Could not save changes.");
      setEditingId(null);
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  const filteredTasks = useMemo(() => {
    if (filter === "active") return tasks.filter((task) => !task.completed);
    if (filter === "completed") return tasks.filter((task) => task.completed);
    return tasks;
  }, [tasks, filter]);

  const completedCount = tasks.filter((task) => task.completed).length;
  const activeCount = tasks.length - completedCount;
  const progress = tasks.length
    ? Math.round((completedCount / tasks.length) * 100)
    : 0;

  return (
    <main className="app-shell">
      <header className="topbar">
        <a className="brand" href="/">
          <span className="brand-icon">✓</span>
          taskflow
        </a>
        <span className="topbar-label">YOUR PERSONAL WORKSPACE</span>
      </header>

      <section className="dashboard">
        <div className="welcome">
          <div>
            <p className="eyebrow">YOUR WORKSPACE</p>
            <h1>Make today count.</h1>
            <p className="subtitle">
              Small steps. Big progress. Keep your day moving.
            </p>
          </div>
          <div className="date-chip">
            <span className="date-dot" />
            Stay on track
          </div>
        </div>

        <section className="stats-grid">
          <article className="stat-card">
            <span className="stat-label">TOTAL TASKS</span>
            <strong>{tasks.length}</strong>
            <span className="stat-note">All your tasks</span>
          </article>
          <article className="stat-card">
            <span className="stat-label">IN PROGRESS</span>
            <strong>{activeCount}</strong>
            <span className="stat-note">Still to do</span>
          </article>
          <article className="stat-card">
            <span className="stat-label">COMPLETED</span>
            <strong>{completedCount}</strong>
            <span className="stat-note">Nicely done</span>
          </article>
          <article className="stat-card progress-card">
            <span className="stat-label">YOUR PROGRESS</span>
            <strong>{progress}%</strong>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${progress}%` }} />
            </div>
            <span className="stat-note">Keep it going</span>
          </article>
        </section>

        <section className="task-panel">
          <div className="panel-heading">
            <div>
              <p className="eyebrow">THE PLAN</p>
              <h2>Your tasks</h2>
            </div>
            <span className="task-count">{tasks.length} tasks</span>
          </div>

          <form className="add-form" onSubmit={addTask}>
            <input
              value={title}
              onChange={(event) => setTitle(event.target.value)}
              placeholder="What needs to get done?"
              aria-label="New task title"
            />
            <button type="submit" disabled={!title.trim()}>
              <span>＋</span> Add task
            </button>
          </form>

          {error && <p className="error-message">{error}</p>}

          <div className="filter-row">
            <div className="filters">
              {["all", "active", "completed"].map((item) => (
                <button
                  key={item}
                  className={`filter-button ${filter === item ? "selected" : ""}`}
                  onClick={() => setFilter(item)}
                  type="button"
                >
                  {item[0].toUpperCase() + item.slice(1)}
                </button>
              ))}
            </div>
            <button className="refresh-button" onClick={loadTasks} type="button">
              ↻ Refresh
            </button>
          </div>

          {loading ? (
            <div className="empty-state">Loading your tasks...</div>
          ) : filteredTasks.length === 0 ? (
            <div className="empty-state">
              <span className="empty-icon">✦</span>
              <h3>{tasks.length ? "Nothing in this filter" : "A fresh start"}</h3>
              <p>
                {tasks.length
                  ? "Try another filter to see your tasks."
                  : "Add your first task above and get moving."}
              </p>
            </div>
          ) : (
            <div className="task-list">
              {filteredTasks.map((task) => (
                <article className="task-item" key={task.id}>
                  <button
                    className={`task-check ${task.completed ? "checked" : ""}`}
                    onClick={() => toggleTask(task)}
                    aria-label={task.completed ? "Mark as active" : "Mark as completed"}
                    type="button"
                  >
                    {task.completed ? "✓" : ""}
                  </button>

                  <div className="task-content">
                    {editingId === task.id ? (
                      <form
                        className="edit-form"
                        onSubmit={(event) => {
                          event.preventDefault();
                          saveEdit(task.id);
                        }}
                      >
                        <input
                          value={editingTitle}
                          onChange={(event) => setEditingTitle(event.target.value)}
                          autoFocus
                        />
                        <button type="submit">Save</button>
                        <button
                          type="button"
                          className="cancel-edit"
                          onClick={() => setEditingId(null)}
                        >
                          Cancel
                        </button>
                      </form>
                    ) : (
                      <>
                        <span className={`task-title ${task.completed ? "done" : ""}`}>
                          {task.title}
                        </span>
                        <span className="task-meta">
                          TASK #{String(task.id).padStart(3, "0")}
                        </span>
                      </>
                    )}
                  </div>

                  {editingId !== task.id && (
                    <div className="task-actions">
                      <button
                        type="button"
                        onClick={() => {
                          setEditingId(task.id);
                          setEditingTitle(task.title);
                        }}
                        aria-label="Edit task"
                        title="Edit"
                      >
                        ✎
                      </button>
                      <button
                        type="button"
                        className="delete-action"
                        onClick={() => deleteTask(task.id)}
                        aria-label="Delete task"
                        title="Delete"
                      >
                        ×
                      </button>
                    </div>
                  )}
                </article>
              ))}
            </div>
          )}
        </section>

        <footer className="footer">
          <span>Built with React + Spring Boot</span>
          <span>One task at a time.</span>
        </footer>
      </section>
    </main>
  );
}

export default App;
