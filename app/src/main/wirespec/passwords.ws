endpoint GetPasswordAll GET /api/passwords ? {...SortedPaging, search: String?} -> {
  200 -> PasswordEntry[] # { ...TotalCount }
}
endpoint GetPasswordByCode GET /api/passwords/{code: String} -> {
  200 -> PasswordEntry
  404 -> Error
}
// The password and the notes of one entry. This is the only way to a password; no endpoint gives passwords in a list
endpoint GetPasswordSecret GET /api/passwords/{code: String}/secret -> {
  200 -> PasswordSecret
  404 -> Error
  503 -> Error
}
// The one-time password for two-factor authentication that is valid right now
endpoint GetPasswordOtp GET /api/passwords/{code: String}/otp -> {
  200 -> PasswordOtp
  404 -> Error
  503 -> Error
}
// Who created, changed, opened or deleted an entry, newest first
endpoint GetPasswordAudit GET /api/passwords/{code: String}/audit -> {
  200 -> PasswordAuditEvent[]
  404 -> Error
}
endpoint PostPassword POST PasswordEntryForm /api/passwords -> {
  200 -> PasswordEntry
  400 -> Error
  503 -> Error
}
endpoint PutPassword PUT PasswordEntryForm /api/passwords/{code: String} -> {
  200 -> PasswordEntry
  400 -> Error
  403 -> Error
  404 -> Error
  503 -> Error
}
endpoint DeletePassword DELETE /api/passwords/{code: String} -> {
  204 -> Unit
  403 -> Error
  404 -> Error
}

type PasswordEntryName = String(/^(?!\s*$).{1,255}$/g)

// otp is the set-up key of two-factor authentication (base32 key or otpauth address); on a PUT, leaving it out keeps the one-time passwords and removeOtp takes them off. agents are the keys of the agents that may log in with the entry (GET /api/agents); leaving it out keeps them, only the owner may change them
type PasswordEntryForm {
  name: PasswordEntryName,
  url: String?,
  username: String?,
  password: String,
  otp: String?,
  removeOtp: Boolean?,
  notes: String?,
  shared: Boolean?,
  agents: String[]?
}
// An entry without its secrets. mine says the entry belongs to the user who asks, agents are the keys of the agents that may log in with it.
type PasswordEntry {
  id: Integer,
  code: String,
  name: String,
  url: String?,
  username: String?,
  hasOtp: Boolean,
  shared: Boolean,
  mine: Boolean,
  agents: String[],
  updatedAt: String
}
type PasswordSecret {
  password: String,
  notes: String?
}
type PasswordOtp {
  code: String,
  period: Integer32,
  remainingSeconds: Integer32
}
enum PasswordAuditAction {
  CREATED, UPDATED, VIEWED, OTP_VIEWED, DELETED, AGENT_USED
}
// user is the name of the user, when it still exists. agent is the key of the agent that used the entry, for the user who granted it
type PasswordAuditEvent {
  action: PasswordAuditAction,
  user: String?,
  userCode: String,
  agent: String?,
  at: String
}
