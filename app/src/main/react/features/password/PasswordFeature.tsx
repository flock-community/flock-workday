import { Box } from '@mui/material';
import { useState } from 'react';
import type { PasswordEntry } from '../../clients/PasswordClient';
import { useUserMe } from '../../hooks/UserMeHook';
import { PasswordDialog } from './PasswordDialog';
import { PasswordList } from './PasswordList';

type DialogState = {
  open: boolean;
  code?: string;
};

export function PasswordFeature() {
  const [user] = useUserMe();
  const [reload, setReload] = useState(false);
  const [dialog, setDialog] = useState<DialogState>({ open: false });

  const authorities = user?.authorities ?? [];
  const canWrite = authorities.includes('PasswordAuthority.WRITE');
  const admin = authorities.includes('PasswordAuthority.ADMIN');

  const handleAdd = () => setDialog({ open: true });

  const handleItem = (entry: PasswordEntry) =>
    setDialog({ open: true, code: entry.code });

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
      <PasswordList
        refresh={reload}
        canWrite={canWrite}
        onItemClick={handleItem}
        onClickAdd={handleAdd}
      />
      <PasswordDialog
        code={dialog.code}
        open={dialog.open}
        admin={admin}
        onClose={handleClose}
      />
    </Box>
  );
}
