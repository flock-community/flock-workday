import AddIcon from '@mui/icons-material/Add';
import { Button } from '@mui/material';
import Box from '@mui/material/Box';
import { DataTable } from '@workday-core/components/DataTable';
import { useEffect, useState } from 'react';
import { type Project, ProjectClient } from '../../clients/ProjectClient';
import { FlockPagination } from '../../components/pagination/FlockPagination';
import { TableCard } from '../../components/TableCard';
import { useClientPagination } from '../../hooks/PaginationHook';
import ProjectListItem from './ProjectListItem';

const PROJECT_PAGE_SIZE = 15;

export default function ProjectList({ editProject, refresh, onClickAdd }) {
  const [projects, setProjects] = useState<Project[]>([]);
  const [loading, setLoading] = useState(true);
  const { pageItems, paginationProps } = useClientPagination(
    projects,
    PROJECT_PAGE_SIZE,
  );

  // biome-ignore lint/correctness/useExhaustiveDependencies: refresh needs to be in dependencies to trigger reloads when parent changes it
  useEffect(() => {
    setLoading(true);
    ProjectClient.all().then((res) => {
      setProjects(res);
      setLoading(false);
    });
  }, [refresh]);

  function renderItem(item: Project) {
    return (
      <ProjectListItem
        key={item.code}
        project={item}
        editProject={editProject}
      />
    );
  }

  return (
    <Box>
      <TableCard
        title="Projects"
        action={
          <Button startIcon={<AddIcon />} onClick={onClickAdd}>
            Add
          </Button>
        }
        loading={loading}
      >
        <DataTable
          columns={[{}, { header: 'Project name' }, {}]}
          items={pageItems}
          renderRow={renderItem}
          emptyMessage="No projects"
          aria-label="collapsible table"
        />
      </TableCard>
      <FlockPagination {...paginationProps} />
    </Box>
  );
}
