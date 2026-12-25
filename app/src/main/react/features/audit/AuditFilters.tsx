import { Box, Button, MenuItem, TextField } from '@mui/material';
import { DatePicker } from '@mui/x-date-pickers';
import UserAuthorityUtil from '@workday-user/user_utils/UserAuthorityUtil';
import dayjs from 'dayjs';
import type { AuditFilter, AuditUser } from '../../clients/AuditClient';
import { DMY_DATE, ISO_8601_DATE } from '../../clients/util/DateFormats';
import { PersonSelector } from '../../components/selector';
import { ACTIONS, ITEM_TYPES, ROUTES } from './format';

export const NO_FILTER: AuditFilter = {
  userCode: '',
  itemType: '',
  personId: '',
  action: '',
  route: '',
  from: '',
  to: '',
};

type AuditFiltersProps = {
  value: AuditFilter;
  users: AuditUser[];
  onChange: (filter: AuditFilter) => void;
};

/** What the list of changes can be narrowed down by. */
export function AuditFilters({ value, users, onChange }: AuditFiltersProps) {
  const set = (field: keyof AuditFilter) => (selected: string) =>
    onChange({ ...value, [field]: selected });

  const select = (
    field: keyof AuditFilter,
    label: string,
    options: [string, string][],
  ) => (
    <TextField
      select
      fullWidth
      size="small"
      label={label}
      value={value[field]}
      onChange={(event) => set(field)(event.target.value)}
      slotProps={{
        inputLabel: { shrink: true },
        select: { displayEmpty: true },
      }}
    >
      <MenuItem value="">All</MenuItem>
      {options.map(([key, name]) => (
        <MenuItem key={key} value={key}>
          {name}
        </MenuItem>
      ))}
    </TextField>
  );

  const date = (field: 'from' | 'to', label: string) => (
    <DatePicker
      label={label}
      format={DMY_DATE}
      value={value[field] ? dayjs(value[field]) : null}
      onChange={(day) => {
        // While someone types there is no valid date yet
        if (!day) set(field)('');
        else if (day.isValid() && day.year() > 1999)
          set(field)(day.format(ISO_8601_DATE));
      }}
      slotProps={{
        textField: { size: 'small', fullWidth: true },
        field: { clearable: true },
      }}
    />
  );

  return (
    <Box
      sx={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fill, minmax(180px, 1fr))',
        gap: 2,
        mb: 2,
        alignItems: 'center',
      }}
    >
      {select(
        'userCode',
        'User',
        users.map((it) => [it.code, it.name ?? it.code]),
      )}
      {select('itemType', 'Item', Object.entries(ITEM_TYPES))}
      {UserAuthorityUtil.hasAuthority('PersonAuthority.ADMIN') && (
        <PersonSelector
          embedded
          size="small"
          label="Person"
          value={value.personId}
          onChange={set('personId')}
        />
      )}
      {select('action', 'Action', Object.entries(ACTIONS))}
      {select('route', 'Via', Object.entries(ROUTES))}
      {date('from', 'From')}
      {date('to', 'Up to and including')}
      <Box>
        <Button
          onClick={() => onChange(NO_FILTER)}
          disabled={Object.values(value).every((it) => !it)}
        >
          Clear filters
        </Button>
      </Box>
    </Box>
  );
}
