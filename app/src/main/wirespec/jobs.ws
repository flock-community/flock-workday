endpoint GetJobAll GET /api/jobs ? {...SortedPaging} -> {
  200 -> Job[] # { ...TotalCount }
}
endpoint GetJobByCode GET /api/jobs/{code: String} -> {
  200 -> Job
  404 -> Error
}
endpoint PostJob POST JobForm /api/jobs -> {
  200 -> Job
  400 -> Error
}
endpoint PutJob PUT JobForm /api/jobs/{code: String} -> {
  200 -> Job
  400 -> Error
  404 -> Error
}
endpoint DeleteJob DELETE /api/jobs/{code: String} -> {
  204 -> Unit
}

type JobTitle = String(/^(?!\s*$).{1,255}$/g)
type JobDescription = String(/^(?!\s*$)[\s\S]{1,32768}$/g)
type JobReference = String(/^(?!\s*$).{1,255}$/g)
type IsoDateTime = String(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d{1,9})?)?(Z|[+-]\d{2}:\d{2})$/g)

type JobForm {
  title: JobTitle,
  description: JobDescription,
  startDate: IsoDate?,
  endDate: IsoDate?,
  rate: Number?,
  clientCode: String?,
  reference: JobReference?,
  deadline: IsoDateTime?,
  assignmentCode: String?,
  cvCode: String?
}
type Job {
  id: Integer?,
  code: String?,
  title: String?,
  description: String?,
  startDate: String?,
  endDate: String?,
  rate: Number?,
  client: Client?,
  reference: String?,
  deadline: String?,
  assignment: JobAssignment?,
  cv: JobCv?
}
type JobAssignment {
  code: String,
  role: String?,
  from: String,
  to: String?,
  clientName: String,
  personName: String
}
type JobCv {
  code: String,
  name: String,
  personName: String
}
