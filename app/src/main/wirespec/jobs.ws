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

type JobForm {
  title: JobTitle,
  description: JobDescription,
  startDate: IsoDate?,
  endDate: IsoDate?,
  rate: Number?,
  clientCode: String?,
  reference: JobReference?,
  deadline: IsoDate?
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
  deadline: String?
}
