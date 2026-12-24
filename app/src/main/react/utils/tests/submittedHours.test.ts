import { missingHours, submittedHours } from '../submittedHours';

describe('submittedHours', () => {
  it('adds up every kind of hours, unassigned hours included', () => {
    expect(
      submittedHours({
        workDays: 80,
        leaveDayUsed: 8,
        paidLeaveHours: 4,
        paidParentalLeaveUsed: 3,
        unpaidParentalLeaveUsed: 2,
        sickDays: 16,
        event: 8,
        unassignedHours: 24,
      }),
    ).toBe(145);
  });
});

describe('missingHours', () => {
  it('does not count unassigned hours as missing', () => {
    expect(missingHours({ total: 160, workDays: 100 })).toBe(60);
    expect(
      missingHours({ total: 160, workDays: 100, unassignedHours: 40 }),
    ).toBe(20);
  });

  it('is never negative', () => {
    expect(missingHours({ total: 8, workDays: 10 })).toBe(0);
  });
});
