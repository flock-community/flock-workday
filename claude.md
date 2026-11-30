# CLAUDE.md

This file provides AI-specific guidance when working with the Flock Workday codebase. For comprehensive documentation, build commands, and setup instructions, see `readme.md`.

## Project Context

**Flock Workday** is a standalone workforce management application. Recently migrated from being a dependent sub-project of flock-eco to a fully independent multi-module Maven project.

**Key architectural decision**: All dependencies from flock-eco have been vendored into `app` for complete independence.

## Module Architecture

```
domain/                 # Domain model
app/                    # The single application module
  src/main/kotlin/community/flock/eco/workday/application/
    <feature>/          # One package per feature (vertical slice): person, assignment, workday, cv, ...
    common/             # Shared by several slices: base entities, Day, Period, date and paging helpers
    config/             # Spring, security and wirespec configuration
    migrations/         # Liquibase custom changes (class names are recorded by Liquibase, do not move)
```

**Important**: the backend is organised in vertical slices. A feature's controller, service, repository, entity, form and authority all live together in that feature's package; there are no `controllers`, `services`, `model` or `repository` layer packages.

## Key Conventions & Patterns

### Package Structure
- `community.flock.eco.workday.application.<feature>` - Everything for one feature. Slices are flat packages (see `expense` or `person`)
- New features get their own package; code for an existing feature goes in that feature's package
- `application.common` is only for code that several slices share. Do not put business logic of a single feature there
- `application.contract.model` is the one sub-package: the `ContractService` entity would clash with the `ContractService` service
- Tests live in the same package as the code they test (`app/src/test/kotlin/.../application/<feature>`); shared test infrastructure stays in `workday.helpers`, `workday.config` and `workday.utils`
- The user-only test context is `community.flock.eco.workday.config.UserTestConfig`

### API Pattern: Wirespec
- Contract definitions: `app/src/main/wirespec/*.ws`
- After modifying `.ws` files, run: `npm run generate` (TypeScript) and rebuild (Kotlin auto-generates)
- Wirespec ensures type safety between frontend and backend
- Use `part` only for fields that repeat across many endpoints: the paging query parameters (`Paging`, `SortedPaging`) and the `x-total` response header (`TotalCount`) in `shared.ws`. Keep type fields written out

### Frontend Import Aliases
- `@workday-core` → `app/src/main/react/core/*`
- `@workday-user` → `app/src/main/react/user/*`
- Use these aliases, not relative paths like `../../../`

### Development Profile
- Always use `-Pdevelop` profile for local development
- Loads test data from `app/src/develop/kotlin`
- Uses H2 database at `./database/db`
- Test users available (see `readme.md` for credentials)

## Important Gotchas

### Frontend Configuration Location
- `package.json`, `tsconfig.json`, `webpack.config.js` are at **ROOT**, not in app
- Run all npm commands from root: `npm start`, `npm test`, etc.

### Build Order Matters
- Modules build in order: domain → app
- If you modify domain, rebuild from root: `./mvnw clean install`

### Database Migrations
- Liquibase changelogs in `app/src/main/database/`
- When entities change: `cd app && ../mvnw clean compile liquibase:update liquibase:diff`
- User-related migrations are the `flock-eco-feature-user-*.yaml` files in `app/src/main/database/` (vendored, don't modify; they must stay at the classpath root because Liquibase records their path)

## Finding Things

### Backend Code
- Everything for a feature: `app/src/main/kotlin/community/flock/eco/workday/application/<feature>/` (e.g., `assignment/`, `expense/`, `person/`)
- User and auth: `application/user/`
- Security config: `app/src/main/kotlin/community/flock/eco/workday/application/config/`

### Frontend Code
- Application UI: `app/src/main/react/`
- Shared components: `app/src/main/react/core/components/`
- User management UI: `app/src/main/react/user/user/`

### Configuration
- Dev config: `app/src/main/resources/application-develop.properties`
- Cloud config: `app/src/main/resources/application-cloud.properties`

## Testing Context

### Playwright Tests
- Location: `tests/` directory (project root)
- Results: `test-results/` directory
- **Important**: Always use Playwright MCP to debug tests. Do not write debug tests manually.
- Always check `test-results/` for latest test status before modifying tests

### Jest Tests
- Run from root: `npm test`
- Uses same TypeScript path mappings as application

## Current Work Status

Currently working on: Creating Playwright tests for user with admin role.

## Quick Reference

For detailed commands, see `readme.md`. Most common:
- Build all: `./mvnw clean install` (from root)
- Run backend: `cd app && ../mvnw spring-boot:run -Pdevelop`
- Run frontend: `npm start` (from root)
- Generate API types: `npm run generate` (from root)

## Migration Notes

This codebase was recently restructured (see `planning.md` for full details):
- **Old**: Inherited from flock-eco-parent and flock-eco-application-parent POMs
- **New**: Fully standalone with vendored dependencies
- **Result**: No external flock-eco dependencies; all code self-contained

When you see references to `flock.eco.core` or `flock.eco.feature.user` in old documentation, these now live in the `application.common` (plus `document` and `email`) and `application.user` packages in `app`.