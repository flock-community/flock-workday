import type { AuditLine } from '../../clients/AuditClient';

export const ACTIONS: Record<AuditLine['action'], string> = {
  CREATED: 'Added',
  UPDATED: 'Changed',
  DELETED: 'Deleted',
  LOGGED_IN: 'Logged in',
};

export const ROUTES: Record<AuditLine['route'], string> = {
  WEBSITE: 'Website',
  MCP: 'MCP',
  API_KEY: 'API key',
  ACCESS_TOKEN: 'Access token',
  SYSTEM: 'System',
  UNKNOWN: 'Unknown',
};

/** The kinds of items to filter on; one also finds the kinds under it, such as CONTRACT_INTERNAL. */
export const ITEM_TYPES: Record<string, string> = {
  ASSIGNMENT: 'Assignment',
  CLIENT: 'Client',
  CONTRACT: 'Contract',
  CV: 'CV',
  EVENT: 'Event',
  EXPENSE: 'Expense',
  JOB: 'Job',
  LAPTOP: 'Laptop',
  LEAVE_DAY: 'Leave day',
  LOGO: 'Logo',
  PERSON: 'Person',
  PROJECT: 'Project',
  SICK_DAY: 'Sick day',
  UNASSIGNED_DAY: 'Unassigned day',
  USER: 'User',
  WORK_DAY: 'Workday',
};

const sentence = (words: string) =>
  words.charAt(0).toUpperCase() + words.slice(1);

/** `CONTRACT_INTERNAL` as `Contract internal`. */
export const itemTypeLabel = (type: string): string =>
  ITEM_TYPES[type] ?? sentence(type.toLowerCase().replaceAll('_', ' '));

/** `person.hourlyRate` as `Person, hourly rate`; the key of an element of a list says nothing to a reader. */
export const fieldLabel = (path: string): string =>
  sentence(
    path
      .replace(/\[[^\]]*]/g, '')
      .split('.')
      .map((it) => it.replace(/([a-z])([A-Z])/g, '$1 $2').toLowerCase())
      .join(', '),
  );

/** Who did it. A change on the website without a user is by someone who was not logged in, such as a new password. */
export const userLabel = (line: Pick<AuditLine, 'user' | 'route'>): string => {
  if (line.user) return line.user.name ?? line.user.code;
  return line.route === 'WEBSITE' ? 'Not logged in' : ROUTES[line.route];
};

/** A JSON value the way it reads best. */
export const valueLabel = (value: unknown): string => {
  if (value === null || value === undefined || value === '') return '–';
  if (typeof value === 'boolean') return value ? 'Yes' : 'No';
  if (Array.isArray(value) && value.every((it) => typeof it !== 'object'))
    return value.length ? value.join(', ') : '–';
  return typeof value === 'object'
    ? JSON.stringify(value, null, 2)
    : String(value);
};

export type TextDiff = {
  /** What is the same before and after the difference. */
  prefix: string;
  suffix: string;
  old: string;
  new: string;
};

// A shorter text is read as a whole
const LONG_TEXT = 40;

/** What differs between two texts: of a long one only the words between the first and the last difference. */
export const textDiff = (before: string, after: string): TextDiff => {
  const whole = { prefix: '', suffix: '', old: before, new: after };
  if (before.length <= LONG_TEXT || after.length <= LONG_TEXT) return whole;
  // The spaces are words too, so that the parts are the text again
  const [from, to] = [before, after].map((it) => it.split(/(\s+)/));
  const shortest = Math.min(from.length, to.length);
  let start = 0;
  while (start < shortest && from[start] === to[start]) start++;
  let end = 0;
  while (end < shortest - start && from.at(-1 - end) === to.at(-1 - end)) end++;
  return {
    prefix: from.slice(0, start).join(''),
    suffix: from.slice(from.length - end).join(''),
    old: from.slice(start, from.length - end).join(''),
    new: to.slice(start, to.length - end).join(''),
  };
};

/** The page of the item itself, for the items that have one. */
export const itemUrl = (
  line: Pick<AuditLine, 'action' | 'itemType' | 'itemCode'>,
): string | undefined => {
  if (line.action === 'DELETED' || !line.itemCode) return undefined;
  if (line.itemType === 'PERSON') return `/person/code/${line.itemCode}`;
  if (line.itemType === 'CV') return `/cvs/${line.itemCode}`;
  return undefined;
};

export type ItemField = {
  path: string;
  label: string;
  depth: number;
  /** Not there for a heading: the object or list the fields after it belong to. */
  values?: { old: string; new: string };
  changed: boolean;
};

// What the backend tells the elements of a list apart by, in this order (AuditJson.ELEMENT_KEYS)
const ELEMENT_KEYS = ['itemId', 'internalId', 'id', 'uuid', 'code'];

type JsonObject = Record<string, unknown>;

const isObject = (value: unknown): value is JsonObject =>
  typeof value === 'object' && value !== null && !Array.isArray(value);

const isObjectList = (value: unknown): value is JsonObject[] =>
  Array.isArray(value) && value.length > 0 && value.every(isObject);

/** The elements by the key the backend names them with, or else by their place. */
const byKey = (elements: JsonObject[], all: JsonObject[]): JsonObject => {
  const key = ELEMENT_KEYS.find((it) =>
    all.every((element) => element[it] != null),
  );
  return Object.fromEntries(
    elements.map((element, index) => [
      // Not a bare number: an object puts those first, whatever their order
      `[${key ? element[key] : index}]`,
      element,
    ]),
  );
};

/** The fields that changed, each under the headings it belongs to. */
export const changedFields = (fields: ItemField[]): ItemField[] => {
  const changed = fields.filter((it) => it.changed).map((it) => it.path);
  return fields.filter(
    (it) =>
      it.changed ||
      changed.some(
        (path) =>
          path.startsWith(`${it.path}.`) || path.startsWith(`${it.path}[`),
      ),
  );
};

/** The item before and after as one flat list of fields, with those of `changedPaths` marked. */
export const itemFields = (
  oldItem: unknown,
  newItem: unknown,
  changedPaths: string[],
): ItemField[] => {
  const changedSet = new Set(changedPaths);

  const walk = (
    before: unknown,
    after: unknown,
    field: Pick<ItemField, 'path' | 'label' | 'depth' | 'changed'>,
  ): ItemField[] => {
    const states = [before, after].filter((it) => it != null);
    if (states.length && states.every(isObject)) {
      return [
        field,
        ...children(before, after, field, (name) => ({
          path: `${field.path}.${name}`,
          label: fieldLabel(name),
        })),
      ];
    }
    const lists = states.filter((it) => !Array.isArray(it) || it.length);
    if (lists.length && lists.every(isObjectList)) {
      const all = lists.flat();
      const elements = (it: unknown) =>
        isObjectList(it) ? byKey(it, all) : undefined;
      return [
        field,
        ...children(elements(before), elements(after), field, (key, index) => ({
          path: field.path + key,
          label: `${index + 1}`,
        })),
      ];
    }
    return [
      { ...field, values: { old: valueLabel(before), new: valueLabel(after) } },
    ];
  };

  const children = (
    before: unknown,
    after: unknown,
    parent: Pick<ItemField, 'depth' | 'changed'>,
    name: (key: string, index: number) => Pick<ItemField, 'path' | 'label'>,
  ): ItemField[] => {
    const [from, to] = [before, after].map((it) => (isObject(it) ? it : {}));
    return [...new Set([...Object.keys(from), ...Object.keys(to)])].flatMap(
      (key, index) => {
        const named = name(key, index);
        return walk(from[key], to[key], {
          ...named,
          depth: parent.depth + 1,
          // What is in something that was added, removed or replaced as a whole changed with it
          changed: parent.changed || changedSet.has(named.path),
        });
      },
    );
  };

  return children(oldItem, newItem, { depth: -1, changed: false }, (key) => ({
    path: key,
    label: fieldLabel(key),
  }));
};
