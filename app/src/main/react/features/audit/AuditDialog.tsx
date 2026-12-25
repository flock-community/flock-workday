import HistoryIcon from '@mui/icons-material/History';
import {
  Alert,
  Box,
  Button,
  Dialog,
  DialogActions,
  Divider,
  TableCell,
  TableRow,
  Typography,
} from '@mui/material';
import { DataTable } from '@workday-core/components/DataTable';
import { DialogBody, DialogHeader } from '@workday-core/components/dialog';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { AuditClient, type AuditLineDetails } from '../../clients/AuditClient';
import { apiErrorMessage } from '../../clients/util/ApiErrorMessage';
import {
  ACTIONS,
  changeLabel,
  fieldLabel,
  itemFields,
  itemTypeLabel,
  itemUrl,
  ROUTES,
  userLabel,
} from './format';

type AuditDialogProps = {
  /** The line to show; null closes the dialog. */
  id: number | null;
  onClose: () => void;
};

const ITEM_TITLES: Record<AuditLineDetails['line']['action'], string> = {
  CREATED: 'As it was added',
  UPDATED: 'Before the change',
  DELETED: 'As it was before it was deleted',
  LOGGED_IN: 'User',
};

const VALUE_SX = { whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' } as const;

/** One change: what differs, and the full item with those fields marked. */
export function AuditDialog({ id, onClose }: AuditDialogProps) {
  const [details, setDetails] = useState<AuditLineDetails | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setDetails(null);
    setError(null);
    if (id === null) return;
    let current = true;
    AuditClient.get(id)
      .then((it) => current && setDetails(it))
      .catch(
        (err) =>
          current &&
          setError(apiErrorMessage(err, 'The change could not be loaded')),
      );
    return () => {
      current = false;
    };
  }, [id]);

  const line = details?.line;
  const url = line && itemUrl(line);

  return (
    <Dialog open={id !== null} onClose={onClose} fullWidth maxWidth="md">
      <DialogHeader
        icon={<HistoryIcon />}
        headline={
          line
            ? [itemTypeLabel(line.itemType), line.itemName ?? line.personName]
                .filter(Boolean)
                .join(': ')
            : 'Change'
        }
        subheadline={
          line &&
          `${ACTIONS[line.action]} by ${userLabel(line)} via ${ROUTES[line.route]}, ${dayjs(line.occurredAt).format('DD-MM-YYYY HH:mm:ss')}`
        }
        onClose={onClose}
      />
      <DialogBody>
        {error && <Alert severity="error">{error}</Alert>}
        {details && details.changes.length > 0 && (
          <Box sx={{ mb: 3 }}>
            <Typography variant="subtitle2" gutterBottom>
              What changed
            </Typography>
            <DataTable
              aria-label="What changed"
              columns={[
                { header: 'Field' },
                { header: 'Before' },
                { header: 'After' },
              ]}
              items={details.changes}
              renderRow={(it) => (
                <TableRow key={it.path}>
                  <TableCell>{fieldLabel(it.path)}</TableCell>
                  <TableCell sx={VALUE_SX}>{changeLabel(it.old)}</TableCell>
                  <TableCell sx={VALUE_SX}>{changeLabel(it.new)}</TableCell>
                </TableRow>
              )}
              emptyMessage=""
            />
          </Box>
        )}
        {details && line && (
          <>
            <Typography variant="subtitle2" gutterBottom>
              {ITEM_TITLES[line.action]}
            </Typography>
            <Box data-testid="audit-item">
              {itemFields(
                JSON.parse(details.item),
                details.changes.map((it) => it.path),
              ).map((it) => (
                <Box
                  key={it.path}
                  data-changed={it.changed || undefined}
                  sx={{
                    display: 'grid',
                    gridTemplateColumns: 'minmax(120px, 2fr) 3fr',
                    gap: 2,
                    py: 0.25,
                    pr: 1,
                    pl: 1 + it.depth * 2,
                    borderRadius: 1,
                    bgcolor: it.changed ? 'action.selected' : undefined,
                  }}
                >
                  <Typography
                    variant="body2"
                    color={it.changed ? 'text.primary' : 'text.secondary'}
                    sx={{ fontWeight: it.changed ? 600 : undefined }}
                  >
                    {it.label}
                  </Typography>
                  <Typography variant="body2" sx={VALUE_SX}>
                    {it.value}
                  </Typography>
                </Box>
              ))}
            </Box>
          </>
        )}
      </DialogBody>
      <Divider />
      <DialogActions>
        {url && (
          <Button component={Link} to={url}>
            Open {itemTypeLabel(line.itemType)}
          </Button>
        )}
        <Button onClick={onClose}>Close</Button>
      </DialogActions>
    </Dialog>
  );
}
