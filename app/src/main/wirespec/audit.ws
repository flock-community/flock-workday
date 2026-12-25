// The audit trail, newest first. userCode is who did it, itemType the kind of item (CONTRACT also finds CONTRACT_INTERNAL), from and to are days (2026-12-31, both included)
endpoint GetAuditAll GET /api/audit ? {...Paging, userCode: String?, itemType: String?, itemId: String?, personId: String?, from: String?, to: String?, action: String?, route: String?} -> {
  200 -> AuditLine[] # { ...TotalCount }
  400 -> Error
}
// The users that are in the audit trail, to filter on
endpoint GetAuditUsers GET /api/audit/users -> {
  200 -> AuditUser[]
}
// One line with the full item before and after, and what the change did to it
endpoint GetAuditById GET /api/audit/{id: Integer} -> {
  200 -> AuditLineDetails
  404 -> Error
}

enum AuditAction {
  CREATED, UPDATED, DELETED, LOGGED_IN
}
// UNKNOWN is from before the routes were told apart
enum AuditRoute {
  WEBSITE, MCP, API_KEY, ACCESS_TOKEN, SYSTEM, UNKNOWN
}
// The name is the one the user had at that moment
type AuditUser {
  code: String,
  name: String?
}
// user is empty for what the system did itself. itemName and personName are how the item and its person were called, changedFields the paths of the fields that differ
type AuditLine {
  id: Integer,
  occurredAt: String,
  user: AuditUser?,
  route: AuditRoute,
  clientId: String?,
  action: AuditAction,
  itemType: String,
  itemId: String,
  itemCode: String?,
  itemName: String?,
  personId: String?,
  personName: String?,
  changedFields: String[]
}
// oldItem and newItem are the full item as JSON, before and after the change: oldItem is empty when it was created, newItem when it was deleted. requestId is the same for all that one request changed
type AuditLineDetails {
  line: AuditLine,
  oldItem: String?,
  newItem: String?,
  changes: AuditChange[],
  requestId: String
}
// old and new are JSON values, and empty when the field was not there
type AuditChange {
  path: String,
  old: String?,
  new: String?
}
