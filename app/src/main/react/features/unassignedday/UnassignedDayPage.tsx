import type { Person } from '../../clients/PersonClient';
import PersonLayout from '../../components/layouts/PersonLayout';
import { UnassignedDayFeature } from './UnassignedDayFeature';

export default function UnassignedDayPage() {
  return (
    <PersonLayout requireAuthority={'UnassignedDayAuthority.ADMIN'}>
      {(person: Person) => <UnassignedDayFeature person={person} />}
    </PersonLayout>
  );
}
