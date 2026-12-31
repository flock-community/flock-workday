import dayjs from 'dayjs';
import type { Job } from '../../clients/JobClient';
import { JOB_FORM_SCHEMA, toJobFormValues, toJobRequest } from './schema';

const errorsOf = async (values: Record<string, unknown>) => {
  try {
    await JOB_FORM_SCHEMA.validate(values, { abortEarly: false });
    return [];
  } catch (error) {
    return error.inner.map((inner) => inner.path);
  }
};

const valid = {
  title: 'Kotlin developer',
  description: 'Build a backend',
  startDate: null,
  endDate: null,
  rateMin: null,
  rateMax: null,
  clientCode: null,
  reference: '',
  deadline: null,
};

describe('JOB_FORM_SCHEMA', () => {
  it('defaults to an empty job without dates or rate', () => {
    expect(JOB_FORM_SCHEMA.getDefault()).toEqual({
      title: '',
      description: '',
      startDate: null,
      endDate: null,
      rateMin: null,
      rateMax: null,
      clientCode: null,
      reference: '',
      deadline: null,
    });
  });

  it('requires a title and a description, whitespace counts as missing', async () => {
    await expect(
      errorsOf({ ...valid, title: '  ', description: '\n' }),
    ).resolves.toEqual(expect.arrayContaining(['title', 'description']));
  });

  it('accepts a job with only a title and a description', async () => {
    await expect(errorsOf(valid)).resolves.toEqual([]);
  });

  it('treats an empty rate field as no rate', () => {
    expect(JOB_FORM_SCHEMA.cast({ ...valid, rateMin: '' }).rateMin).toBeNull();
  });

  it('accepts no reference, but not one of more than 255 characters', async () => {
    await expect(errorsOf({ ...valid, reference: '' })).resolves.toEqual([]);
    await expect(
      errorsOf({ ...valid, reference: 'x'.repeat(256) }),
    ).resolves.toEqual(['reference']);
  });

  it('has no deadline by default, and rejects one that is not a valid moment', async () => {
    await expect(
      errorsOf({ ...valid, deadline: dayjs('not a date') }),
    ).resolves.toEqual(['deadline']);
    await expect(
      errorsOf({ ...valid, deadline: dayjs('2027-01-15T14:30:00Z') }),
    ).resolves.toEqual([]);
  });

  it('rejects a negative rate', async () => {
    await expect(errorsOf({ ...valid, rateMin: -1 })).resolves.toEqual([
      'rateMin',
    ]);
    await expect(errorsOf({ ...valid, rateMax: -1 })).resolves.toEqual([
      'rateMax',
    ]);
  });

  it('rejects a maximum rate below the minimum, and needs neither', async () => {
    await expect(
      errorsOf({ ...valid, rateMin: 95, rateMax: 90 }),
    ).resolves.toEqual(['rateMax']);
    await expect(
      errorsOf({ ...valid, rateMin: 95, rateMax: 95 }),
    ).resolves.toEqual([]);
    await expect(errorsOf({ ...valid, rateMax: 95 })).resolves.toEqual([]);
    await expect(errorsOf({ ...valid, rateMin: 95 })).resolves.toEqual([]);
  });

  it('rejects an end date before the start date', async () => {
    await expect(
      errorsOf({
        ...valid,
        startDate: dayjs('2027-02-01'),
        endDate: dayjs('2027-01-31'),
      }),
    ).resolves.toEqual(['endDate']);
    await expect(
      errorsOf({
        ...valid,
        startDate: dayjs('2027-02-01'),
        endDate: dayjs('2027-02-01'),
      }),
    ).resolves.toEqual([]);
  });
});

describe('toJobRequest', () => {
  it('trims the text and formats the dates, leaving out what is unknown', () => {
    expect(
      toJobRequest({
        title: ' Architect ',
        description: ' Cloud ',
        startDate: dayjs('2027-03-01'),
        endDate: null,
        rateMin: 85,
        rateMax: 95.5,
        clientCode: null,
        reference: '  ',
        deadline: null,
      }),
    ).toEqual({
      title: 'Architect',
      description: 'Cloud',
      startDate: '2027-03-01',
      endDate: undefined,
      rateMin: 85,
      rateMax: 95.5,
      clientCode: undefined,
      reference: undefined,
      deadline: undefined,
    });
  });

  it('round-trips a job through the form values', () => {
    const job: Job = {
      id: 1,
      code: 'abc',
      title: 'Architect',
      description: 'Cloud',
      startDate: dayjs('2027-03-01'),
      endDate: dayjs('2027-12-31'),
      rateMin: 90,
      rateMax: 100,
      client: { id: 7, code: 'acme', name: 'Acme' },
      reference: 'SRQ177963',
      deadline: dayjs('2027-02-15T11:00:00Z'),
      createdAt: dayjs('2026-12-31T08:30:00Z'),
    };
    expect(toJobRequest(toJobFormValues(job))).toEqual({
      title: 'Architect',
      description: 'Cloud',
      startDate: '2027-03-01',
      endDate: '2027-12-31',
      rateMin: 90,
      rateMax: 100,
      clientCode: 'acme',
      reference: 'SRQ177963',
      deadline: '2027-02-15T11:00:00.000Z',
    });
  });
});
