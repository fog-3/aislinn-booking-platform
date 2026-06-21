# Commit Message Convention

To maintain a readable and automated project history, this repository strictly follows the **Conventional Commits** standard. 

By enforcing this structure, we ensure that looking through the Git history immediately communicates *what* was done and *where* it happened without needing to read the code diffs.

## Format

Every commit message must follow this exact structure:

```text
<type>(<scope>): <subject>
```

*Note: Do not put a period at the end of the subject line.*

---

## 1. Allowed `<type>` Values

The `type` dictates the nature of the change. Use one of the following:

* **`feat`**: A new feature for the user or a new capability.
* **`fix`**: A bug fix for the user or system.
* **`refactor`**: A code change that neither fixes a bug nor adds a feature (e.g., extracting a method, renaming variables for clarity).
* **`docs`**: Changes to the documentation only (e.g., `README.md`, API specs).
* **`chore`**: Routine tasks, maintenance, dependency updates, or configuration changes (e.g., updating `.gitignore`, Dockerfile tweaks).
* **`style`**: Formatting changes that do not affect the meaning of the code (white-space, missing semi-colons, CSS styling fixes).
* **`test`**: Adding missing tests or correcting existing tests.

---

## 2. Allowed `<scope>` Values

Because this is a monorepo containing both the React frontend and Spring Boot backend, providing a `scope` is **mandatory**. It tells the reviewer exactly which part of the system was modified.

Use one of the following scopes:

* **`(api)`**: Changes to the Spring Boot backend REST controllers or services.
* **`(db)`**: Changes to PostgreSQL migrations, JPA entities, or repositories.
* **`(ui)`**: Changes to React components, pages, or styling.
* **`(auth)`**: Changes related to JWT security, login, or the OTP recovery flow.
* **`(admin)`**: Changes specifically affecting the protected admin dashboard.
* **`(public)`**: Changes specifically affecting the guest-facing pages.
* **`(infra)`**: Changes to Docker, Nginx, or deployment scripts.

---

## 3. The `<subject>` Rules

The subject contains a succinct description of the change.

1. **Use the imperative, present tense:** "change" not "changed" nor "changes". (Think of it as a command: *"If applied, this commit will [subject]"*).
2. Don't capitalize the first letter.
3. No dot (`.`) at the end.
4. Keep it under 50 characters if possible.

---

## Examples for Aislinn Rentals

**Good Commits:**

* `feat(auth): implement one-time password email recovery`
* `fix(api): resolve overlapping dates in availability transaction`
* `ui(admin): add time-boxed Gantt chart to dashboard`
* `docs(readme): update database ERD and deployment steps`
* `chore(infra): update docker-compose to include postgres 16`
* `refactor(api): extract date overlapping logic into utility class`

**Bad Commits:**

* `fixed the calendar bug` *(Missing type, scope, and uses past tense)*
* `feat(UI): Added a new button.` *(Capitalized scope, capitalized subject, ends with a period)*
* `update` *(Provides absolutely no context)*
