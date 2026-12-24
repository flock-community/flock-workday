/** The hours of a person in a period, as the aggregations give them. */
export type PersonHours = {
  total?: number;
  workDays?: number;
  leaveDayUsed?: number;
  paidLeaveHours?: number;
  paidParentalLeaveUsed?: number;
  unpaidParentalLeaveUsed?: number;
  sickDays?: number;
  event?: number;
  unassignedHours?: number;
};

/** The hours that are accounted for: worked, away, on an event, or registered as unassigned. */
export const submittedHours = (it: PersonHours): number =>
  [
    it.workDays,
    it.leaveDayUsed,
    it.paidLeaveHours,
    it.paidParentalLeaveUsed,
    it.unpaidParentalLeaveUsed,
    it.sickDays,
    it.event,
    it.unassignedHours,
  ].reduce((acc, cur) => acc + (cur || 0), 0);

/** The hours of the contract that nothing was submitted for yet. */
export const missingHours = (it: PersonHours): number =>
  Math.max(0, (it.total || 0) - submittedHours(it));
