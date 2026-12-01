# CLAUDE.md

This file provides AI-specific guidance when working with the Flock Workday codebase. For comprehensive documentation, build commands, and setup instructions, see `readme.md`.

## Project Context

**Flock Workday** is a standalone workforce management application. Recently migrated from being a dependent sub-project of flock-eco to a fully independent Maven project.

**Key architectural decision**: All dependencies from flock-eco have been vendored into `app` for complete independence.

## Module Architecture

```
app/                    # The single Maven module
  src/main/kotlin/community/flock/eco/workday/application/
    <feature>/          # One package per feature (vertical slice): person, assignment, workday, cv, ...
      controller/       # REST controllers (wirespec handlers)
      service/          # Spring services, mail services
      repository/       # Spring Data repositories and persistence adapters
      model/            # JPA entities, enums, value classes
      form/             # Input types of the services
      mapper/           # K-Mapper mappings (<Feature>Mapper.kt)
      config/           # Spring configuration and properties
      authority/        # Authority enum
      domain/           # Isolated domain: model, form, persistence port, service (no Spring, no JPA)
    common/             # Shared by several slices, with the same technical packages
    config/             # Spring, security and wirespec configuration of the application
    migrations/         # Liquibase custom changes (class names are recorded by Liquibase, do not move)
```

**Important**: the backend is organised in vertical slices first, technical packages second. Everything for a feature lives under that feature's package; inside it the classes are grouped the usual Spring Boot way. A slice only has the packages it needs.

## Key Conventions & Patterns

### Package Structure
- `community.flock.eco.workday.application.<feature>.<layer>` - New features get their own slice; code for an existing feature goes in that feature's slice
- `application.common` is only for code that several slices share. Do not put business logic of a single feature there
- Tests live in the same package as the code they test (`app/src/test/kotlin/.../application/<feature>/<layer>`); shared test infrastructure stays in `workday.helpers`, `workday.config` and `workday.utils`
- The user-only test context is `community.flock.eco.workday.config.UserTestConfig`

### Isolated Domain per Slice
A slice keeps its business logic free of Spring and JPA in its `domain` package, the way `expense`, `person`, `client`, `project`, `laptop` and `logo` do:

- `<feature>/domain/`: the domain model (plain Kotlin), the form the service takes, `<Feature>PersistencePort` and `<Feature>Service` (a plain class)
- `<feature>/model/` holds the JPA entity, `<feature>/repository/` the Spring Data repository and `<Feature>PersistenceAdapter` (implements the port, owns the transaction), `<feature>/config/<Feature>Configuration` creates the domain service as a bean
- A `domain` package may only use the JDK, Kotlin and the `domain` packages `byterails.kts` allows. [byterails](https://github.com/flock-community/byterails) checks this on the compiled classes during the build
- byterails is a whitelist: a new slice has to be added to `<slices>` in `app/pom.xml`, and a new kind of package inside a slice to `byterails.kts`, or the build fails with `UNDECLARED`
- A domain object carries the entity's numeric id as `internalId`; an adapter that needs another slice's entity takes a reference with `entityManager.getReference`
- Slices that are not isolated yet (see the list in `readme.md`) still work on JPA entities; they get a person's entity from `PersonEntityFinder`

### Mapping: K-Mapper
Entity, domain and API types are mapped with [K-Mapper](https://github.com/flock-community/kmapper) (`mapper { }`), in `<Feature>Mapper.kt`: `toDomain()` / `toEntity()` between entity and domain, `produce()` / `consume()` between domain and API. The compiler plugin is tied to the Kotlin version: K-Mapper 0.0.18 needs Kotlin 2.4.21, so upgrade the two together.

Two things 0.0.18 does not do; the compiler reports both as "Missing mapping":

- **Properties the source inherits from a superclass** (an entity's `code` from `AbstractCodeEntity`, `created` from `UserAccount`) are not seen. Map them by hand: `code = it.code`
- **Generic target classes** (`CostExpense<T>`) cannot be mapped into. Write those constructors out

Map a nested object by hand when the generic mapping is not what you want, for example `user = it.user?.toDomain()` to go through `UserMapper`.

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

### Database Migrations
- Liquibase changelogs in `app/src/main/database/`
- When entities change: `cd app && ../mvnw clean compile liquibase:update liquibase:diff`
- User-related migrations are the `flock-eco-feature-user-*.yaml` files in `app/src/main/database/` (vendored, don't modify; they must stay at the classpath root because Liquibase records their path)

## Finding Things

### Backend Code
- Everything for a feature: `app/src/main/kotlin/community/flock/eco/workday/application/<feature>/` (e.g., `assignment/`, `expense/`, `person/`), split in `controller/`, `service/`, `repository/`, `model/`, ...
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