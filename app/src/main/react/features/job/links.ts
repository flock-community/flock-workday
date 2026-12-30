import {
  type Assignment,
  AssignmentClient,
} from '../../clients/AssignmentClient';
import { type Cv, CvClient } from '../../clients/CvClient';
import type { JobAssignment, JobCv } from '../../clients/JobClient';
import { DMY_DATE } from '../../clients/util/DateFormats';

/** Something a job can be linked to: its code, and how it is called in the list. */
export type JobLink = { code: string; label: string };

export const jobAssignmentLink = (it: JobAssignment): JobLink => ({
  code: it.code,
  label: [
    it.personName,
    it.clientName,
    it.role,
    `${it.from.format(DMY_DATE)} - ${it.to ? it.to.format(DMY_DATE) : 'now'}`,
  ]
    .filter(Boolean)
    .join(' | '),
});

export const jobCvLink = (it: JobCv): JobLink => ({
  code: it.code,
  label: `${it.personName} | ${it.name}`,
});

const toJobAssignment = (it: Assignment): JobAssignment => ({
  code: it.code,
  role: it.role ?? null,
  from: it.from,
  to: it.to,
  clientName: it.client.name,
  personName: it.person.fullName,
});

const toJobCv = (it: Cv): JobCv => ({
  code: it.code,
  name: it.name,
  personName: it.person?.fullName ?? '',
});

// Before any assignment ends, so none is left out
const LONG_AGO = '1900-01-01';

/** The assignments of everybody, the latest first. */
export const loadAssignmentLinks = (): Promise<JobLink[]> =>
  AssignmentClient.query({ to: LONG_AGO, sort: 'from,desc' }).then((list) =>
    list.map(toJobAssignment).map(jobAssignmentLink),
  );

/** The CVs the user may read, by person. */
export const loadCvLinks = (): Promise<JobLink[]> =>
  CvClient.findAllByPage({ page: 0, size: 1000, sort: 'name,asc' }).then(
    (res) =>
      res.list
        .map(toJobCv)
        .map(jobCvLink)
        .sort((a, b) => a.label.localeCompare(b.label)),
  );
