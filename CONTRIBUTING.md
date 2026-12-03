# Contributing to StockFlow

Thank you for taking the time to contribute! This document covers how to report issues, propose changes, and submit pull requests.

---

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Reporting Bugs](#reporting-bugs)
- [Suggesting Enhancements](#suggesting-enhancements)
- [Development Workflow](#development-workflow)
- [Pull Request Guidelines](#pull-request-guidelines)
- [Coding Conventions](#coding-conventions)

---

## Code of Conduct

Be respectful and constructive. Harassment or hostile behavior in any form won't be tolerated.

---

## Getting Started

1. Fork the repository on GitHub.
2. Clone your fork locally:
   ```bash
   git clone https://github.com/<your-username>/StockFlow.git
   cd StockFlow
   ```
3. Follow the setup instructions in [README.md](README.md) to run the project locally.
4. Create a feature branch from `main`:
   ```bash
   git checkout -b feat/your-feature-name
   ```

---

## Reporting Bugs

Before opening an issue, search existing issues to avoid duplicates.

When filing a bug report, include:
- **What you did** — the exact steps to reproduce
- **What you expected** — the behavior you anticipated
- **What happened** — the actual result, including error messages or screenshots
- **Environment** — OS, JDK version, Node.js version, browser

---

## Suggesting Enhancements

Open an issue with the `enhancement` label. Describe:
- The problem the feature solves
- Your proposed solution and any alternatives you considered
- Whether you are willing to implement it yourself

---

## Development Workflow

### Backend (Java / Spring Boot)

```bash
# Run all tests
mvn clean test

# Start the dev server (requires MySQL running locally)
mvn spring-boot:run
```

Tests use an in-memory H2 database, so a MySQL instance is **not** required to run them.

### Frontend (React / Vite)

```bash
cd frontend
npm install
npm run dev    # dev server on http://localhost:3000
npm run build  # production build
```

---

## Pull Request Guidelines

1. **Keep PRs focused.** One logical change per PR makes review easier.
2. **All backend tests must pass** (`mvn test`).
3. **Frontend must build** (`npm run build` in `frontend/`).
4. **Update documentation** if your change affects the API, configuration, or setup steps.
5. Write a clear PR description: what changed and why.
6. Reference any related issue numbers (e.g. `Closes #42`).

---

## Coding Conventions

### Backend

- Three-layer architecture: Controller → Service → Repository. Keep business logic in Services.
- Use DTOs for all request and response bodies; do not expose JPA entities directly.
- Annotate transactional operations with `@Transactional`.
- Throw domain-specific exceptions (`ResourceNotFoundException`, `InsufficientStockException`, `ConflictException`); the `GlobalExceptionHandler` maps them to HTTP status codes.
- Follow existing field and method naming (camelCase, descriptive names).

### Frontend

- One component per file. Keep components under ~200 lines; extract sub-components when they grow larger.
- Use React hooks for local state; use Context only for truly global state (auth, toasts).
- All API calls go through `src/services/api.js` — do not create ad-hoc axios instances.
- CSS follows the existing custom property (design token) system defined in `App.css`.

---

## Questions?

Open a GitHub Discussion or reach out via the contact info in the README.
