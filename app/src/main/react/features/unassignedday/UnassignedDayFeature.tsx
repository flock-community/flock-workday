import { useState } from 'react';
import type { Person } from '../../clients/PersonClient';
import {
  type UnassignedDay,
  UnassignedDayClient,
} from '../../clients/UnassignedDayClient';
import type { UnassignedDayStatus } from '../../wirespec/model';
import { UnassignedDayDialog } from './UnassignedDayDialog';
import { UnassignedDayList } from './UnassignedDayList';

type UnassignedDayFeatureProps = {
  person: Person;
};

export function UnassignedDayFeature({ person }: UnassignedDayFeatureProps) {
  const [refresh, setRefresh] = useState(false);
  const [open, setOpen] = useState(false);
  const [code, setCode] = useState<string>();

  const openDialog = (code?: string) => {
    setCode(code);
    setOpen(true);
  };

  const handleComplete = () => {
    setRefresh(!refresh);
    setOpen(false);
  };

  const handleStatusChange = (
    status: UnassignedDayStatus,
    item: UnassignedDay,
  ) =>
    UnassignedDayClient.putStatus(item, status).then(() =>
      setRefresh(!refresh),
    );

  return (
    <>
      <UnassignedDayList
        personId={person.uuid}
        refresh={refresh}
        onClickRow={(item) => openDialog(item.code)}
        onClickStatus={handleStatusChange}
        onClickAdd={() => openDialog()}
      />
      <UnassignedDayDialog
        open={open}
        code={code}
        person={person}
        onComplete={handleComplete}
        onClose={() => setOpen(false)}
      />
    </>
  );
}
