import dayjs, { type Dayjs } from 'dayjs';
import InternalizingClient from '../utils/InternalizingClient';
import type {
  UnassignedHoursForm,
  UnassignedHours as UnassignedHoursRaw,
} from '../wirespec/model';

export type UnassignedHours = Omit<UnassignedHoursRaw, 'from' | 'to'> & {
  from: Dayjs;
  to: Dayjs;
};

const internalize = (it: UnassignedHoursRaw): UnassignedHours => ({
  ...it,
  from: dayjs(it.from),
  to: dayjs(it.to),
});

const resourceClient = InternalizingClient<
  UnassignedHoursForm,
  UnassignedHoursRaw,
  UnassignedHours
>('/api/unassigned-hours', internalize);

export const UNASSIGNED_HOURS_PAGE_SIZE = 15;

const findAllByPersonId = (personId: string, page: number) =>
  resourceClient.queryByPage(
    { page, size: UNASSIGNED_HOURS_PAGE_SIZE, sort: 'from,desc' },
    { personId },
  );

export const UnassignedHoursClient = {
  ...resourceClient,
  findAllByPersonId,
};
