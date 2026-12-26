# CLAUDE.md

This file provides AI-specific guidance when working with the Flock Workday codebase. For comprehensive documentation, build commands, and setup instructions, see `readme.md`.

## Project Context

**Flock Workday** is a standalone workforce management application. Recently migrated from being a dependent sub-project of flock-eco to a fully independent Maven project.

**Key architectural decision**: All dependencies from flock-eco have been vendored into `app` for complete independence.

## Module Architecture

```
app/                    # The single Maven module
  src/main/kotlin/community/flock/eco/workday/application/
    <feature>/          # One package per feature (vertical slice), every one in the same hexagonal layout
      domain/           # Isolated domain (no Spring, no JPA): model/, ports/, services/
      adapters/inbound/ # controllers/ and mappers/ (domain <-> API); listeners/, security/
      adapters/outbound/# database/ (repository, persistence adapter, model/, mappers/); mail/, storage/, ...
      config/           # <Feature>Configuration creates the domain service as a bean
      authority/        # Authority enum
    common/             # A slice like the others, for what several slices share: the shared kernel in domain/, shared adapter helpers in adapters/
    config/             # Spring, security and wirespec configuration of the application
    migrations/         # Liquibase custom changes (class names are recorded by Liquibase, do not move)
```

**Important**: the backend is organised in vertical slices. Everything for a feature lives under that feature's package, in the one layout above and nothing beside it. A slice only has the packages it needs.

## Key Conventions & Patterns

### Package Structure
- `community.flock.eco.workday.application.<feature>.<layer>` - New features get their own slice; code for an existing feature goes in that feature's slice
- `application.common` is only for code that several slices share. Do not put business logic of a single feature there. A helper for adapters goes on the side that uses it (`common/adapters/inbound` or `common/adapters/outbound`), so that a controller never needs the database side
- Tests live in the same package as the code they test (`app/src/test/kotlin/.../application/<feature>/<layer>`); shared test infrastructure stays in `workday.helpers`, `workday.config` and `workday.utils`
- The user-only test context is `community.flock.eco.workday.config.UserTestConfig`

### Hexagonal Layout per Slice
Every slice (all 28 packages under `application` except `config` and `migrations`) follows the `hexagonalSpring` layout of [byterails](https://github.com/flock-community/byterails), which checks it on the compiled classes during the build:

- `<feature>/domain/model/`: the domain model (plain Kotlin), the form the service takes, domain exceptions and events
- `<feature>/domain/ports/`: `<Feature>PersistencePort` and other ports; every class name ends with `Port`
- `<feature>/domain/services/`: `<Feature>Service`, a plain class; every class name ends with `Service`
- `<feature>/adapters/inbound/controllers/`: the controller. `<feature>/adapters/inbound/mappers/<Feature>ApiMapper.kt` maps between domain and API (in `calendar` it renders the feed as iCalendar). A listener to domain events is an inbound adapter too, such as `event/adapters/inbound/listeners/`
- `<feature>/adapters/outbound/database/`: the Spring Data repository and `<Feature>PersistenceAdapter` (implements the port, owns the transaction), with the JPA entity in `database/model/` and `<Feature>EntityMapper.kt` in `database/mappers/`. Other outbound adapters get their own package, such as `expense/adapters/outbound/mail/`, `document/adapters/outbound/storage/`, `email/adapters/outbound/mailjet/`, `google/adapters/outbound/google/` and the document adapters of `cv` (`adapters/outbound/pdf/`, `word/`, `images/`, `markdown/`)
- Mail: a slice writes its mails in `adapters/outbound/mail/` and sends them with the domain `EmailService` of `email`, which describes a mail as an `EmailMessage` with template variables in a map; only the Mailjet adapter of `email` knows Mailjet and JSON
- Spring Security stays out of the domain: in `user` the principals, the API key filter and the login methods are in `adapters/inbound/security/`, and password hashing is a port with an adapter in `adapters/outbound/security/`
- A domain service that stores several things as one unit of work asks for the transaction through a port: `CvService` runs those methods in `CvTransactionPort.inTransaction`, and the persistence adapters join it
- JSON in a column is written and read in the database adapter (`cv/adapters/outbound/database/mappers/CvSnapshotJson`); the domain holds the parsed type
- Secrets: the `password` slice (the password manager) holds its secrets in the domain only as `EncryptedValue`; `PasswordCipherPort` encrypts and opens them, with AES-256-GCM in `password/adapters/outbound/crypto/` and the key in `flock.eco.workday.password.encryption-key`. A password is only given for one entry per call (`PasswordService.reveal`, `GET /api/passwords/{code}/secret`): never add secrets to a list or to `PasswordEntry` in the API. Creating, changing, opening and deleting an entry goes into the audit trail (`PasswordAuditPort`) in the same unit of work
- Audit trail: every change goes into the table `audit_log` through the `audit` slice, and nothing gets there by itself. Each slice has a port of its own (`domain/ports/AuditPort`), implemented by `adapters/outbound/audit/<Feature>AuditAdapter` with `AuditService.record(type, id, old, new)`. A domain service that creates, updates or deletes does so within `TransactionPort.inTransaction { }`: read the old state with `find…ForUpdate` (which locks the row), save, and call `audit.record(old = …, new = …)`; without an old state it is created, without a new one deleted. Mails and events go out after the unit of work. The line holds the full domain object as JSON, before (`old_item`) and after (`new_item`) the change, plus what became different, so an entity mapper hands the domain a copy of a collection (`toSet()`, `toList()`), never the one of the entity. A property that gives access (the hash of a password, a key) gets `@AuditSecret`: only that it changed is stored. The key of an item is its internal id. The route (`AuditRoute`: website, MCP, API key, access token, system) comes from the request: a new way to log in that is not a session of the website implements `ApiLogin`; what comes in at `/mcp` is of the MCP server. Logging in has a line too (`UserLoginService`, action `LOGGED_IN`): every login on the website, and for a program, which logs in with every request, the first of the day per user, route and client. The table can only be added to: a trigger in PostgreSQL refuses the rest (changelog 051). It is read with `AuditAuthority.READ`, on the page Changes (`features/audit/`) and with `GET /api/audit`. An item is called there by its name, title or role (`AuditContentAdapter.describe`); a new `type` also goes in `ITEM_TYPES` of `features/audit/format.ts`, to filter on
- `AuditGuard` fails every integration test whose request stores something without a line in the audit trail. A new entity goes in its `AUDITED`, or with the reason in `EXCEPTIONS`
- `<feature>/config/<Feature>Configuration` creates the domain service as a bean; `<feature>/authority/` holds the authority enum
- The three `domain` packages may only use the JDK, Kotlin, their own slice's domain and the shared kernel: the domain model of `common` (and its `ApplicationEventPublisherPort` for a domain service). A domain never calls another slice itself: what it needs of another slice it asks through a port of its own in `domain/ports/`, named after that slice and holding only the methods it uses (`contract/domain/ports/PersonPort`). An outbound adapter in a package named after the other slice implements the port with that slice's domain service (`contract/adapters/outbound/person/ContractPersonAdapter`, a `@Component` named `<Feature><OtherSlice>Adapter` so the bean names stay unique), and the `config` passes the adapter to the service. When the other slice's service has no method for it yet, add one there that asks its own port. A domain never uses the domain models of another slice either, not in its models, ports or services: it has models of its own holding only what it uses, named after the slice (`ContractPerson`, `WorkDayAssignment`, `EventLeaveDay`, `BudgetContract`), and the outbound adapter translates the other slice's model into them (`contract/adapters/outbound/person/ContractPersonMapper`). A slice that renders what it got of another slice renders it from its own model, with its own API mapper, not with the API mapper of the other slice. What two slices compute the same way goes into the shared kernel (`common/domain/model`: `ContractPeriod`, `hoursPerDay`), not into one of them
- Dependencies point inwards: a controller may not use `adapters/outbound` or a port, an outbound adapter may not use a domain service or `adapters/inbound`
- byterails is a whitelist: a slice is listed in `<slices>` in `app/pom.xml`, every extra kind of package and every library a package needs on top of the layout in `byterails.dsl`, or the build fails with `UNDECLARED`. A package the layout declares gets extra rules by declaring it again in `slice { }`
- The packages that are not a slice (`api`, `application`, `application.config` with its `cloud` and `properties`, `application.migrations` and the develop-only `application.mocks`) are whitelisted too, without `allowAnything()`: each names, as literal package names, the libraries and the layers of other slices it uses, so a new import there needs a line in `byterails.dsl`. The mocks may use the whole application, but no more libraries than that. The rules use no helpers, loops or variables
- Slices talk to each other only through what a slice exports: its `domain.services`, its `domain.model` and its `authority` (`exported(...)` in `byterails.dsl`), plus `common`, the shared kernel, and `application.config.properties`. Everything else of another slice is off limits, with no exceptions: `byterails.dsl` lists none. A slice never uses the persistence port or adapter of another slice, not even in its `config`, and its domain never uses the domain service of another slice: only its outbound adapters do
- Names in `byterails.dsl` are relative to the base package `community.flock.eco.workday` (`application.person.domain.model.Person`), except in `slice { }`: there a name that starts with a package of the layout, such as `domain`, `authority` or `application` (the application layer), means that package of the same slice, so what is under `community.flock.eco.workday.application` (`common`, `config.properties`) is named in full
- A domain object carries the entity's numeric id as `internalId`. An entity has JPA relations only to entities of its own slice (an adapter that needs one takes a reference with `entityManager.getReference`); it refers to a row of another slice by its id in a plain column (`personId`, `assignmentId`, `clientId`, `projectId`, `userId`), over the same foreign key in the database. Its persistence adapter loads those through the slice's own outbound port, in one batch per page or list (`findAllByInternalIds`), and hands them to the entity mapper (`toDomain(person)`). A sort on a property of another slice (`person.firstname`, which the overviews use) can't be done by the database then, so the adapter sorts and pages in memory (`common/adapters/outbound/database/CrossSliceSort.kt`). Behaviour the database gives through its foreign keys, such as a CV going with its person, stays in the Liquibase changelog. The tests run on H2 with the schema Hibernate builds, which makes no foreign key for an id column, so `app/src/test/resources/cross-slice-foreign-keys.sql` adds those of the changelogs; a new reference to another slice gets its key there too
- A reporting slice reads the other slices through ports of its own, on domain models: `aggregation` loads a period with `AggregationDataService` and works its totals out in `domain/model`, on models of its own for the contracts, assignments and days it reads (`aggregation/domain/model/ReportSources.kt`), with the working-day calendar and the proration of yearly budgets (`ContractPeriod`) of `common/domain/model`, which `budget` uses too. The figures are those of the calculations that once sat on the JPA entities, to the last digit; where that keeps something odd, the code says so
- A slice that needs something of another slice asks a port of its own, and gets models of its own; its outbound adapter calls the domain service of the other slice. The person report (`person/domain/services/PersonReportService`) reads contracts, work days, sick days, leave days and event attendances that way, as `ReportContract`, `ReportWorkDay` and so on. What the adapters of several slices share is in `common` on the side that uses it: page and status mapping, the base entities, `Day` and the entity listener under `common/adapters/outbound/database/`, request paging, the approval check and the request-body advice under `common/adapters/inbound/`

### Mapping: K-Mapper
Entity, domain and API types are mapped with [K-Mapper](https://github.com/flock-community/kmapper) (`mapper { }`): `toDomain()` / `toEntity()` between entity and domain in `<Feature>EntityMapper.kt`, `produce()` / `consume()` between domain and API in `<Feature>ApiMapper.kt`. The compiler plugin is tied to the Kotlin version: K-Mapper 0.0.19 needs Kotlin 2.4.21, so upgrade the two together. On Maven Central that release is published as version `v0.0.19`, with the `v`.

One thing 0.0.19 does not do; the compiler reports it as "Missing mapping":

- **Generic target classes** (`CostExpense<T>`) cannot be mapped into. Write those constructors out

Map a nested object by hand when the generic mapping is not what you want, for example `user = it.user?.toDomain()` to go through `UserEntityMapper`.

### API Pattern: Wirespec
- Contract definitions: `app/src/main/wirespec/*.ws`
- After modifying `.ws` files, run: `npm run generate` (TypeScript) and rebuild (Kotlin auto-generates)
- Wirespec ensures type safety between frontend and backend
- The contracts are also what the MCP server (`mcp` slice, `/mcp`) has its tools from: wirespec generates one per endpoint (`McpTools`), and calls the controller that implements its `Handler`, in the application itself (`McpHandlers`, wrapped by `HandlerTransportation`). An endpoint on a plain Spring mapping (binary, multipart) belongs in the contract too, with a `<Feature>Tools` component in `adapters/inbound/mcp` of its slice that implements the `Handler` for the tool; without it the application does not start. `@McpIgnore` leaves an endpoint out, which is a must for what opens a secret. The name and the instructions of the server are in `misc.ws`; a comment above an endpoint is the description of its tool
- Wirespec takes one comment line before a definition, not more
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