import AddIcon from '@mui/icons-material/Add';
import { Button } from '@mui/material';
import { DataTable } from '@workday-core/components/DataTable';
import { useEffect, useState } from 'react';
import {
  UNASSIGNED_DAY_PAGE_SIZE,
  type UnassignedDay,
  UnassignedDayClient,
} from '../../clients/UnassignedDayClient';
import { DayListItem } from '../../components/DayListItem';
import { FlockPagination } from '../../components/pagination/FlockPagination';
import { TableCard } from '../../components/TableCard';
import type { DayProps } from '../../types';
import type { UnassignedDayStatus } from '../../wirespec/model';

type UnassignedDayListProps = {
  personId: string;
  refresh: boolean;
  onClickRow: (item: UnassignedDay) => void;
  onClickStatus: (status: UnassignedDayStatus, item: UnassignedDay) => void;
  onClickAdd: () => void;
};

export function UnassignedDayList({
  personId,
  refresh,
  onClickRow,
  onClickStatus,
  onClickAdd,
}: Readonly<UnassignedDayListProps>) {
  const [list, setList] = useState<UnassignedDay[]>([]);
  const [page, setPage] = useState(0);
  const [count, setCount] = useState(0);
  const [loading, setLoading] = useState(true);

  // biome-ignore lint/correctness/useExhaustiveDependencies: another person starts at the first page
  useEffect(() => setPage(0), [personId]);

  // biome-ignore lint/correctness/useExhaustiveDependencies: refresh reloads the list when the parent changes it
  useEffect(() => {
    let cancel = false;
    setLoading(true);
    UnassignedDayClient.findAllByPersonId(personId, page).then((res) => {
      if (cancel) return;
      setList(res.list);
      setCount(res.count);
      setLoading(false);
    });
    return () => {
      cancel = true;
    };
  }, [refresh, personId, page]);

  const renderRow = (item: UnassignedDay) => (
    <DayListItem
      key={item.code}
      value={item as unknown as DayProps}
      onClick={() => onClickRow(item)}
      onClickStatus={(status) =>
        onClickStatus(status as UnassignedDayStatus, item)
      }
      hasAuthority={'UnassignedDayAuthority.ADMIN'}
    />
  );

  return (
    <>
      <TableCard
        title="Unassigned"
        action={
          <Button startIcon={<AddIcon />} onClick={onClickAdd}>
            Add
          </Button>
        }
        loading={loading}
      >
        <DataTable
          columns={[
            { header: 'Description' },
            { header: 'From' },
            { header: 'To' },
            { header: 'Days', align: 'right' },
            { header: 'Hours', align: 'right' },
            { header: 'Status' },
            {},
          ]}
          items={list}
          renderRow={renderRow}
          emptyMessage="Nothing unassigned"
        />
      </TableCard>
      <FlockPagination
        currentPage={page + 1}
        numberOfItems={count}
        itemsPerPage={UNASSIGNED_DAY_PAGE_SIZE}
        changePageCb={setPage}
      />
    </>
  );
}
