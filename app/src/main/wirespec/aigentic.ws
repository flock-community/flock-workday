// The agents of the aigentic slice, which the owner of a password can grant it to (agents of PasswordEntryForm, by key)
endpoint GetAgents GET /api/agents -> {
  200 -> AigenticAgent[]
}

// usesLogins says the agent logs into websites with a login of the password manager
type AigenticAgent {
  key: String,
  name: String,
  description: String,
  usesLogins: Boolean
}
