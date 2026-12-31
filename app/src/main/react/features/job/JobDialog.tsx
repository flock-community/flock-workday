import WorkIcon from '@mui/icons-material/Work';
import { Alert, Dialog, Divider, Typography } from '@mui/material';
import { ConfirmDialog } from '@workday-core/components/ConfirmDialog';
import { DialogFooter, DialogHeader } from '@workday-core/components/dialog';
import { DialogBody } from '@workday-core/components/dialog/DialogHeader';
import { useEffect, useMemo, useState } from 'react';
import { type Job, JobClient } from '../../clients/JobClient';
import { apiErrorMessage } from '../../clients/util/ApiErrorMessage';
import { DMY_DATE_TIME } from '../../clients/util/DateFormats';
import { JOB_FORM_ID, JobForm } from './JobForm';
import { type JobFormValues, toJobFormValues, toJobRequest } from './schema';

type JobDialogProps = {
  open: boolean;
  /** Code of the job to edit; leave out to add a new one. */
  code?: string;
  onClose: () => void;
};

export function JobDialog({ open, code, onClose }: JobDialogProps) {
  const [job, setJob] = useState<Job | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [deleteOpen, setDeleteOpen] = useState(false);

  useEffect(() => {
    setError(null);
    if (!open) return;
    if (code) {
      JobClient.get(code).then(setJob);
    } else {
      setJob(null);
    }
  }, [open, code]);

  const formValue = useMemo(
    () => (job ? toJobFormValues(job) : undefined),
    [job],
  );

  const handleSubmit = (values: JobFormValues) => {
    setError(null);
    const body = toJobRequest(values);
    const request = code ? JobClient.put(code, body) : JobClient.post(body);
    request
      .then(() => onClose())
      .catch((err) =>
        setError(apiErrorMessage(err, 'The job could not be saved')),
      );
  };

  const handleDelete = () => {
    if (!code) return;
    JobClient.delete(code)
      .then(() => {
        setDeleteOpen(false);
        onClose();
      })
      .catch((err) => {
        setDeleteOpen(false);
        setError(apiErrorMessage(err, 'The job could not be deleted'));
      });
  };

  return (
    <>
      <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
        <DialogHeader
          icon={<WorkIcon />}
          headline={code ? 'Edit job' : 'Add a job'}
          subheadline="A new assignment: for whom, what it is, when and at what rate"
          onClose={onClose}
        />
        <DialogBody>
          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}
          <JobForm value={formValue} onSubmit={handleSubmit} />
          {code && job && (
            <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
              Created: {job.createdAt?.format(DMY_DATE_TIME) ?? 'Unknown'}
            </Typography>
          )}
        </DialogBody>
        <Divider />
        <DialogFooter
          formId={JOB_FORM_ID}
          onClose={onClose}
          onDelete={code ? () => setDeleteOpen(true) : undefined}
        />
      </Dialog>
      <ConfirmDialog
        open={deleteOpen}
        onConfirm={handleDelete}
        onClose={() => setDeleteOpen(false)}
      >
        <Typography>
          Are you sure you would like to delete job &apos;{job?.title}&apos;?
        </Typography>
      </ConfirmDialog>
    </>
  );
}
