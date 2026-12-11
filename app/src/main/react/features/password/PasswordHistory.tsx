import { Box, Typography } from '@mui/material';
import dayjs from 'dayjs';
import type { PasswordAuditEvent } from '../../clients/PasswordClient';
import { FlockPagination } from '../../components/pagination/FlockPagination';
import { useClientPagination } from '../../hooks/PaginationHook';

const HISTORY_PAGE_SIZE = 5;

type PasswordHistoryProps = {
  events: PasswordAuditEvent[];
};

const ACTIONS: Record<PasswordAuditEvent['action'], string> = {
  CREATED: 'Added',
  UPDATED: 'Changed',
  VIEWED: 'Password opened',
  OTP_VIEWED: 'One-time code asked',
  DELETED: 'Deleted',
  AGENT_USED: 'Used to log in',
};

const actor = (event: PasswordAuditEvent): string => {
  const user = event.user ?? 'a user that no longer exists';
  return event.agent ? `agent ${event.agent}` : user;
};

/** The audit trail of a password: who added, changed or opened it, newest first. */
export function PasswordHistory({ events }: PasswordHistoryProps) {
  const { page, pageItems, paginationProps } = useClientPagination(
    events,
    HISTORY_PAGE_SIZE,
  );

  return (
    <Box data-testid="password-history" sx={{ mt: 3 }}>
      <Typography variant="subtitle2" gutterBottom>
        History
      </Typography>
      <Box
        component="ul"
        sx={{
          m: 0,
          p: 0,
          listStyle: 'none',
        }}
      >
        {pageItems.map((event, index) => (
          <Box
            component="li"
            key={`${event.at}-${page * HISTORY_PAGE_SIZE + index}`}
            sx={{
              display: 'flex',
              justifyContent: 'space-between',
              gap: 2,
              py: 0.5,
            }}
          >
            <Typography variant="body2">
              {ACTIONS[event.action] ?? event.action} by {actor(event)}
            </Typography>
            <Typography
              variant="body2"
              color="text.secondary"
              sx={{ flexShrink: 0 }}
            >
              {dayjs(event.at).format('DD-MM-YYYY HH:mm')}
            </Typography>
          </Box>
        ))}
      </Box>
      <FlockPagination {...paginationProps} />
    </Box>
  );
}
