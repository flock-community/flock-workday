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

### Isolated Domain per Slice
A slice keeps its business logic free of Spring and JPA, the way `expense`, `person`, `client`, `project`, `laptop` and `logo` do:

- `domain/.../domain/<feature>/`: the domain model (plain Kotlin), the form the service takes, `<Feature>PersistencePort` and `<Feature>Service` (a plain class)
- `app/.../application/<feature>/`: the JPA entity and repository, `<Feature>PersistenceAdapter` (implements the port, owns the transaction), `<Feature>Configuration` (creates the domain service as a bean), `<Feature>Mapper.kt` and the controller
- A domain object carries the entity's numeric id as `internalId`; an adapter that needs another slice's entity takes a reference with `entityManager.getReference`
- Slices that are not isolated yet (see the list in `readme.md`) still work on JPA entities; they get a person's entity from `PersonEntityFinder`

### Mapping: K-Mapper
Entity, domain and API types are mapped with [K-Mapper](https://github.com/flock-community/kmapper) (`mapper { }`), in `<Feature>Mapper.kt`: `toDomain()` / `toEntity()` between entity and domain, `produce()` / `consume()` between domain and API. Version 0.0.15 is the one built for Kotlin 2.3.20, and it has sharp edges (reported in [flock-community/kmapper#35](https://github.com/flock-community/kmapper/issues/35); 0.0.17 has them too). Stick to these rules:

- **Map a nullable nested object by hand** (`address = it.address?.toDomain()`). Left to K-Mapper it compiles, and throws a NullPointerException at runtime when the value is null
- **Set every constructor parameter of the target class**, also the ones with a default: when the class comes from another module (or from an incremental build) K-Mapper cannot fall back on its default (compiler crash)
- **Copy a mutable collection into a read-only one by hand** (`authorities = it.authorities.toSet()`): K-Mapper rejects a value whose type is a subtype of the parameter type, or crashes on it. Pass `null` through a typed `val` when the source has a property of the same name
- **Keep the block to plain expressions.** One lambda (`it.files.map { file -> file.toDomain() }`) is fine; a lambda inside that lambda is miscompiled. Put such logic in a function and call it
- **Do not assign a `val` in an `init` block** anywhere in the code base: the plugin rewrites assignments to a `val`, which breaks deferred initialisation
- Build with `-Dkotlin.compiler.incremental=false` when in doubt: an incremental build can hide these errors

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