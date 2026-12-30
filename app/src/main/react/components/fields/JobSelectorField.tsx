import { Autocomplete, TextField } from '@mui/material';
import UserAuthorityUtil from '@workday-user/user_utils/UserAuthorityUtil';
import { useField } from 'formik';
import { useEffect, useState } from 'react';
import { JobClient } from '../../clients/JobClient';

/** A job as it is picked: its title, with whose request it is when that is known. */
type JobOption = {
  code: string;
  title: string;
  client?: { name: string } | null;
  reference?: string | null;
};

type JobSelectorFieldProps = {
  name: string;
  /** The job that is linked now: it shows without the right to read the jobs. */
  current?: { code: string; title: string } | null;
  helperText?: string;
};

const label = (it: JobOption) =>
  [it.title, it.client?.name, it.reference].filter(Boolean).join(' | ');

/**
 * Links to a job, found by typing a part of its title, client or reference; empty is no
 * job. Who may not read the jobs only sees the one that is linked, if any.
 */
export function JobSelectorField({
  name,
  current,
  helperText,
}: JobSelectorFieldProps) {
  const [{ value }, , { setValue }] = useField<string | null>(name);
  const [items, setItems] = useState<JobOption[] | null>(null);
  const [failed, setFailed] = useState(false);
  const canRead = Boolean(UserAuthorityUtil.hasAuthority('JobAuthority.READ'));

  useEffect(() => {
    if (!canRead) return;
    let live = true;
    JobClient.findAllByPage({ page: 0, size: 1000, sort: 'title,asc' })
      .then((res) => live && setItems(res.list))
      .catch(() => live && setFailed(true));
    return () => {
      live = false;
    };
  }, [canRead]);

  if (!canRead && !current) return null;

  const list = items ?? [];
  const options =
    current && !list.some((it) => it.code === current.code)
      ? [current, ...list]
      : list;

  return (
    <Autocomplete<JobOption>
      fullWidth
      options={options}
      loading={canRead && items == null && !failed}
      value={options.find((it) => it.code === value) ?? null}
      getOptionLabel={label}
      getOptionKey={(it) => it.code}
      isOptionEqualToValue={(option, selected) => option.code === selected.code}
      onChange={(_event, job) => setValue(job?.code ?? '')}
      renderInput={(params) => (
        <TextField
          {...params}
          label="Job"
          placeholder="None"
          error={failed}
          helperText={failed ? 'The jobs could not be loaded' : helperText}
        />
      )}
    />
  );
}
