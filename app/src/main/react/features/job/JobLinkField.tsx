import { Autocomplete, TextField } from '@mui/material';
import { useField } from 'formik';
import { useEffect, useMemo, useState } from 'react';
import type { JobLink } from './links';

type JobLinkFieldProps = {
  name: string;
  label: string;
  /** What the job is linked to now: it can be shown when the list may not be read. */
  current?: JobLink | null;
  /** Loads what can be linked. Give it a stable identity, it loads again when it changes. */
  load: () => Promise<JobLink[]>;
};

/** Links a job to one item of a list, found by typing a part of its label; empty is no link. */
export function JobLinkField({
  name,
  label,
  current,
  load,
}: JobLinkFieldProps) {
  const [{ value }, , { setValue }] = useField<string | null>(name);
  const [items, setItems] = useState<JobLink[] | null>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    let active = true;
    load()
      .then((list) => active && setItems(list))
      .catch(() => {
        // Without the right to read the list the job itself can still be edited
        if (!active) return;
        setItems([]);
        setFailed(true);
      });
    return () => {
      active = false;
    };
  }, [load]);

  const options = useMemo(() => {
    const list = items ?? [];
    return current && !list.some((it) => it.code === current.code)
      ? [current, ...list]
      : list;
  }, [items, current]);

  return (
    <Autocomplete
      fullWidth
      options={options}
      loading={items == null}
      value={options.find((it) => it.code === value) ?? null}
      getOptionLabel={(it) => it.label}
      getOptionKey={(it) => it.code}
      isOptionEqualToValue={(option, selected) => option.code === selected.code}
      onChange={(_event, option) => setValue(option?.code ?? null)}
      renderInput={(params) => (
        <TextField
          {...params}
          label={label}
          placeholder="None"
          helperText={failed ? 'The list could not be loaded' : undefined}
        />
      )}
    />
  );
}
