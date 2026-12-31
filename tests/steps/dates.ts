import dayjs, { type Dayjs } from 'dayjs';

/** As the application shows a day and takes it in a date field. */
const DMY = 'DD-MM-YYYY';

const inMay = (day: number): Dayjs =>
  dayjs(new Date(dayjs().year(), 4, day, 12));

/** The last Monday up to 6 May: four full weeks from there still end in May. */
const firstMonday = (): Dayjs => {
  const sixthOfMay = inMay(6);
  return sixthOfMay.subtract((sixthOfMay.day() + 6) % 7, 'day');
};

/**
 * A working day in May of the current year: `week` 0 to 3, `day` 0 (Monday) to 4 (Friday).
 *
 * Bookings are in the current year because the seeded develop data is too. In a fixed year
 * they would fall outside Ernie's assignment, and pages deep in the lists, once that year is over.
 */
export const workingDayInMay = (
  week: number,
  day: number,
  format = DMY,
): string =>
  firstMonday()
    .add(week * 7 + day, 'day')
    .format(format);

export const lastDayOfMay = (): string => inMay(31).format(DMY);
