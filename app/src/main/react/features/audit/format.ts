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

/** The value of a change, which is JSON; empty when the field was not there. */
export const changeLabel = (json: string | undefined): string =>
  valueLabel(json ? JSON.parse(json) : undefined);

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
  value?: string;
  changed: boolean;
};

// What the backend tells the elements of a list apart by, in this order (AuditJson.ELEMENT_KEYS)
const ELEMENT_KEYS = ['itemId', 'internalId', 'id', 'uuid', 'code'];

const isObject = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value);

/** The item as a flat list of fields, with those of `changedPaths` marked. */
export const itemFields = (
  item: unknown,
  changedPaths: string[],
): ItemField[] => {
  const changed = new Set(changedPaths);
  const walk = (
    value: unknown,
    path: string,
    label: string,
    depth: number,
  ): ItemField[] => {
    const heading = { path, label, depth, changed: changed.has(path) };
    if (isObject(value) && Object.keys(value).length)
      return [heading, ...children(value, path, depth + 1)];
    if (Array.isArray(value) && value.some(isObject)) {
      const key = ELEMENT_KEYS.find((it) =>
        value.every((element) => isObject(element) && element[it] != null),
      );
      return [
        heading,
        ...value.flatMap((element, index) =>
          walk(
            element,
            `${path}[${key ? element[key] : index}]`,
            `${index + 1}`,
            depth + 1,
          ),
        ),
      ];
    }
    return [{ ...heading, value: valueLabel(value) }];
  };
  const children = (
    value: Record<string, unknown>,
    path: string,
    depth: number,
  ) =>
    Object.entries(value).flatMap(([name, child]) =>
      walk(child, path ? `${path}.${name}` : name, fieldLabel(name), depth),
    );
  return isObject(item) ? children(item, '', 0) : [];
};
