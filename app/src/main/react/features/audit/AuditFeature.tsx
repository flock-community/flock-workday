import { Alert, Box, TableCell, TableRow, Typography } from '@mui/material';
import { DataTable } from '@workday-core/components/DataTable';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';
import {
  AUDIT_PAGE_SIZE,
  AuditClient,
  type AuditFilter,
  type AuditLine,
  type AuditUser,
} from '../../clients/AuditClient';
import { apiErrorMessage } from '../../clients/util/ApiErrorMessage';
import { DMY_DATE_TIME } from '../../clients/util/DateFormats';
import { FlockPagination } from '../../components/pagination/FlockPagination';
import { TableCard } from '../../components/TableCard';
import { AuditDialog } from './AuditDialog';
import { AuditFilters, NO_FILTER } from './AuditFilters';
import {
  ACTIONS,
  fieldLabel,
  itemTypeLabel,
  ROUTES,
  userLabel,
} from './format';

const SHOWN_FIELDS = 3;

/** The first fields that differ, each once, and how many more there are. */
const changedFields = (line: AuditLine): string => {
  const labels = [...new Set(line.changedFields.map(fieldLabel))];
  const more = labels.length - SHOWN_FIELDS;
  return (
    labels.slice(0, SHOWN_FIELDS).join('; ') + (more > 0 ? ` +${more}` : '')
  );
};

/** The audit trail: who changed what in the whole application, newest first. */
export function AuditFeature() {
  const [filter, setFilter] = useState<AuditFilter>(NO_FILTER);
  const [page, setPage] = useState(0);
  const [lines, setLines] = useState<AuditLine[]>([]);
  const [count, setCount] = useState(0);
  const [users, setUsers] = useState<AuditUser[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selected, setSelected] = useState<number | null>(null);

  useEffect(() => {
    AuditClient.findAllUsers()
      .then(setUsers)
      .catch((err) =>
        setError(apiErrorMessage(err, 'The users could not be loaded')),
      );
  }, []);

  useEffect(() => {
    // The answer to an earlier filter may come after that to a later one
    let current = true;
    setLoading(true);
    AuditClient.findAllByPage(page, filter)
      .then((res) => {
        if (!current) return;
        setLines(res.list);
        setCount(res.count);
        setError(null);
      })
      .catch(
        (err) =>
          current &&
          setError(apiErrorMessage(err, 'The changes could not be loaded')),
      )
      .finally(() => current && setLoading(false));
    return () => {
      current = false;
    };
  }, [page, filter]);

  const handleFilter = (it: AuditFilter) => {
    setPage(0);
    setFilter(it);
  };

  return (
    <Box style={{ paddingBottom: '1.5rem' }}>
      <TableCard title="Changes" loading={loading}>
        <AuditFilters value={filter} users={users} onChange={handleFilter} />
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}
        <DataTable
          aria-label="Changes"
          columns={[
            { header: 'When' },
            { header: 'User' },
            { header: 'Via' },
            { header: 'Action' },
            { header: 'Item' },
            { header: 'Person' },
            { header: 'Changed fields' },
          ]}
          items={lines}
          renderRow={(it) => (
            <TableRow
              key={it.id}
              hover
              tabIndex={0}
              sx={{ cursor: 'pointer' }}
              onClick={() => setSelected(it.id)}
              onKeyDown={(event) => event.key === 'Enter' && setSelected(it.id)}
            >
              <TableCell sx={{ whiteSpace: 'nowrap' }}>
                {dayjs(it.occurredAt).format(DMY_DATE_TIME)}
              </TableCell>
              <TableCell>{userLabel(it)}</TableCell>
              <TableCell>{ROUTES[it.route] ?? it.route}</TableCell>
              <TableCell>{ACTIONS[it.action] ?? it.action}</TableCell>
              <TableCell>
                {itemTypeLabel(it.itemType)}
                {it.itemName && (
                  <Typography
                    variant="body2"
                    color="text.secondary"
                    noWrap
                    sx={{ maxWidth: 260 }}
                  >
                    {it.itemName}
                  </Typography>
                )}
              </TableCell>
              <TableCell>{it.personName}</TableCell>
              <TableCell>{changedFields(it)}</TableCell>
            </TableRow>
          )}
          emptyMessage="No changes"
        />
      </TableCard>
      <FlockPagination
        currentPage={page + 1}
        numberOfItems={count}
        itemsPerPage={AUDIT_PAGE_SIZE}
        changePageCb={setPage}
      />
      <AuditDialog id={selected} onClose={() => setSelected(null)} />
    </Box>
  );
}
