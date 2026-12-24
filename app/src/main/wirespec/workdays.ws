endpoint GetWorkDayAll GET /api/workdays ? {personId: String?, ...SortedPaging} -> {
  200 -> WorkDay[] # { ...TotalCount }
}
endpoint GetWorkDayByCode GET /api/workdays/{code: String} -> {
  200 -> WorkDay
}
endpoint PostWorkDay POST WorkDayForm /api/workdays -> {
  200 -> WorkDay
}
endpoint PutWorkDay PUT WorkDayForm /api/workdays/{code: String} -> {
  200 -> WorkDay
}
endpoint DeleteWorkDay DELETE /api/workdays/{code: String} -> {
  204 -> Unit
}
// The sheets and the export are served by plain Spring mappings: no multipart or binary in wirespec
endpoint GetWorkDaySheet GET /api/workdays/sheets/{file: String}/{name: String} -> {
  200 -> Bytes
}
endpoint PostWorkDaySheet POST PostFilesRequestBody /api/workdays/sheets -> {
  200 -> String
}
endpoint ExportWorkDay POST /export/workday/{code: String} -> {
  200 -> WorkDayExport
}

type WorkDayExport {
  link: String
}

type WorkDayForm {
  from: String?,
  to: String?,
  hours: Number?,
  days: Number[]?,
  status: WorkDayFormStatus?,
  assignmentCode: String?,
  sheets: WorkDaySheetForm[]?
}
enum WorkDayFormStatus {
  REQUESTED, APPROVED, REJECTED, DONE
}
type WorkDaySheetForm {
  name: String?,
  file: String?
}
type WorkDay {
  id: Integer?,
  code: String?,
  from: String?,
  to: String?,
  hours: Number?,
  days: Number[]?,
  assignment: Assignment?,
  status: WorkDayStatus?,
  sheets: WorkDaySheet[]?,
  `type`: String
}
enum WorkDayStatus {
  REQUESTED, APPROVED, REJECTED, DONE
}
type WorkDaySheet {
  name: String?,
  file: String?
}
