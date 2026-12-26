type InboxSyncResult {
  handled: Integer32
}

@McpIgnore
endpoint SyncInbox POST /tasks/inbox/sync # {`x-inbox-token`: String} -> {
  200 -> InboxSyncResult
  401 -> Unit
}
