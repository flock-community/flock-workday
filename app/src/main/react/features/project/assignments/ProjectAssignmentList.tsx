import { TableBody, TableCell, TableHead } from '@mui/material';
import Table from '@mui/material/Table';
import TableRow from '@mui/material/TableRow';
import Typography from '@mui/material/Typography';
import { useEffect, useState } from 'react';
import {
  type Assignment,
  AssignmentClient,
} from '../../../clients/AssignmentClient';
import { FlockPagination } from '../../../components/pagination/FlockPagination';
import { useClientPagination } from '../../../hooks/PaginationHook';
import ProjectAssignmentListItem from './ProjectAssignmentListItem';

const ASSIGNMENT_PAGE_SIZE = 10;

export default function ProjectAssignmentList({ project }) {
  const [assignments, setAssignments] = useState<Assignment[]>([]);
  const { pageItems, paginationProps } = useClientPagination(
    assignments,
    ASSIGNMENT_PAGE_SIZE,
  );

  useEffect(() => {
    AssignmentClient.findAllByProject(project).then((res) =>
      setAssignments(res ? res : []),
    );
  }, [project]);

  function renderAssignment(assignment) {
    return (
      <ProjectAssignmentListItem
        key={assignment.code}
        assignment={assignment}
      />
    );
  }

  if (assignments.length === 0) {
    return <Typography>No assignments for this project</Typography>;
  }

  return (
    <>
      <Table size="small">
        <TableHead>
          <TableRow>
            <TableCell>Name</TableCell>
            <TableCell>Role</TableCell>
            <TableCell>Hours / week</TableCell>
            <TableCell>Hourly rate</TableCell>
            <TableCell>From</TableCell>
            <TableCell>To</TableCell>
            <TableCell>Total hours</TableCell>
            <TableCell>Total costs</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>{pageItems.map(renderAssignment)}</TableBody>
      </Table>
      <FlockPagination {...paginationProps} />
    </>
  );
}
