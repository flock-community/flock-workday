import dayjs, { type Dayjs } from 'dayjs';
import { mixed, number, object, string } from 'yup';
import type { Job, JobRequest } from '../../clients/JobClient';
import { ISO_8601_DATE } from '../../clients/util/DateFormats';
import { validateIsoDate } from '../../wirespec/model/IsoDate';
import { validateIsoDateTime } from '../../wirespec/model/IsoDateTime';
import { validateJobDescription } from '../../wirespec/model/JobDescription';
import { validateJobReference } from '../../wirespec/model/JobReference';
import { validateJobTitle } from '../../wirespec/model/JobTitle';

export type JobFormValues = {
  title: string;
  description: string;
  /** The day the job starts; null when not known yet. */
  startDate: Dayjs | null;
  /** The day the job ends; null when not known yet. */
  endDate: Dayjs | null;
  /** The lowest rate the job pays; null when not known yet. */
  rateMin: number | null;
  /** The highest rate the job pays; null when not known yet. */
  rateMax: number | null;
  /** Code of the client that asks for the job; null when not known yet. */
  clientCode: string | null;
  /** The reference number the client gives its request, such as SRQ177963; empty when there is none. */
  reference: string;
  /** The moment candidates have to be offered by; null when there is none. */
  deadline: Dayjs | null;
};

const validDay = (value: unknown) =>
  value == null ||
  (dayjs.isDayjs(value) &&
    value.isValid() &&
    validateIsoDate(value.format(ISO_8601_DATE)));

/** An optional amount; an empty field is no rate. */
const rateField = (label: string) =>
  number()
    .transform((value, original) =>
      original === '' || original == null || Number.isNaN(value) ? null : value,
    )
    .typeError(`${label} must be a number`)
    .nullable()
    .default(null)
    .min(0, `${label} may not be negative`);

/**
 * Mirrors the wirespec contract (jobs.ws): `required` gives the friendly message
 * for an empty field, the generated `validate*` guards apply the contract's patterns.
 */
export const JOB_FORM_SCHEMA = object({
  title: string()
    .trim()
    .required('Title is required')
    .default('')
    .test('contract', 'Title may be at most 255 characters', (value) =>
      validateJobTitle(value),
    ),
  description: string()
    .trim()
    .required('Description is required')
    .default('')
    .test('contract', 'Description is too long', (value) =>
      validateJobDescription(value),
    ),
  startDate: mixed<Dayjs>()
    .nullable()
    .default(null)
    .test('contract', 'Start date must be a valid date', validDay),
  endDate: mixed<Dayjs>()
    .nullable()
    .default(null)
    .test('contract', 'End date must be a valid date', validDay)
    .test(
      'after-start',
      'End date may not be before the start date',
      (value, context) => {
        const start = context.parent.startDate;
        return !(
          dayjs.isDayjs(value) &&
          dayjs.isDayjs(start) &&
          value.isBefore(start, 'day')
        );
      },
    ),
  rateMin: rateField('Minimum rate'),
  rateMax: rateField('Maximum rate').test(
    'above-minimum',
    'Maximum rate may not be lower than the minimum rate',
    (value, context) => {
      const min = context.parent.rateMin;
      return value == null || min == null || value >= min;
    },
  ),
  clientCode: string().nullable().default(null),
  reference: string()
    .trim()
    .default('')
    .test(
      'contract',
      'Reference may be at most 255 characters',
      (value) => !value || validateJobReference(value),
    ),
  deadline: mixed<Dayjs>()
    .nullable()
    .default(null)
    .test(
      'contract',
      'Deadline must be a valid date and time',
      (value) =>
        value == null ||
        (dayjs.isDayjs(value) &&
          value.isValid() &&
          validateIsoDateTime(value.toISOString())),
    ),
});

export const toJobFormValues = (job: Job): JobFormValues => ({
  title: job.title,
  description: job.description,
  startDate: job.startDate ?? null,
  endDate: job.endDate ?? null,
  rateMin: job.rateMin ?? null,
  rateMax: job.rateMax ?? null,
  clientCode: job.client?.code ?? null,
  reference: job.reference ?? '',
  deadline: job.deadline ?? null,
});

export const toJobRequest = (values: JobFormValues): JobRequest => ({
  title: values.title.trim(),
  description: values.description.trim(),
  startDate: values.startDate
    ? values.startDate.format(ISO_8601_DATE)
    : undefined,
  endDate: values.endDate ? values.endDate.format(ISO_8601_DATE) : undefined,
  rateMin: values.rateMin ?? undefined,
  rateMax: values.rateMax ?? undefined,
  clientCode: values.clientCode || undefined,
  reference: values.reference?.trim() || undefined,
  deadline: values.deadline ? values.deadline.toISOString() : undefined,
});
