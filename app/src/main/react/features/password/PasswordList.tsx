import AddIcon from '@mui/icons-material/Add';
import ContentCopyIcon from '@mui/icons-material/ContentCopy';
import OpenInNewIcon from '@mui/icons-material/OpenInNew';
import {
  Box,
  Button,
  Chip,
  IconButton,
  Link,
  Snackbar,
  TableCell,
  TableRow,
  TextField,
  Tooltip,
  Typography,
} from '@mui/material';
import { DataTable } from '@workday-core/components/DataTable';
import { type MouseEvent, useEffect, useState } from 'react';
import {
  PASSWORD_PAGE_SIZE,
  PasswordClient,
  type PasswordEntry,
} from '../../clients/PasswordClient';
import { apiErrorMessage } from '../../clients/util/ApiErrorMessage';
import { FlockPagination } from '../../components/pagination/FlockPagination';
import { TableCard } from '../../components/TableCard';
import { OtpCode } from './OtpCode';

type PasswordListProps = {
  refresh?: boolean;
  /** Whether the user may add and change passwords. */
  canWrite: boolean;
  onItemClick?: (item: PasswordEntry) => void;
  onClickAdd?: () => void;
};

/** Only http(s) addresses become a link; anything else is shown as text. */
const linkOf = (url: string): string | null =>
  /^https?:\/\//i.test(url) ? url : null;

const stop = (event: MouseEvent) => event.stopPropagation();

export function PasswordList({
  refresh,
  canWrite,
  onItemClick,
  onClickAdd,
}: PasswordListProps) {
  const [list, setList] = useState<PasswordEntry[]>([]);
  const [page, setPage] = useState(0);
  const [count, setCount] = useState(0);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<string | null>(null);

  // biome-ignore lint/correctness/useExhaustiveDependencies: refresh needs to be in dependencies to trigger reloads when parent changes it
  useEffect(() => {
    let current = true;
    setLoading(true);
    // Wait until the typing stops before asking the server
    const timer = setTimeout(
      () =>
        PasswordClient.findAllByPage(page, search)
          .then((res) => {
            if (!current) return;
            setList(res.list);
            setCount(res.count);
          })
          .catch((err) =>
            setMessage(
              apiErrorMessage(err, 'The passwords could not be loaded'),
            ),
          )
          .finally(() => current && setLoading(false)),
      search ? 250 : 0,
    );
    return () => {
      current = false;
      clearTimeout(timer);
    };
  }, [refresh, page, search]);

  const handleError = (err: unknown) =>
    setMessage(apiErrorMessage(err, 'The password could not be opened'));

  const copy = (text: string, what: string) =>
    navigator.clipboard
      .writeText(text)
      .then(() => setMessage(`${what} copied`))
      .catch(() => setMessage(`${what} could not be copied`));

  // The password is only fetched at the moment it is copied, and kept nowhere
  const handleCopyPassword = (it: PasswordEntry) => (event: MouseEvent) => {
    event.stopPropagation();
    PasswordClient.secret(it.code)
      .then((secret) => copy(secret.password, 'Password'))
      .catch(handleError);
  };

  const handleCopyUsername = (it: PasswordEntry) => (event: MouseEvent) => {
    event.stopPropagation();
    if (it.username) copy(it.username, 'Username');
  };

  const handleSearch = (value: string) => {
    setSearch(value);
    setPage(0);
  };

  return (
    <Box>
      <TableCard
        title="Passwords"
        toolbar={
          <TextField
            size="small"
            type="search"
            placeholder="Search"
            value={search}
            onChange={(event) => handleSearch(event.target.value)}
            slotProps={{ htmlInput: { 'aria-label': 'Search passwords' } }}
          />
        }
        action={
          canWrite && (
            <Button startIcon={<AddIcon />} onClick={onClickAdd}>
              Add
            </Button>
          )
        }
        loading={loading}
      >
        <DataTable
          columns={[
            { header: 'Name' },
            { header: 'Username' },
            { header: 'Password' },
            { header: 'One-time code' },
            { header: 'Access' },
          ]}
          items={list}
          renderRow={(it) => {
            const link = it.url ? linkOf(it.url) : null;
            return (
              <TableRow
                key={`passwords-${it.code}`}
                hover={canWrite}
                sx={{ cursor: canWrite ? 'pointer' : 'default' }}
                onClick={() => canWrite && onItemClick?.(it)}
              >
                <TableCell>
                  <Typography variant="body2" sx={{ fontWeight: 600 }}>
                    {it.name}
                  </Typography>
                  {link ? (
                    <Link
                      href={link}
                      target="_blank"
                      rel="noopener noreferrer"
                      variant="caption"
                      color="text.secondary"
                      onClick={stop}
                      sx={{
                        display: 'inline-flex',
                        alignItems: 'center',
                        gap: 0.5,
                        wordBreak: 'break-all',
                      }}
                    >
                      {it.url}
                      <OpenInNewIcon sx={{ fontSize: 12 }} />
                    </Link>
                  ) : (
                    it.url && (
                      <Typography
                        variant="caption"
                        color="text.secondary"
                        sx={{ wordBreak: 'break-all' }}
                      >
                        {it.url}
                      </Typography>
                    )
                  )}
                </TableCell>
                <TableCell>
                  {it.username ? (
                    <Box
                      sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}
                    >
                      <span>{it.username}</span>
                      <Tooltip title="Copy username">
                        <IconButton
                          size="small"
                          aria-label={`Copy username of ${it.name}`}
                          onClick={handleCopyUsername(it)}
                        >
                          <ContentCopyIcon fontSize="inherit" />
                        </IconButton>
                      </Tooltip>
                    </Box>
                  ) : (
                    <Typography variant="body2" color="text.secondary">
                      None
                    </Typography>
                  )}
                </TableCell>
                <TableCell>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                    <Box
                      component="span"
                      aria-hidden
                      sx={{ fontFamily: 'monospace', letterSpacing: 2 }}
                    >
                      ••••••••
                    </Box>
                    <Tooltip title="Copy password">
                      <IconButton
                        size="small"
                        aria-label={`Copy password of ${it.name}`}
                        onClick={handleCopyPassword(it)}
                      >
                        <ContentCopyIcon fontSize="inherit" />
                      </IconButton>
                    </Tooltip>
                  </Box>
                </TableCell>
                <TableCell onClick={it.hasOtp ? stop : undefined}>
                  {it.hasOtp ? (
                    <OtpCode
                      code={it.code}
                      onCopy={copy}
                      onError={handleError}
                    />
                  ) : (
                    <Typography variant="body2" color="text.secondary">
                      Not set up
                    </Typography>
                  )}
                </TableCell>
                <TableCell>
                  {it.shared ? (
                    <Chip
                      label={it.mine ? 'Shared by you' : 'Shared'}
                      color="info"
                      variant="outlined"
                      size="small"
                    />
                  ) : (
                    <Chip label="Only you" variant="outlined" size="small" />
                  )}
                </TableCell>
              </TableRow>
            );
          }}
          emptyMessage={
            search
              ? `No passwords match "${search}"`
              : canWrite
                ? 'No passwords yet. Add the first one.'
                : 'No passwords shared with you yet'
          }
        />
      </TableCard>
      <FlockPagination
        currentPage={page + 1}
        numberOfItems={count}
        itemsPerPage={PASSWORD_PAGE_SIZE}
        changePageCb={setPage}
      />
      <Snackbar
        open={message != null}
        autoHideDuration={3000}
        onClose={() => setMessage(null)}
        message={message}
      />
    </Box>
  );
}
