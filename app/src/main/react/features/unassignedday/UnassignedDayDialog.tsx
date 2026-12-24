import HourglassEmptyIcon from '@mui/icons-material/HourglassEmpty';
import { Dialog, Divider } from '@mui/material';
import Typography from '@mui/material/Typography';
import { ConfirmDialog } from '@workday-core/components/ConfirmDialog';
import { DialogFooter, DialogHeader } from '@workday-core/components/dialog';
import { DialogBody } from '@workday-core/components/dialog/DialogHeader';
import UserAuthorityUtil from '@workday-user/user_utils/UserAuthorityUtil';
import { useEffect, useState } from 'react';
import type { Person } from '../../clients/PersonClient';
import { UnassignedDayClient } from '../../clients/UnassignedDayClient';
import { ISO_8601_DATE } from '../../clients/util/DateFormats';
import {
  schemaUnassignedDayForm,
  UNASSIGNED_DAY_FORM_ID,
  UnassignedDayForm,
  type UnassignedDayFormValues,
} from './UnassignedDayForm';

type UnassignedDayDialogProps = {
  open: boolean;
  /** The unassigned day to edit; left out to add a new one. */
  code?: string;
  person: Person;
  onComplete: () => void;
  onClose: () => void;
};

export function UnassignedDayDialog({
  open,
  code,
  person,
  onComplete,
  onClose,
}: UnassignedDayDialogProps) {
  const [openDelete, setOpenDelete] = useState(false);
  const [state, setState] = useState<UnassignedDayFormValues>();

  useEffect(() => {
    if (!open) return;
    setState(undefined);
    if (code) {
      UnassignedDayClient.get(code).then((res) =>
        setState({
          description: res.description ?? '',
          status: res.status,
          from: res.from,
          to: res.to,
          days: res.days ?? null,
        }),
      );
    } else {
      setState(schemaUnassignedDayForm.getDefault());
    }
  }, [code, open]);

  const handleSubmit = (it: UnassignedDayFormValues) => {
    const days = (it.days ?? []).map((hours) => Number(hours) || 0);
    const body = {
      description: it.description,
      status: it.status,
      from: it.from.format(ISO_8601_DATE),
      to: it.to.format(ISO_8601_DATE),
      days,
      hours: days.reduce((acc, cur) => acc + cur, 0),
      personId: person.uuid,
    };
    const request = code
      ? UnassignedDayClient.put(code, body)
      : UnassignedDayClient.post(body);
    request.then(onComplete);
  };

  const handleDelete = () => {
    UnassignedDayClient.delete(code).then(() => {
      setOpenDelete(false);
      onComplete();
    });
  };

  // Once approved or rejected, only an admin can still change them
  const locked =
    !UserAuthorityUtil.hasAuthority('UnassignedDayAuthority.ADMIN') &&
    state?.status !== 'REQUESTED';

  return (
    <>
      <Dialog open={open} onClose={onClose} maxWidth="lg" fullWidth>
        <DialogHeader
          icon={<HourglassEmptyIcon />}
          headline={`${code ? 'Edit' : 'Add'} unassigned | ${person.fullName}`}
          subheadline="Hours that went to no assignment and are no leave or sickness either, such as the time between two jobs."
          onClose={onClose}
        />
        <DialogBody>
          {state && <UnassignedDayForm value={state} onSubmit={handleSubmit} />}
        </DialogBody>
        <Divider />
        <DialogFooter
          formId={UNASSIGNED_DAY_FORM_ID}
          onClose={onClose}
          onDelete={() => setOpenDelete(true)}
          disableDelete={!code || locked}
          disableEdit={locked}
        />
      </Dialog>
      <ConfirmDialog
        open={openDelete}
        onClose={() => setOpenDelete(false)}
        onConfirm={handleDelete}
      >
        <Typography>
          Are you sure you want to remove this unassigned entry?
        </Typography>
      </ConfirmDialog>
    </>
  );
}
