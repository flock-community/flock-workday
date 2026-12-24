import dayjs, { type Dayjs } from 'dayjs';
import InternalizingClient from '../utils/InternalizingClient';
import type {
  UnassignedDayForm,
  UnassignedDay as UnassignedDayRaw,
  UnassignedDayStatus,
} from '../wirespec/model';
import { ISO_8601_DATE } from './util/DateFormats';

export type UnassignedDay = Omit<UnassignedDayRaw, 'from' | 'to'> & {
  from: Dayjs;
  to: Dayjs;
};

const internalize = (it: UnassignedDayRaw): UnassignedDay => ({
  ...it,
  from: dayjs(it.from),
  to: dayjs(it.to),
});

const resourceClient = InternalizingClient<
  UnassignedDayForm,
  UnassignedDayRaw,
  UnassignedDay
>('/api/unassigned-days', internalize);

export const UNASSIGNED_DAY_PAGE_SIZE = 15;

const findAllByPersonId = (personId: string, page: number) =>
  resourceClient.queryByPage(
    { page, size: UNASSIGNED_DAY_PAGE_SIZE, sort: 'from,desc' },
    { personId },
  );

/** Changes only the status, such as to approve them. */
const putStatus = (it: UnassignedDay, status: UnassignedDayStatus) =>
  resourceClient.put(it.code, {
    from: it.from.format(ISO_8601_DATE),
    to: it.to.format(ISO_8601_DATE),
    hours: it.hours,
    days: it.days,
    description: it.description,
    status,
    personId: it.personId,
  });

export const UnassignedDayClient = {
  ...resourceClient,
  findAllByPersonId,
  putStatus,
};
