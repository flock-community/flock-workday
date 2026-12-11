import {
  Card,
  CardContent,
  CardHeader,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
} from '@mui/material';
import Table from '@mui/material/Table';
import TableRow from '@mui/material/TableRow';
import Typography from '@mui/material/Typography';
import { AlignedLoader } from '@workday-core/components/AlignedLoader';
import type {
  PersonEvent,
  PersonEventType,
} from '../../clients/PersonEventClient';
import { useClientPagination } from '../../hooks/PaginationHook';
import { FlockPagination } from '../pagination/FlockPagination';

const PERSON_EVENT_PAGE_SIZE = 10;

type PersonEventsProps = {
  withinNWeeks: number;
  personEvents?: PersonEvent[];
};

export default function PersonEvents({
  withinNWeeks,
  personEvents,
}: PersonEventsProps) {
  const { pageItems, paginationProps } = useClientPagination(
    personEvents,
    PERSON_EVENT_PAGE_SIZE,
  );

  const noContent = (
    <Typography color="text.secondary">
      No person events within {withinNWeeks} weeks
    </Typography>
  );

  const renderEventType = (eventType: PersonEventType) => {
    switch (eventType) {
      case 'BIRTHDAY':
        return 'Birthday';
      case 'JOIN_DAY':
        return 'Join day';
      default:
        throw Error(`Unknown event type: ${eventType}`);
    }
  };

  const renderPersonEvent = (personEvent: PersonEvent) => (
    <TableRow
      key={`${personEvent.person.uuid}-${personEvent.eventType}-${personEvent.eventDate.format('YYYY-MM-DD')}`}
    >
      <TableCell>{personEvent.person.fullName}</TableCell>
      <TableCell>{renderEventType(personEvent.eventType)}</TableCell>
      <TableCell>{personEvent.eventDate.format('DD-MM-YYYY')}</TableCell>
    </TableRow>
  );

  const table = (
    <TableContainer>
      <Table>
        <TableHead>
          <TableRow>
            <TableCell />
            <TableCell>Type</TableCell>
            <TableCell>Date</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>{pageItems.map(renderPersonEvent)}</TableBody>
      </Table>
      <FlockPagination {...paginationProps} />
    </TableContainer>
  );

  return (
    <Card variant="outlined" sx={{ borderRadius: '14px' }}>
      <CardHeader title={`Person events within ${withinNWeeks} weeks`} />
      <CardContent>
        {personEvents === undefined ? (
          <AlignedLoader />
        ) : personEvents.length > 0 ? (
          table
        ) : (
          noContent
        )}
      </CardContent>
    </Card>
  );
}
