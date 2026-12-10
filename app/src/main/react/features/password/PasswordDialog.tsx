import KeyIcon from '@mui/icons-material/Key';
import { Alert, Dialog, Divider, Typography } from '@mui/material';
import { ConfirmDialog } from '@workday-core/components/ConfirmDialog';
import { DialogFooter, DialogHeader } from '@workday-core/components/dialog';
import { DialogBody } from '@workday-core/components/dialog/DialogHeader';
import { useEffect, useState } from 'react';
import {
  type PasswordAuditEvent,
  PasswordClient,
  type PasswordEntry,
} from '../../clients/PasswordClient';
import { apiErrorMessage } from '../../clients/util/ApiErrorMessage';
import { PASSWORD_FORM_ID, PasswordForm } from './PasswordForm';
import { PasswordHistory } from './PasswordHistory';
import {
  type PasswordFormValues,
  toPasswordFormValues,
  toPasswordRequest,
} from './schema';

type PasswordDialogProps = {
  open: boolean;
  /** Code of the password to change; leave out to add a new one. */
  code?: string;
  /** Whether the user may delete what others shared. */
  admin: boolean;
  onClose: () => void;
};

export function PasswordDialog({
  open,
  code,
  admin,
  onClose,
}: PasswordDialogProps) {
  const [entry, setEntry] = useState<PasswordEntry | null>(null);
  const [formValue, setFormValue] = useState<PasswordFormValues | undefined>();
  const [history, setHistory] = useState<PasswordAuditEvent[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [deleteOpen, setDeleteOpen] = useState(false);

  // The opened secrets only live while the dialog is open
  useEffect(() => {
    setError(null);
    setEntry(null);
    setFormValue(undefined);
    setHistory([]);
    if (!open || !code) return;
    let current = true;
    Promise.all([PasswordClient.get(code), PasswordClient.secret(code)])
      .then(([loaded, secret]) => {
        if (!current) return;
        setEntry(loaded);
        setFormValue(toPasswordFormValues(loaded, secret));
        // After the secret, so the trail shows this look at the password too
        return PasswordClient.audit(code).then(
          (events) => current && setHistory(events),
        );
      })
      .catch((err) =>
        setError(apiErrorMessage(err, 'The password could not be opened')),
      );
    return () => {
      current = false;
    };
  }, [open, code]);

  const handleSubmit = (values: PasswordFormValues) => {
    setError(null);
    const body = toPasswordRequest(values);
    const request = code
      ? PasswordClient.put(code, body)
      : PasswordClient.post(body);
    request
      .then(() => onClose())
      .catch((err) =>
        setError(apiErrorMessage(err, 'The password could not be saved')),
      );
  };

  const handleDelete = () => {
    if (!code) return;
    PasswordClient.delete(code)
      .then(() => {
        setDeleteOpen(false);
        onClose();
      })
      .catch((err) => {
        setDeleteOpen(false);
        setError(apiErrorMessage(err, 'The password could not be deleted'));
      });
  };

  const mine = !code || entry?.mine === true;
  const loaded = !code || formValue != null;

  return (
    <>
      <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
        <DialogHeader
          icon={<KeyIcon />}
          headline={code ? 'Edit password' : 'Add a password'}
          subheadline="The login for a website, with its two-factor authentication"
          onClose={onClose}
        />
        <DialogBody>
          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}
          {loaded && (
            <PasswordForm
              value={formValue}
              hasOtp={entry?.hasOtp === true}
              canShare={mine}
              onSubmit={handleSubmit}
            />
          )}
          {history.length > 0 && <PasswordHistory events={history} />}
        </DialogBody>
        <Divider />
        <DialogFooter
          formId={PASSWORD_FORM_ID}
          onClose={onClose}
          onDelete={
            code && entry && (mine || admin)
              ? () => setDeleteOpen(true)
              : undefined
          }
          disableEdit={!loaded}
        />
      </Dialog>
      <ConfirmDialog
        open={deleteOpen}
        onConfirm={handleDelete}
        onClose={() => setDeleteOpen(false)}
      >
        <Typography>
          Are you sure you would like to delete the password &apos;
          {entry?.name}&apos;?
          {entry?.shared && ' Everyone it is shared with loses it too.'}
        </Typography>
      </ConfirmDialog>
    </>
  );
}
