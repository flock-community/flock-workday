import { useState } from 'react';
import type { Person } from '../../clients/PersonClient';
import { UnassignedHoursDialog } from './UnassignedHoursDialog';
import { UnassignedHoursList } from './UnassignedHoursList';

type UnassignedHoursFeatureProps = {
  person: Person;
};

export function UnassignedHoursFeature({
  person,
}: UnassignedHoursFeatureProps) {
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

  return (
    <>
      <UnassignedHoursList
        personId={person.uuid}
        refresh={refresh}
        onClickRow={(item) => openDialog(item.code)}
        onClickAdd={() => openDialog()}
      />
      <UnassignedHoursDialog
        open={open}
        code={code}
        person={person}
        onComplete={handleComplete}
        onClose={() => setOpen(false)}
      />
    </>
  );
}
