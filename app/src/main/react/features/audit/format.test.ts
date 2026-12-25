import {
  changeLabel,
  fieldLabel,
  itemFields,
  itemTypeLabel,
  itemUrl,
  userLabel,
} from './format';

describe('the labels of the audit trail', () => {
  it('names a kind of item, also one it does not know', () => {
    expect(itemTypeLabel('WORK_DAY')).toBe('Workday');
    expect(itemTypeLabel('CONTRACT_INTERNAL')).toBe('Contract internal');
  });

  it('names a field without the key of a list', () => {
    expect(fieldLabel('hourlyRate')).toBe('Hourly rate');
    expect(fieldLabel('eventDays[12].person.lastName')).toBe(
      'Event days, person, last name',
    );
  });

  it('says who did it', () => {
    const user = { code: 'c', name: 'Ann' };
    expect(userLabel({ user, route: 'MCP' })).toBe('Ann');
    expect(
      userLabel({ user: { ...user, name: undefined }, route: 'MCP' }),
    ).toBe('c');
    expect(userLabel({ user: undefined, route: 'SYSTEM' })).toBe('System');
    expect(userLabel({ user: undefined, route: 'UNKNOWN' })).toBe('Unknown');
    expect(userLabel({ user: undefined, route: 'WEBSITE' })).toBe(
      'Not logged in',
    );
  });

  it('shows the value of a change', () => {
    expect(changeLabel('95.5')).toBe('95.5');
    expect(changeLabel('"Ann"')).toBe('Ann');
    expect(changeLabel('0')).toBe('0');
    expect(changeLabel('false')).toBe('No');
    expect(changeLabel('["A","B"]')).toBe('A, B');
    expect(changeLabel(undefined)).toBe('–');
  });

  it('links to an item that still has a page', () => {
    const cv = { itemType: 'CV', itemCode: 'x' };
    expect(itemUrl({ ...cv, action: 'UPDATED' })).toBe('/cvs/x');
    expect(itemUrl({ ...cv, action: 'DELETED' })).toBeUndefined();
    expect(
      itemUrl({ itemType: 'CLIENT', itemCode: 'x', action: 'UPDATED' }),
    ).toBeUndefined();
  });
});

describe('itemFields', () => {
  it('lists the fields of an item and marks the changed ones, also in a list', () => {
    const fields = itemFields(
      {
        rate: 95,
        client: { name: 'Acme' },
        days: [
          { id: 7, hours: 8 },
          { id: 9, hours: 4 },
        ],
      },
      ['rate', 'days[9].hours'],
    );

    expect(fields.map((it) => [it.path, it.depth, it.value])).toEqual([
      ['rate', 0, '95'],
      ['client', 0, undefined],
      ['client.name', 1, 'Acme'],
      ['days', 0, undefined],
      ['days[7]', 1, undefined],
      ['days[7].id', 2, '7'],
      ['days[7].hours', 2, '8'],
      ['days[9]', 1, undefined],
      ['days[9].id', 2, '9'],
      ['days[9].hours', 2, '4'],
    ]);
    expect(fields.filter((it) => it.changed).map((it) => it.path)).toEqual([
      'rate',
      'days[9].hours',
    ]);
  });
});
