import { formatRate } from './format';

describe('formatRate', () => {
  it.each([
    [90, 105.5, '90 – 105.5'],
    [95, 95, '95'],
    [null, 95, 'up to 95'],
    [95, null, 'from 95'],
    [0, 50, '0 – 50'],
    [null, null, null],
  ])('shows %s to %s as %s', (rateMin, rateMax, expected) => {
    expect(formatRate({ rateMin, rateMax })).toBe(expected);
  });
});
