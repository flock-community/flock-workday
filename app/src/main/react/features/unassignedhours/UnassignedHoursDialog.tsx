import HourglassEmptyIcon from '@mui/icons-material/HourglassEmpty';
import { Dialog, Divider } from '@mui/material';
import Typography from '@mui/material/Typography';
import { ConfirmDialog } from '@workday-core/components/ConfirmDialog';
import { DialogFooter, DialogHeader } from '@workday-core/components/dialog';
import { DialogBody } from '@workday-core/components/dialog/DialogHeader';
import { useEffect, useState } from 'react';
import type { Person } from '../../clients/PersonClient';
import { UnassignedHoursClient } from '../../clients/UnassignedHoursClient';
import { ISO_8601_DATE } from '../../clients/util/DateFormats';
import {
  schemaUnassignedHoursForm,
  UNASSIGNED_HOURS_FORM_ID,
  UnassignedHoursForm,
  type UnassignedHoursFormValues,
} from './UnassignedHoursForm';

type UnassignedHoursDialogProps = {
  open: boolean;
  /** The unassigned hours to edit; left out to add new ones. */
  code?: string;
  person: Person;
  onComplete: () => void;
  onClose: () => void;
};

export function UnassignedHoursDialog({
  open,
  code,
  person,
  onComplete,
  onClose,
}: UnassignedHoursDialogProps) {
  const [openDelete, setOpenDelete] = useState(false);
  const [state, setState] = useState<UnassignedHoursFormValues>();

  useEffect(() => {
    if (!open) return;
    setState(undefined);
    if (code) {
      UnassignedHoursClient.get(code).then((res) =>
        setState({
          description: res.description ?? '',
          from: res.from,
          to: res.to,
          days: res.days ?? null,
        }),
      );
    } else {
      setState(schemaUnassignedHoursForm.getDefault());
    }
  }, [code, open]);

  const handleSubmit = (it: UnassignedHoursFormValues) => {
    const days = (it.days ?? []).map((hours) => Number(hours) || 0);
    const body = {
      description: it.description,
      from: it.from.format(ISO_8601_DATE),
      to: it.to.format(ISO_8601_DATE),
      days,
      hours: days.reduce((acc, cur) => acc + cur, 0),
      personId: person.uuid,
    };
    const request = code
      ? UnassignedHoursClient.put(code, body)
      : UnassignedHoursClient.post(body);
    request.then(onComplete);
  };

  const handleDelete = () => {
    UnassignedHoursClient.delete(code).then(() => {
      setOpenDelete(false);
      onComplete();
    });
  };

  return (
    <>
      <Dialog open={open} onClose={onClose} maxWidth="lg" fullWidth>
        <DialogHeader
          icon={<HourglassEmptyIcon />}
          headline={`${code ? 'Edit' : 'Add'} unassigned hours | ${person.fullName}`}
          subheadline="Hours that went to no assignment and are no leave or sickness either, such as the time between two jobs."
          onClose={onClose}
        />
        <DialogBody>
          {state && (
            <UnassignedHoursForm value={state} onSubmit={handleSubmit} />
          )}
        </DialogBody>
        <Divider />
        <DialogFooter
          formId={UNASSIGNED_HOURS_FORM_ID}
          onClose={onClose}
          onDelete={() => setOpenDelete(true)}
          disableDelete={!code}
        />
      </Dialog>
      <ConfirmDialog
        open={openDelete}
        onClose={() => setOpenDelete(false)}
        onConfirm={handleDelete}
      >
        <Typography>
          Are you sure you want to remove these unassigned hours?
        </Typography>
      </ConfirmDialog>
    </>
  );
}
