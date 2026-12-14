# Target App: Functional Features

Version: v1.0-clean (baseline, before any planted bugs)

## 1. Features

| ID | Feature | Description | Layer(s) |
|----|---------|-------------|----------|
| F-01 | View task list | The page loads and shows all tasks, or "No tasks yet." when empty. | E2E, API |
| F-02 | Create task | Enter a title and click Add. The task appears in the list, unchecked, and the input is cleared. A blank or whitespace-only title is rejected (UI message "Please enter a task title.", API 400). A title that matches an existing task (trimmed, case-insensitive) is rejected in the UI with "A task with this title already exists." and no request is sent. If the request fails, the page shows "Could not add task." | E2E, API, Unit |
| F-03 | Toggle task done | Tick the checkbox to mark a task done (title shown with a strikethrough). Untick it to mark it not done (strikethrough removed). | E2E, API, Unit |
| F-04 | Delete task | Click Delete. The task is removed from the list. | E2E, API |
| F-05 | Health check | GET /api/health returns status UP. | API, Unit |

### 1.1 Test check-list

<table>
<thead>
<tr><th>Feature</th><th>Test Case</th><th>Type</th><th>Auto-test</th></tr>
</thead>
<tbody>
<tr><td rowspan="3">F-01 View task list</td><td>Page shows all existing tasks</td><td>E2E</td><td><code>TaskListE2ETest.showsAllExistingTasks</code></td></tr>
<tr><td>Page shows "No tasks yet." when the list is empty</td><td>E2E</td><td><code>TaskListE2ETest.showsEmptyMessageWhenNoTasks</code></td></tr>
<tr><td>GET /api/tasks returns an array of tasks</td><td>API</td><td><code>TaskApiTest.createThenListReturnsTask</code> (checks the list contains the created task)</td></tr>
<tr><td rowspan="9">F-02 Create task</td><td>Valid title: task appears in the list, unchecked</td><td>E2E</td><td><code>CreateTaskE2ETest.addsUncheckedTask</code></td></tr>
<tr><td>Valid title: POST returns 201 with the task, done = false</td><td>API</td><td><code>TaskApiTest.createThenListReturnsTask</code>, <code>TaskServiceTest.createStoresNewTaskAsNotDone</code> (unit)</td></tr>
<tr><td>Input field is cleared after a successful add</td><td>E2E</td><td><code>CreateTaskE2ETest.clearsInputAfterAdd</code></td></tr>
<tr><td>Blank or whitespace-only title: UI shows "Please enter a task title." and sends no request</td><td>E2E</td><td><code>CreateTaskE2ETest.rejectsBlankTitle</code></td></tr>
<tr><td>Duplicate title: UI shows "A task with this title already exists." and sends no request</td><td>E2E</td><td><code>CreateTaskE2ETest.rejectsDuplicateTitle</code></td></tr>
<tr><td>Duplicate title in a different case: UI shows "A task with this title already exists." and sends no request</td><td>E2E</td><td><code>CreateTaskE2ETest.rejectsDuplicateTitleIgnoringCase</code></td></tr>
<tr><td>Blank title: POST returns 400</td><td>API</td><td><code>TaskApiTest.createWithBlankTitleReturnsBadRequest</code></td></tr>
<tr><td>Missing title: POST returns 400</td><td>API</td><td><code>TaskApiTest.createWithMissingTitleReturnsBadRequest</code></td></tr>
<tr><td>Failed create request: UI shows "Could not add task."</td><td>E2E</td><td><code>CreateTaskE2ETest.showsErrorWhenCreateFails</code> (fault simulated by stubbing <code>fetch</code> in the page)</td></tr>
<tr><td rowspan="5">F-03 Toggle task done</td><td>Tick checkbox: title shown with strikethrough</td><td>E2E</td><td><code>ToggleTaskE2ETest.marksTaskDone</code></td></tr>
<tr><td>Untick a done task: strikethrough removed</td><td>E2E</td><td><code>ToggleTaskE2ETest.marksTaskNotDone</code></td></tr>
<tr><td>PATCH with done = true returns 200 with the updated task</td><td>API</td><td><code>TaskApiTest.patchMarksTaskDone</code>, <code>TaskServiceTest.updateDoneChangesStatus</code> (unit)</td></tr>
<tr><td>PATCH with done = false returns 200 with the updated task</td><td>API</td><td><code>TaskApiTest.patchMarksTaskNotDone</code></td></tr>
<tr><td>PATCH with an unknown ID returns 404</td><td>API</td><td><code>TaskApiTest.patchUnknownTaskReturnsNotFound</code>, <code>TaskServiceTest.updateDoneThrowsForUnknownId</code> (unit)</td></tr>
<tr><td rowspan="3">F-04 Delete task</td><td>Click Delete: task is removed from the list</td><td>E2E</td><td><code>DeleteTaskE2ETest.removesTask</code></td></tr>
<tr><td>DELETE returns 204 with no body</td><td>API</td><td><code>TaskApiTest.deleteTaskReturnsNoContent</code></td></tr>
<tr><td>DELETE with an unknown ID returns 404</td><td>API</td><td><code>TaskApiTest.deleteUnknownTaskReturnsNotFound</code></td></tr>
<tr><td>F-05 Health check</td><td>GET /api/health returns 200 with {"status":"UP"}</td><td>API</td><td><code>HealthControllerTest.healthReturnsUp</code></td></tr>
</tbody>
</table>

## 2. Business rules

| ID | Rule |
|----|------|
| R-01 | A new task is always created with done = false. |
| R-02 | The title is required and must not be blank (the server checks with @NotBlank). |
| R-03 | Updating or deleting an unknown ID returns 404. |
| R-04 | Creating a task returns 201 with the created task in the body. |
| R-05 | Deleting a task returns 204 with no body. |
| R-06 | Tasks are kept in an in-memory H2 database. All data is lost on restart. |
| R-07 | The UI rejects a title that matches an existing task (trimmed, case-insensitive) without sending a request. The API does not enforce this. |

## 3. REST API

| Method | Path | Request body | Success | Error responses |
|--------|------|--------------|---------|-----------------|
| GET | /api/health | none | 200 `{"status":"UP"}` | none |
| GET | /api/tasks | none | 200, array of tasks | none |
| POST | /api/tasks | `{"title": "..."}` | 201, the task | 400 blank or missing title |
| PATCH | /api/tasks/{id} | `{"done": true/false}` | 200, the task | 404 unknown ID |
| DELETE | /api/tasks/{id} | none | 204 | 404 unknown ID |

Task JSON shape: `{"id": number, "title": string, "done": boolean}`

## 4. UI elements (E2E locators)

| Element | Locator | Purpose |
|---------|---------|---------|
| Title input | `data-testid="new-task-title"` | Enter a new task title |
| Add button | `data-testid="add-task"` | Submit the form |
| Error text | `data-testid="error-message"` | Validation and failure messages |
| Task list | `data-testid="task-list"` | Container for task items |
| Task item | `data-testid="task-item"` | One task row |
| Done checkbox | `data-testid="task-done"` | Toggle done state |
| Task title | `data-testid="task-title"` | Task text, strikethrough when done |
| Delete button | `data-testid="task-delete"` | Remove the task |
| Empty message | `data-testid="empty-message"` | Shown when there are no tasks |

## 5. Known limitations and behaviors to be aware of

These are not planted bugs. They are the current behavior of the clean app, and tests should document them.

- **No title length limit in the API.** The database column is the default length (255 characters). A longer title may cause a server error instead of a 400. Confirm the actual behavior with a test.
- **Titles are not trimmed on the server.** The browser trims input, but a direct API call with `"  Buy milk  "` stores the spaces.
- **Duplicate titles are rejected only in the UI.** The API still accepts them.
- **No editing of titles.** Only the done state can be changed.
- **No ordering guarantee.** The list order is whatever the database returns, which is normally insertion order, but it's not specified.
- **No filtering, pagination, or sorting.**
- **No authentication or multiple users.** All tasks are shared.
- **Failed toggle or delete requests are not shown in the UI.** The page reloads the list either way.
- **Delete has no confirmation step.**
- **IDs are auto-generated numbers.** Tests should read IDs from responses rather than assume a value like 1.
- **Data is shared across tests in one run** when they use the same Spring context. E2E tests run in parallel (4 threads) against one app, so each test uses uniquely titled data and deletes only its own tasks. The empty-state E2E test runs isolated (`@Isolated`) after the parallel tests.

## 6. Not in scope for v1.0

- Due dates, priorities, categories, or any other task fields
- User accounts or login
- Editing a task's title
- Data persistence across restarts
- Any AI features (an optional Claude-powered summary endpoint was discussed as a later addition)
