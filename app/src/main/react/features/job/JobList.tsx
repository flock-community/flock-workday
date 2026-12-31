import AddIcon from '@mui/icons-material/Add';
import { Box, Button, TableCell, TableRow, Typography } from '@mui/material';
import { DataTable } from '@workday-core/components/DataTable';
import { useEffect, useState } from 'react';
import { JOB_PAGE_SIZE, type Job, JobClient } from '../../clients/JobClient';
import { DMY_DATE, DMY_DATE_TIME } from '../../clients/util/DateFormats';
import { FlockPagination } from '../../components/pagination/FlockPagination';
import { TableCard } from '../../components/TableCard';
import { formatRate } from './format';

type JobListProps = {
  refresh?: boolean;
  onItemClick?: (item: Job) => void;
  onClickAdd?: () => void;
};

const Unknown = () => (
  <Typography variant="body2" color="text.secondary">
    Unknown
  </Typography>
);

export function JobList({ refresh, onItemClick, onClickAdd }: JobListProps) {
  const [list, setList] = useState<Job[]>([]);
  const [page, setPage] = useState(0);
  const [count, setCount] = useState(0);
  const [loading, setLoading] = useState(true);

  // biome-ignore lint/correctness/useExhaustiveDependencies: refresh needs to be in dependencies to trigger reloads when parent changes it
  useEffect(() => {
    setLoading(true);
    JobClient.findAllByPage({
      page,
      size: JOB_PAGE_SIZE,
      // Newest first; the oldest jobs have no creation date, so they go by id.
      // Encoded, because the backend drops what follows a plain comma.
      sort: encodeURIComponent('createdAt,desc,id,desc'),
    }).then((res) => {
      setList(res.list);
      setCount(res.count);
      setLoading(false);
    });
  }, [refresh, page]);

  const handleItem = (it: Job) => () => onItemClick?.(it);

  return (
    <Box>
      <TableCard
        title="Jobs"
        action={
          <Button startIcon={<AddIcon />} onClick={onClickAdd}>
            Add
          </Button>
        }
        loading={loading}
      >
        <DataTable
          columns={[
            { header: 'Title' },
            { header: 'Created' },
            { header: 'Client' },
            { header: 'Reference' },
            { header: 'Deadline' },
            { header: 'Start' },
            { header: 'End' },
            { header: 'Rate', align: 'right' },
          ]}
          items={list}
          renderRow={(it) => (
            <TableRow
              key={`jobs-${it.code}`}
              hover
              sx={{ cursor: 'pointer' }}
              onClick={handleItem(it)}
            >
              <TableCell>
                {it.title}
                <Typography
                  variant="body2"
                  color="text.secondary"
                  noWrap
                  sx={{ maxWidth: '24ch' }}
                >
                  {it.description}
                </Typography>
              </TableCell>
              <TableCell>
                {it.createdAt ? it.createdAt.format(DMY_DATE) : <Unknown />}
              </TableCell>
              <TableCell>{it.client ? it.client.name : <Unknown />}</TableCell>
              <TableCell>{it.reference ?? <Unknown />}</TableCell>
              <TableCell>
                {it.deadline ? it.deadline.format(DMY_DATE_TIME) : <Unknown />}
              </TableCell>
              <TableCell>
                {it.startDate ? it.startDate.format(DMY_DATE) : <Unknown />}
              </TableCell>
              <TableCell>
                {it.endDate ? it.endDate.format(DMY_DATE) : <Unknown />}
              </TableCell>
              <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                {formatRate(it) ?? <Unknown />}
              </TableCell>
            </TableRow>
          )}
          emptyMessage="No jobs"
        />
      </TableCard>
      <FlockPagination
        currentPage={page + 1}
        numberOfItems={count}
        itemsPerPage={JOB_PAGE_SIZE}
        changePageCb={setPage}
      />
    </Box>
  );
}
