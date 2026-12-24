import type { Person } from '../../clients/PersonClient';
import PersonLayout from '../../components/layouts/PersonLayout';
import { UnassignedHoursFeature } from './UnassignedHoursFeature';

export default function UnassignedHoursPage() {
  return (
    <PersonLayout requireAuthority={'UnassignedHoursAuthority.ADMIN'}>
      {(person: Person) => <UnassignedHoursFeature person={person} />}
    </PersonLayout>
  );
}
