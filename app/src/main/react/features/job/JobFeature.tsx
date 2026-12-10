import { Box } from '@mui/material';
import { useState } from 'react';
import type { Job } from '../../clients/JobClient';
import { JobDialog } from './JobDialog';
import { JobList } from './JobList';

type DialogState = {
  open: boolean;
  code?: string;
};

export function JobFeature() {
  const [reload, setReload] = useState(false);
  const [dialog, setDialog] = useState<DialogState>({ open: false });

  const handleAdd = () => setDialog({ open: true });

  const handleItem = (job: Job) => setDialog({ open: true, code: job.code });

  const handleClose = () => {
    setDialog({ open: false });
    setReload(!reload);
  };

  return (
    <Box
      className={'flow'}
      flow-gap={'wide'}
      style={{ paddingBottom: '1.5rem' }}
    >
      <JobList
        refresh={reload}
        onItemClick={handleItem}
        onClickAdd={handleAdd}
      />
      <JobDialog code={dialog.code} open={dialog.open} onClose={handleClose} />
    </Box>
  );
}
