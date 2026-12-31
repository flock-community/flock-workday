import dayjs, { type Dayjs } from 'dayjs';
import InternalizingClient from '../utils/InternalizingClient';
import type { JobForm } from '../wirespec/model';
import type { Client } from './ClientClient';
import { ISO_8601_DATE } from './util/DateFormats';

// The type we receive from the backend
type JobRaw = {
  id: number;
  code: string;
  title: string;
  description: string;
  startDate: string | null;
  endDate: string | null;
  /** The lowest rate the job pays, if known; the same as rateMax for a fixed rate. */
  rateMin: number | null;
  /** The highest rate the job pays, if known. */
  rateMax: number | null;
  /** The client that asks for the job, if known. */
  client: Client | null;
  /** The reference number the client gives its request, such as SRQ177963, if known. */
  reference: string | null;
  /** The moment candidates have to be offered by (ISO 8601, with an offset), if known. */
  deadline: string | null;
  /** The moment the job was added (ISO 8601), unknown for the oldest jobs. */
  createdAt: string | null;
};

// The type we use in the frontend
export type Job = Omit<
  JobRaw,
  'startDate' | 'endDate' | 'deadline' | 'createdAt'
> & {
  startDate: Dayjs | null;
  endDate: Dayjs | null;
  deadline: Dayjs | null;
  createdAt: Dayjs | null;
};

// Request body is the generated wirespec contract; keep the alias for call sites.
export type JobRequest = JobForm;

const path = '/api/jobs';

export const JOB_PAGE_SIZE = 15;

const toDay = (value: string | null): Dayjs | null =>
  value ? dayjs(value, ISO_8601_DATE) : null;

const internalize = (raw: JobRaw): Job => ({
  ...raw,
  startDate: toDay(raw.startDate),
  endDate: toDay(raw.endDate),
  rateMin: raw.rateMin ?? null,
  rateMax: raw.rateMax ?? null,
  client: raw.client ?? null,
  reference: raw.reference ?? null,
  deadline: raw.deadline ? dayjs(raw.deadline) : null,
  createdAt: raw.createdAt ? dayjs(raw.createdAt) : null,
});

export const JobClient = InternalizingClient<JobRequest, JobRaw, Job>(
  path,
  internalize,
);
