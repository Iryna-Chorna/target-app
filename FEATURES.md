# Target App: Functional Features

Version: v1.0-clean (baseline, before any planted bugs)

## 1. Features

| ID | Feature | Description | Layer(s) |
|----|---------|-------------|----------|
| F-01 | View task list | The page loads and shows all tasks, or "No tasks yet." when empty. | E2E, API | <ul><li>To be implemented</li><li>To be implemented</li><li>`TaskApiTest.createThenListReturnsTask` (checks the list contains the created task)</li></ul> |
| F-02 | Create task | Enter a title and click Add. The task appears in the list, unchecked, and the input is cleared. A blank or whitespace-only title is rejected (UI message "Please enter a task title.", API 400). If the request fails, the page shows "Could not add task." | E2E, API, Unit | <ul><li>To be implemented</li><li>`TaskApiTest.createThenListReturnsTask`</li><li>To be implemented</li><li>To be implemented</li><li>`TaskApiTest.createWithBlankTitleReturnsBadRequest` (blank title only; missing title: To be implemented)</li><li>To be implemented</li></ul> |
| F-03 | Toggle task done | Tick the checkbox to mark a task done (title shown with a strikethrough). Untick it to mark it not done (strikethrough removed). | E2E, API, Unit | <ul><li>To be implemented</li><li>To be implemented</li><li>`TaskApiTest.patchMarksTaskDone` (done = true only; done = false: To be implemented), `TaskServiceTest.updateDoneChangesStatus` (unit)</li><li>`TaskApiTest.patchUnknownTaskReturnsNotFound`, `TaskServiceTest.updateDoneThrowsForUnknownId` (unit)</li></ul> |
| F-04 | Delete task | Click Delete. The task is removed from the list. | E2E, API | <ul><li>To be implemented</li><li>To be implemented</li><li>`TaskApiTest.deleteUnknownTaskReturnsNotFound`</li></ul> |
| F-05 | Health check | GET /api/health returns status UP. | API, Unit | <ul><li>`HealthControllerTest.healthReturnsUp`</li></ul> |

### 1.1 Test check-list

| Feature | Test Cases | Auto-test |
|---------|------------|-----------|
| F-01 View task list | <ul><li>Page shows all existing tasks</li><li>Page shows "No tasks yet." when the list is empty</li><li>GET /api/tasks returns an array of tasks</li></ul> | <ul><li>To be implemented</li><li>To be implemented</li><li>`TaskApiTest.createThenListReturnsTask` (checks the list contains the created task)</li></ul> |
| F-02 Create task | <ul><li>Valid title: task appears in the list, unchecked (E2E)</li><li>Valid title: POST returns 201 with the task, done = false (API)</li><li>Input field is cleared after a successful add (E2E)</li><li>Blank or whitespace-only title: UI shows "Please enter a task title." and sends no request (E2E)</li><li>Blank or missing title: POST returns 400 (API)</li><li>Failed create request: UI shows "Could not add task." (E2E, needs a fault to trigger)</li></ul> | <ul><li>To be implemented</li><li>`TaskApiTest.createThenListReturnsTask`</li><li>To be implemented</li><li>To be implemented</li><li>`TaskApiTest.createWithBlankTitleReturnsBadRequest` (blank title only; missing title: To be implemented)</li><li>To be implemented</li></ul> |
| F-03 Toggle task done | <ul><li>Tick checkbox: title shown with strikethrough (E2E)</li><li>Untick a done task: strikethrough removed (E2E)</li><li>PATCH with done = true / false returns 200 with the updated task (API)</li><li>PATCH with an unknown ID returns 404 (API)</li></ul> | <ul><li>To be implemented</li><li>To be implemented</li><li>`TaskApiTest.patchMarksTaskDone` (done = true only; done = false: To be implemented), `TaskServiceTest.updateDoneChangesStatus` (unit)</li><li>`TaskApiTest.patchUnknownTaskReturnsNotFound`, `TaskServiceTest.updateDoneThrowsForUnknownId` (unit)</li></ul> |
| F-04 Delete task | <ul><li>Click Delete: task is removed from the list (E2E)</li><li>DELETE returns 204 with no body (API)</li><li>DELETE with an unknown ID returns 404 (API)</li></ul> | <ul><li>To be implemented</li><li>To be implemented</li><li>`TaskApiTest.deleteUnknownTaskReturnsNotFound`</li></ul> |
| F-05 Health check | <ul><li>GET /api/health returns 200 with {"status":"UP"}</li></ul> | <ul><li>`HealthControllerTest.healthReturnsUp`</li></ul> |

## 2. Business rules

| ID | Rule |
|----|------|
| R-01 | A new task is always created with done = false. |
| R-02 | The title is required and must not be blank (the server checks with @NotBlank). |
| R-03 | Updating or deleting an unknown ID returns 404. |
| R-04 | Creating a task returns 201 with the created task in the body. |
| R-05 | Deleting a task returns 204 with no body. |
| R-06 | Tasks are kept in an in-memory H2 database. All data is lost on restart. |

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
- **Duplicate titles are allowed.**
- **No editing of titles.** Only the done state can be changed.
- **No ordering guarantee.** The list order is whatever the database returns, which is normally insertion order, but it's not specified.
- **No filtering, pagination, or sorting.**
- **No authentication or multiple users.** All tasks are shared.
- **Failed toggle or delete requests are not shown in the UI.** The page reloads the list either way.
- **Delete has no confirmation step.**
- **IDs are auto-generated numbers.** Tests should read IDs from responses rather than assume a value like 1.
- **Data is shared across tests in one run** when they use the same Spring context. Tests should create the data they need and not depend on other tests' data.

## 6. Not in scope for v1.0

- Due dates, priorities, categories, or any other task fields
- User accounts or login
- Editing a task's title
- Data persistence across restarts
- Any AI features (an optional Claude-powered summary endpoint was discussed as a later addition)
