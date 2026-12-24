import AddIcon from '@mui/icons-material/Add';
import CreateIcon from '@mui/icons-material/Create';
import { Button, IconButton, TableCell, TableRow } from '@mui/material';
import { DataTable } from '@workday-core/components/DataTable';
import UserAuthorityUtil from '@workday-user/user_utils/UserAuthorityUtil';
import { useEffect, useState } from 'react';
import {
  UNASSIGNED_HOURS_PAGE_SIZE,
  type UnassignedHours,
  UnassignedHoursClient,
} from '../../clients/UnassignedHoursClient';
import { FlockPagination } from '../../components/pagination/FlockPagination';
import { TableCard } from '../../components/TableCard';

type UnassignedHoursListProps = {
  personId: string;
  refresh: boolean;
  onClickRow: (item: UnassignedHours) => void;
  onClickAdd: () => void;
};

export function UnassignedHoursList({
  personId,
  refresh,
  onClickRow,
  onClickAdd,
}: Readonly<UnassignedHoursListProps>) {
  const [list, setList] = useState<UnassignedHours[]>([]);
  const [page, setPage] = useState(0);
  const [count, setCount] = useState(0);
  const [loading, setLoading] = useState(true);
  // Only admins register these hours; everybody else just sees their own
  const isAdmin = UserAuthorityUtil.hasAuthority(
    'UnassignedHoursAuthority.ADMIN',
  );

  // biome-ignore lint/correctness/useExhaustiveDependencies: another person starts at the first page
  useEffect(() => setPage(0), [personId]);

  // biome-ignore lint/correctness/useExhaustiveDependencies: refresh reloads the list when the parent changes it
  useEffect(() => {
    let cancel = false;
    setLoading(true);
    UnassignedHoursClient.findAllByPersonId(personId, page).then((res) => {
      if (cancel) return;
      setList(res.list);
      setCount(res.count);
      setLoading(false);
    });
    return () => {
      cancel = true;
    };
  }, [refresh, personId, page]);

  const renderRow = (item: UnassignedHours) => (
    <TableRow key={item.code}>
      <TableCell>{item.description || 'empty'}</TableCell>
      <TableCell>{item.from.format('DD-MM-YYYY')}</TableCell>
      <TableCell>{item.to.format('DD-MM-YYYY')}</TableCell>
      <TableCell align="right">{item.hours}</TableCell>
      {isAdmin && (
        <TableCell align="right">
          <IconButton
            onClick={() => onClickRow(item)}
            size="small"
            aria-label="Edit unassigned hours"
          >
            <CreateIcon fontSize="small" />
          </IconButton>
        </TableCell>
      )}
    </TableRow>
  );

  return (
    <>
      <TableCard
        title="Unassigned hours"
        action={
          isAdmin ? (
            <Button startIcon={<AddIcon />} onClick={onClickAdd}>
              Add
            </Button>
          ) : undefined
        }
        loading={loading}
      >
        <DataTable
          columns={[
            { header: 'Description' },
            { header: 'From' },
            { header: 'To' },
            { header: 'Hours', align: 'right' },
            ...(isAdmin ? [{}] : []),
          ]}
          items={list}
          renderRow={renderRow}
          emptyMessage="No unassigned hours"
        />
      </TableCard>
      <FlockPagination
        currentPage={page + 1}
        numberOfItems={count}
        itemsPerPage={UNASSIGNED_HOURS_PAGE_SIZE}
        changePageCb={setPage}
      />
    </>
  );
}
