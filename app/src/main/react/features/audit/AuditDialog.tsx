import HistoryIcon from '@mui/icons-material/History';
import {
  Alert,
  Box,
  Button,
  Dialog,
  DialogActions,
  Divider,
  FormControlLabel,
  Switch,
  Typography,
} from '@mui/material';
import { DialogBody, DialogHeader } from '@workday-core/components/dialog';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { AuditClient, type AuditLineDetails } from '../../clients/AuditClient';
import { apiErrorMessage } from '../../clients/util/ApiErrorMessage';
import { DiffText } from './DiffText';
import {
  ACTIONS,
  changedFields,
  type ItemField,
  itemFields,
  itemTypeLabel,
  itemUrl,
  ROUTES,
  textDiff,
  userLabel,
} from './format';

type AuditDialogProps = {
  /** The line to show; null closes the dialog. */
  id: number | null;
  onClose: () => void;
};

const ITEM_TITLES: Record<AuditLineDetails['line']['action'], string> = {
  CREATED: 'As it was added',
  UPDATED: 'What changed',
  DELETED: 'As it was before it was deleted',
  LOGGED_IN: 'User',
};

const VALUE_SX = { whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' } as const;

/** A field before and after the change, with what differs marked. */
function DiffValues({ field: { values, changed } }: { field: ItemField }) {
  const diff = values && changed && textDiff(values.old, values.new);
  return (['old', 'new'] as const).map((state) => (
    <Typography key={state} variant="body2" sx={VALUE_SX}>
      {diff ? (
        <>
          {diff.prefix}
          <DiffText as={state === 'old' ? 'del' : 'ins'}>
            {diff[state]}
          </DiffText>
          {diff.suffix}
        </>
      ) : (
        values?.[state]
      )}
    </Typography>
  ));
}

/** One change, as the difference between the item before and after; what stayed the same is there on request. */
export function AuditDialog({ id, onClose }: AuditDialogProps) {
  const [details, setDetails] = useState<AuditLineDetails | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [showAll, setShowAll] = useState(false);

  useEffect(() => {
    setDetails(null);
    setError(null);
    setShowAll(false);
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
  const isDiff = Boolean(details?.oldItem && details.newItem);
  const fields = details
    ? itemFields(
        details.oldItem && JSON.parse(details.oldItem),
        details.newItem && JSON.parse(details.newItem),
        details.changes.map((it) => it.path),
      )
    : [];
  const rowSx = {
    display: 'grid',
    gridTemplateColumns: `minmax(120px, 2fr) ${isDiff ? '3fr 3fr' : '6fr'}`,
    gap: 2,
    py: 0.25,
  };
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
        {line && (
          <>
            <Box
              sx={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                minHeight: 40,
              }}
            >
              <Typography variant="subtitle2">
                {ITEM_TITLES[line.action]}
              </Typography>
              {isDiff && (
                <FormControlLabel
                  label="Show unchanged fields"
                  control={
                    <Switch
                      size="small"
                      checked={showAll}
                      onChange={(_event, checked) => setShowAll(checked)}
                    />
                  }
                />
              )}
            </Box>
            <Box data-testid="audit-item">
              {isDiff && (
                <Box sx={{ ...rowSx, pb: 0.5 }}>
                  <span />
                  <Typography variant="subtitle2">Before</Typography>
                  <Typography variant="subtitle2">After</Typography>
                </Box>
              )}
              {(isDiff && !showAll ? changedFields(fields) : fields).map(
                (it) => (
                  <Box
                    key={it.path}
                    data-changed={it.changed || undefined}
                    sx={rowSx}
                  >
                    <Typography
                      variant="body2"
                      color={it.changed ? 'text.primary' : 'text.secondary'}
                      sx={{
                        pl: it.depth * 2,
                        fontWeight: it.changed ? 600 : undefined,
                      }}
                    >
                      {it.label}
                    </Typography>
                    {isDiff ? (
                      <DiffValues field={it} />
                    ) : (
                      <Typography variant="body2" sx={VALUE_SX}>
                        {it.values?.[details.newItem ? 'new' : 'old']}
                      </Typography>
                    )}
                  </Box>
                ),
              )}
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
