@spec:McpServer("flock-workday", version: "1.0.0", instructions: "
  Flock Workday: people, contracts, assignments, clients, projects, work days, leave days, sick days,
  unassigned days, events, expenses, CVs, jobs, laptops, todos and reports. There is a tool for every endpoint of its API.

  - The tools act as the signed-in user and are limited to what that user may see and do. HTTP 403 means
    the user lacks the authority; do not try to work around it.
  - Start with GetPersonMe for the person of the user. A personId is the uuid of a person.
    GetWorkDayAll and GetLeaveDayAll need one, and GetCvClientExperiences needs a client.
  - Most items are identified by their code (or uuid or id), not by the numeric id.
  - Lists are paged: page starts at 0, and size is 20 when left out. The total is given with the list.
    Sort with a field and a direction, such as \"from,desc\".
  - Dates are ISO 8601 (2024-12-31). In days, hours are given per day from `from` up to and including `to`.
  - A PUT replaces the whole item: get it first, and send back every field that should stay.
  - GetAuditAll tells who changed what, newest first; GetAuditById gives the full item before and after.
")

@McpIgnore
endpoint GetTaskReminder GET /tasks/reminder -> {
  200 -> Unit
}
@McpIgnore
endpoint GetLoginType GET /login/type -> {
  200 -> LoginType
}
@McpIgnore
endpoint LoginStatus GET /login/status -> {
  200 -> LoginStatusResponse
}
@McpIgnore
endpoint Bootstrap GET /bootstrap -> {
  200 -> BootstrapResponse
}
endpoint GetCalendar GET /api/ext/calendar/calendar.ics ? {token: String} -> {
  200 -> String
}

type LoginType {
  `type`: String?
}
type LoginStatusResponse {
  authorities: String[]?,
  loggedIn: Boolean?
}
type BootstrapResponse {
  authorities: String[]?,
  userId: String?,
  personId: String?,
  loggedIn: Boolean?
}
type Pageable {
  page: Integer32,
  size: Integer32,
  sort: String[]?
}
type UUID = String(/^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/g)
