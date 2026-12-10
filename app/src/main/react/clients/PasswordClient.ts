import { PageableClient, ResourceClient } from '@workday-core';
import type {
  PasswordAuditEvent,
  PasswordEntry,
  PasswordEntryForm,
  PasswordOtp,
  PasswordSecret,
} from '../wirespec/model';

export type { PasswordAuditEvent, PasswordEntry, PasswordOtp, PasswordSecret };

// Request body is the generated wirespec contract; keep the alias for call sites.
export type PasswordRequest = PasswordEntryForm;

const path = '/api/passwords';

export const PASSWORD_PAGE_SIZE = 15;

const resourceClient = ResourceClient<PasswordEntry, PasswordRequest>(path);
const pageableClient = PageableClient<PasswordEntry>(path);

/** The passwords that are mine or shared, sorted by name; `search` looks in name, website and username. */
const findAllByPage = (page: number, search: string) =>
  pageableClient.queryByPage(
    { page, size: PASSWORD_PAGE_SIZE, sort: 'name,asc' },
    search.trim() ? { search: search.trim() } : {},
  );

const get = (code: string): Promise<PasswordEntry> =>
  resourceClient.get(code).then((res) => res.body);

const post = (input: PasswordRequest): Promise<PasswordEntry> =>
  resourceClient.post(input).then((res) => res.body);

const put = (code: string, input: PasswordRequest): Promise<PasswordEntry> =>
  resourceClient.put(code, input).then((res) => res.body);

/**
 * Opens the password and the notes of one entry; the audit trail notes who did.
 * This is the only call that gives a password. Never keep the result longer than needed.
 */
const secret = (code: string): Promise<PasswordSecret> =>
  ResourceClient<PasswordSecret, never>(`${path}/${code}`)
    .get('secret')
    .then((res) => res.body);

/** The one-time password for two-factor authentication that is valid right now. */
const otp = (code: string): Promise<PasswordOtp> =>
  ResourceClient<PasswordOtp, never>(`${path}/${code}`)
    .get('otp')
    .then((res) => res.body);

/** Who added, changed or opened an entry, newest first. */
const audit = (code: string): Promise<PasswordAuditEvent[]> =>
  ResourceClient<PasswordAuditEvent[], never>(`${path}/${code}`)
    .get('audit')
    .then((res) => res.body);

export const PasswordClient = {
  findAllByPage,
  get,
  post,
  put,
  delete: resourceClient.delete,
  secret,
  otp,
  audit,
};
