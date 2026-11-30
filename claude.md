# CLAUDE.md

This file provides AI-specific guidance when working with the Flock Workday codebase. For comprehensive documentation, build commands, and setup instructions, see `readme.md`.

## Project Context

**Flock Workday** is a standalone workforce management application. Recently migrated from being a dependent sub-project of flock-eco to a fully independent multi-module Maven project.

**Key architectural decision**: All dependencies from flock-eco have been vendored into the `core` and `user` packages of `workday-application` for complete independence.

## Module Architecture

```
domain/                 # Domain model
workday-application/    # The single application module
  src/main/kotlin/community/flock/eco/workday/
    core/               # Vendored utilities (DO NOT add business logic here)
    user/               # Vendored auth/user management (DO NOT add business logic here)
    application/        # ALL business logic goes here
```

**Important**: the `core` and `user` packages are frozen vendored code (formerly the `workday-core` and `workday-user` modules). New features always go in the `application` package.

## Key Conventions & Patterns

### Package Structure
- `community.flock.eco.workday.core.*` - Core utilities (vendored, avoid modifying)
- `community.flock.eco.workday.user.*` - User/auth (vendored, avoid modifying)
- `community.flock.eco.workday.application.*` - Application code (this is where work happens)

### API Pattern: Wirespec
- Contract definitions: `workday-application/src/main/wirespec/*.ws`
- After modifying `.ws` files, run: `npm run generate` (TypeScript) and rebuild (Kotlin auto-generates)
- Wirespec ensures type safety between frontend and backend
- Use `part` only for fields that repeat across many endpoints: the paging query parameters (`Paging`, `SortedPaging`) and the `x-total` response header (`TotalCount`) in `shared.ws`. Keep type fields written out

### Frontend Import Aliases
- `@workday-core` → `workday-application/src/main/react/core/*`
- `@workday-user` → `workday-application/src/main/react/user/*`
- Use these aliases, not relative paths like `../../../`

### Development Profile
- Always use `-Pdevelop` profile for local development
- Loads test data from `workday-application/src/develop/kotlin`
- Uses H2 database at `./database/db`
- Test users available (see `readme.md` for credentials)

## Important Gotchas

### Frontend Configuration Location
- `package.json`, `tsconfig.json`, `webpack.config.js` are at **ROOT**, not in workday-application
- Run all npm commands from root: `npm start`, `npm test`, etc.

### Build Order Matters
- Modules build in order: domain → workday-application
- If you modify domain, rebuild from root: `./mvnw clean install`

### Database Migrations
- Liquibase changelogs in `workday-application/src/main/database/`
- When entities change: `cd workday-application && ../mvnw clean compile liquibase:update liquibase:diff`
- User-related migrations are the `flock-eco-feature-user-*.yaml` files in `workday-application/src/main/database/` (vendored, don't modify; they must stay at the classpath root because Liquibase records their path)

## Finding Things

### Backend Code
- Controllers/Services: `workday-application/src/main/kotlin/community/flock/eco/workday/application/`
- Domain models: Look in domain-specific packages (e.g., `assignment/`, `expense/`, `person/`)
- Security config: `workday-application/src/main/kotlin/community/flock/eco/workday/application/config/`

### Frontend Code
- Application UI: `workday-application/src/main/react/`
- Shared components: `workday-application/src/main/react/core/components/`
- User management UI: `workday-application/src/main/react/user/user/`

### Configuration
- Dev config: `workday-application/src/main/resources/application-develop.properties`
- Cloud config: `workday-application/src/main/resources/application-cloud.properties`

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
- Run backend: `cd workday-application && ../mvnw spring-boot:run -Pdevelop`
- Run frontend: `npm start` (from root)
- Generate API types: `npm run generate` (from root)

## Migration Notes

This codebase was recently restructured (see `planning.md` for full details):
- **Old**: Inherited from flock-eco-parent and flock-eco-application-parent POMs
- **New**: Fully standalone with vendored dependencies
- **Result**: No external flock-eco dependencies; all code self-contained

When you see references to `flock.eco.core` or `flock.eco.feature.user` in old documentation, these are now the `core` and `user` packages in `workday-application`.