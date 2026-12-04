type InboxSyncResult {
  handled: Integer32
}

endpoint SyncInbox POST /tasks/inbox/sync # {`x-inbox-token`: String} -> {
  200 -> InboxSyncResult
  401 -> Unit
}
