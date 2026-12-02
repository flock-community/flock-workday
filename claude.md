# CLAUDE.md

This file provides AI-specific guidance when working with the Flock Workday codebase. For comprehensive documentation, build commands, and setup instructions, see `readme.md`.

## Project Context

**Flock Workday** is a standalone workforce management application. Recently migrated from being a dependent sub-project of flock-eco to a fully independent Maven project.

**Key architectural decision**: All dependencies from flock-eco have been vendored into `app` for complete independence.

## Module Architecture

```
app/                    # The single Maven module
  src/main/kotlin/community/flock/eco/workday/application/
    <feature>/          # One package per feature (vertical slice): workday, cv, contract, ...
      controller/       # REST controllers (wirespec handlers)
      service/          # Spring services, mail services
      repository/       # Spring Data repositories and persistence adapters
      model/            # JPA entities, enums, value classes
      form/             # Input types of the services
      mapper/           # K-Mapper mappings (<Feature>Mapper.kt)
      config/           # Spring configuration and properties
      authority/        # Authority enum
    <feature>/          # A slice in the hexagonal layout (assignment, client, contract, document, expense, laptop, leaveday, logo, person, project, sickday, workday)
      domain/           # Isolated domain (no Spring, no JPA): model/, ports/, services/
      adapters/inbound/ # controllers/ and mappers/ (domain <-> API)
      adapters/outbound/# database/ (repository, persistence adapter, model/, mappers/), mail/
      config/           # <Feature>Configuration creates the domain service as a bean
      authority/        # Authority enum
    common/             # Shared by several slices, in the same layout: the shared kernel in domain/, shared adapter helpers in adapters/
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

### Hexagonal Layout per Slice
`aggregation`, `assignment`, `budget`, `calendar`, `common`, `contract`, `cv`, `document`, `email`, `event`, `expense`, `google`, `leaveday`, `sickday`, `workday`, `person`, `client`, `project`, `laptop`, `logo`, `todo` and `user` follow the `hexagonalSpring` layout of [byterails](https://github.com/flock-community/byterails), which checks it on the compiled classes during the build. A slice that moves to an isolated domain moves to this layout:

- `<feature>/domain/model/`: the domain model (plain Kotlin), the form the service takes, domain exceptions and events
- `<feature>/domain/ports/`: `<Feature>PersistencePort` and other ports; every class name ends with `Port`
- `<feature>/domain/services/`: `<Feature>Service`, a plain class; every class name ends with `Service`
- `<feature>/adapters/inbound/controllers/`: the controller. `<feature>/adapters/inbound/mappers/<Feature>ApiMapper.kt` maps between domain and API (in `calendar` it renders the feed as iCalendar). A listener to domain events is an inbound adapter too, such as `event/adapters/inbound/listeners/`
- `<feature>/adapters/outbound/database/`: the Spring Data repository and `<Feature>PersistenceAdapter` (implements the port, owns the transaction), with the JPA entity in `database/model/` and `<Feature>EntityMapper.kt` in `database/mappers/`. Other outbound adapters get their own package, such as `expense/adapters/outbound/mail/`, `document/adapters/outbound/storage/`, `email/adapters/outbound/mailjet/`, `google/adapters/outbound/google/` and the document adapters of `cv` (`adapters/outbound/pdf/`, `word/`, `images/`, `markdown/`)
- Mail: a slice writes its mails in `adapters/outbound/mail/` and sends them with the domain `EmailService` of `email`, which describes a mail as an `EmailMessage` with template variables in a map; only the Mailjet adapter of `email` knows Mailjet and JSON
- Spring Security stays out of the domain: in `user` the principals, the API key filter and the login methods are in `adapters/inbound/security/`, and password hashing is a port with an adapter in `adapters/outbound/security/`
- A domain service that stores several things as one unit of work asks for the transaction through a port: `CvService` runs those methods in `CvTransactionPort.inTransaction`, and the persistence adapters join it
- JSON in a column is written and read in the database adapter (`cv/adapters/outbound/database/mappers/CvSnapshotJson`); the domain holds the parsed type
- `<feature>/config/<Feature>Configuration` creates the domain service as a bean; `<feature>/authority/` holds the authority enum
- The three `domain` packages may only use the JDK, Kotlin, their own slice's domain and the shared kernel `byterails.kts` names: the domain model of `common` (and its `ApplicationEventPublisherPort` for a domain service) and the domain model of `user`, `person`, `client`, `project`, `assignment`, `contract`, `event`, `expense`, `leaveday`, `logo`, `sickday` and `workday`
- Dependencies point inwards: a controller may not use `adapters/outbound` or a port, an outbound adapter may not use a domain service or `adapters/inbound`
- byterails is a whitelist: a slice in the layout is listed in `<slices>` in `app/pom.xml`, every other feature and every extra kind of package in `byterails.kts`, or the build fails with `UNDECLARED`. A package the layout declares gets extra rules by declaring it again in `slice { }`
- In `slice { }` a name that starts with `application` means the application layer of the slice, so other features are named in full there
- A domain object carries the entity's numeric id as `internalId`; an adapter that needs another slice's entity takes a reference with `entityManager.getReference`
- A reporting slice reads the other slices through their ports, on domain models: `aggregation` loads a period with `AggregationDataService` and works its totals out in `domain/model`, with the working-day calendar of `common/domain/model` and the contract proration of `contract/domain/model` (`ContractPeriod`), which `budget` uses too. The figures are those of the calculations that once sat on the JPA entities, to the last digit; where that keeps something odd, the code says so
- There are no entity finders: a slice that needs something of another slice calls its domain service or its port, and gets domain models. The person report (`person/domain/services/PersonReportService`) reads contracts, work days, sick days, leave days and event attendances that way. What the adapters of several slices share is in `common` on the side that uses it: page and status mapping, the base entities, `Day` and the entity listener under `common/adapters/outbound/database/`, request paging, the approval check and the request-body advice under `common/adapters/inbound/`

### Mapping: K-Mapper
Entity, domain and API types are mapped with [K-Mapper](https://github.com/flock-community/kmapper) (`mapper { }`): `toDomain()` / `toEntity()` between entity and domain in `<Feature>EntityMapper.kt`, `produce()` / `consume()` between domain and API in `<Feature>ApiMapper.kt` (one `<Feature>Mapper.kt` in a slice that is not in the hexagonal layout). The compiler plugin is tied to the Kotlin version: K-Mapper 0.0.19 needs Kotlin 2.4.21, so upgrade the two together. On Maven Central that release is published as version `v0.0.19`, with the `v`.

One thing 0.0.19 does not do; the compiler reports it as "Missing mapping":

- **Generic target classes** (`CostExpense<T>`) cannot be mapped into. Write those constructors out

Map a nested object by hand when the generic mapping is not what you want, for example `user = it.user?.toDomain()` to go through `UserEntityMapper`.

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