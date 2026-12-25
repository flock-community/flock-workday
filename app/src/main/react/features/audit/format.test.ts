import {
  changedFields,
  fieldLabel,
  itemFields,
  itemTypeLabel,
  itemUrl,
  textDiff,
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

  it('links to an item that still has a page', () => {
    const cv = { itemType: 'CV', itemCode: 'x' };
    expect(itemUrl({ ...cv, action: 'UPDATED' })).toBe('/cvs/x');
    expect(itemUrl({ ...cv, action: 'DELETED' })).toBeUndefined();
    expect(
      itemUrl({ itemType: 'CLIENT', itemCode: 'x', action: 'UPDATED' }),
    ).toBeUndefined();
  });
});

describe('textDiff', () => {
  it('finds the words that differ in a long text', () => {
    const text = (it: string) =>
      `Ann is a developer who has worked with ${it} for ten years.`;
    expect(textDiff(text('Java'), text('Kotlin and Java'))).toEqual({
      prefix: 'Ann is a developer who has worked with ',
      old: '',
      new: 'Kotlin and ',
      suffix: 'Java for ten years.',
    });
  });

  it('shows a short text as a whole', () => {
    expect(textDiff('Medior developer', 'Senior developer')).toEqual({
      prefix: '',
      old: 'Medior developer',
      new: 'Senior developer',
      suffix: '',
    });
  });
});

describe('itemFields', () => {
  const summary = (fields: ReturnType<typeof itemFields>) =>
    fields.map((it) => [it.path, it.depth, it.values?.old, it.values?.new]);
  const changed = (fields: ReturnType<typeof itemFields>) =>
    fields.filter((it) => it.changed).map((it) => it.path);

  it('lists the fields before and after and marks the changed ones, also in a list', () => {
    const fields = itemFields(
      {
        rate: 95,
        client: { name: 'Acme' },
        days: [
          { id: 9, hours: 4 },
          { id: 7, hours: 8 },
        ],
      },
      {
        rate: 100,
        client: { name: 'Acme' },
        days: [
          { id: 9, hours: 6 },
          { id: 8, hours: 1 },
        ],
      },
      ['rate', 'days[9].hours', 'days[7]', 'days[8]'],
    );

    expect(summary(fields)).toEqual([
      ['rate', 0, '95', '100'],
      ['client', 0, undefined, undefined],
      ['client.name', 1, 'Acme', 'Acme'],
      ['days', 0, undefined, undefined],
      ['days[9]', 1, undefined, undefined],
      ['days[9].id', 2, '9', '9'],
      ['days[9].hours', 2, '4', '6'],
      ['days[7]', 1, undefined, undefined],
      ['days[7].id', 2, '7', '–'],
      ['days[7].hours', 2, '8', '–'],
      ['days[8]', 1, undefined, undefined],
      ['days[8].id', 2, '–', '8'],
      ['days[8].hours', 2, '–', '1'],
    ]);
    expect(changed(fields)).toEqual([
      'rate',
      'days[9].hours',
      'days[7]',
      'days[7].id',
      'days[7].hours',
      'days[8]',
      'days[8].id',
      'days[8].hours',
    ]);
  });

  it('narrows the item down to what changed, with the headings above it', () => {
    const fields = itemFields(
      { rate: 95, days: [{ id: 9, hours: 4 }], dayshift: { on: true } },
      { rate: 95, days: [{ id: 9, hours: 6 }], dayshift: { on: true } },
      ['days[9].hours'],
    );
    expect(changedFields(fields).map((it) => it.path)).toEqual([
      'days',
      'days[9]',
      'days[9].hours',
    ]);
  });

  it('shows an object that was empty before, and an item that was created', () => {
    const fields = itemFields(
      { project: null, tags: [] },
      { project: { name: 'New' }, tags: ['a', 'b'] },
      ['project', 'tags'],
    );
    expect(summary(fields)).toEqual([
      ['project', 0, undefined, undefined],
      ['project.name', 1, '–', 'New'],
      ['tags', 0, '–', 'a, b'],
    ]);
    expect(summary(itemFields(undefined, { name: 'Acme' }, []))).toEqual([
      ['name', 0, '–', 'Acme'],
    ]);
  });
});
