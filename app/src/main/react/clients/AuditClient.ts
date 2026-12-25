import { PageableClient, ResourceClient } from '@workday-core';
import type { AuditLine, AuditLineDetails, AuditUser } from '../wirespec/model';

export type { AuditLine, AuditLineDetails, AuditUser };

/** What to look for; an empty value does not matter. The days are both included. */
export type AuditFilter = {
  userCode: string;
  itemType: string;
  personId: string;
  action: string;
  route: string;
  from: string;
  to: string;
};

const path = '/api/audit';

export const AUDIT_PAGE_SIZE = 25;

const pageableClient = PageableClient<AuditLine>(path);

/** The audit trail, newest first. */
const findAllByPage = (page: number, filter: AuditFilter) =>
  pageableClient.queryByPage(
    { page, size: AUDIT_PAGE_SIZE } as Parameters<
      typeof pageableClient.queryByPage
    >[0],
    Object.fromEntries(Object.entries(filter).filter(([, value]) => value)),
  );

/** One line, with the full item and the old and new values. */
const get = (id: number): Promise<AuditLineDetails> =>
  ResourceClient<AuditLineDetails, never>(path)
    .get(String(id))
    .then((res) => res.body);

/** Everyone who is in the audit trail, by name. */
const findAllUsers = (): Promise<AuditUser[]> =>
  ResourceClient<AuditUser[], never>(path)
    .get('users')
    .then((res) => res.body);

export const AuditClient = { findAllByPage, get, findAllUsers };
