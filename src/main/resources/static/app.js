const form = document.getElementById('new-task-form');
const titleInput = document.getElementById('new-task-title');
const list = document.getElementById('task-list');
const emptyMessage = document.getElementById('empty-message');
const errorMessage = document.getElementById('error-message');
let currentTasks = [];

function showError(message) {
  errorMessage.textContent = message;
  errorMessage.hidden = !message;
}

function renderTasks(tasks) {
  currentTasks = tasks;
  list.innerHTML = '';
  emptyMessage.hidden = tasks.length > 0;

  for (const task of tasks) {
    const item = document.createElement('li');
    item.dataset.testid = 'task-item';
    item.dataset.taskId = task.id;

    const checkbox = document.createElement('input');
    checkbox.type = 'checkbox';
    checkbox.checked = task.done;
    checkbox.dataset.testid = 'task-done';
    checkbox.addEventListener('change', () => toggleTask(task.id, checkbox.checked));

    const label = document.createElement('span');
    label.textContent = task.title;
    label.dataset.testid = 'task-title';
    if (task.done) label.classList.add('done');

    const deleteButton = document.createElement('button');
    deleteButton.textContent = 'Delete';
    deleteButton.dataset.testid = 'task-delete';
    deleteButton.addEventListener('click', () => deleteTask(task.id));

    item.append(checkbox, label, deleteButton);
    list.appendChild(item);
  }
}

async function loadTasks() {
  const response = await fetch('/api/tasks');
  renderTasks(await response.json());
}

async function addTask(event) {
  event.preventDefault();
  const title = titleInput.value.trim();
  if (!title) {
    showError('Please enter a task title.');
    return;
  }
  const normalizedTitle = title.toLowerCase();
  const isDuplicate = currentTasks.some(task => task.title.trim().toLowerCase() === normalizedTitle);
  if (isDuplicate) {
    showError('A task with this title already exists.');
    return;
  }
  showError('');

  const response = await fetch('/api/tasks', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ title })
  });

  if (!response.ok) {
    showError('Could not add task.');
    return;
  }
  titleInput.value = '';
  await loadTasks();
}

async function toggleTask(id, done) {
  await fetch(`/api/tasks/${id}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ done })
  });
  await loadTasks();
}

async function deleteTask(id) {
  await fetch(`/api/tasks/${id}`, { method: 'DELETE' });
  await loadTasks();
}

form.addEventListener('submit', addTask);
loadTasks();
