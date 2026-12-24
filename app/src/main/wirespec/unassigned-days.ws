endpoint GetUnassignedDayAll GET /api/unassigned-days ? {personId: String?, ...SortedPaging} -> {
  200 -> UnassignedDay[] # { ...TotalCount }
}
endpoint GetUnassignedDayByCode GET /api/unassigned-days/{code: String} -> {
  200 -> UnassignedDay
}
endpoint PostUnassignedDay POST UnassignedDayForm /api/unassigned-days -> {
  200 -> UnassignedDay
}
endpoint PutUnassignedDay PUT UnassignedDayForm /api/unassigned-days/{code: String} -> {
  200 -> UnassignedDay
}
endpoint DeleteUnassignedDay DELETE /api/unassigned-days/{code: String} -> {
  204 -> Unit
}

/**
  * Hours of a person that went to no assignment and are no leave, sickness or event either, such as the time between two jobs.
  * hours: the total from `from` up to and including `to`. days: the hours of each day of that period, which add up to hours.
  */
type UnassignedDayForm {
  from: String,
  to: String,
  hours: Number,
  days: Number[]?,
  description: String?,
  status: UnassignedDayStatus?,
  personId: String
}
enum UnassignedDayStatus {
  REQUESTED, APPROVED, REJECTED, DONE
}
type UnassignedDay {
  id: Integer,
  code: String,
  personId: String,
  from: String,
  to: String,
  hours: Number,
  days: Number[]?,
  description: String?,
  status: UnassignedDayStatus
}
