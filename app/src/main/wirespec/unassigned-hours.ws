endpoint GetUnassignedHoursAll GET /api/unassigned-hours ? {personId: String?, ...SortedPaging} -> {
  200 -> UnassignedHours[] # { ...TotalCount }
}
endpoint GetUnassignedHoursByCode GET /api/unassigned-hours/{code: String} -> {
  200 -> UnassignedHours
}
endpoint PostUnassignedHours POST UnassignedHoursForm /api/unassigned-hours -> {
  200 -> UnassignedHours
}
endpoint PutUnassignedHours PUT UnassignedHoursForm /api/unassigned-hours/{code: String} -> {
  200 -> UnassignedHours
}
endpoint DeleteUnassignedHours DELETE /api/unassigned-hours/{code: String} -> {
  204 -> Unit
}

/**
  * Hours of a person that went to no assignment and are no leave, sickness or event either, such as the time between two jobs.
  * hours: the total from `from` up to and including `to`. days: the hours of each day of that period, which add up to hours.
  */
type UnassignedHoursForm {
  from: String,
  to: String,
  hours: Number,
  days: Number[]?,
  description: String?,
  personId: String
}
type UnassignedHours {
  id: Integer,
  code: String,
  personId: String,
  from: String,
  to: String,
  hours: Number,
  days: Number[]?,
  description: String?
}
