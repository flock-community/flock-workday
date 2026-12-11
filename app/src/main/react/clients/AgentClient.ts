import { ResourceClient } from '@workday-core';
import type { AigenticAgent } from '../wirespec/model';

export type { AigenticAgent };

/** The agents there are; the owner of a password chooses which of them may log in with it. */
const findAll = (): Promise<AigenticAgent[]> =>
  ResourceClient<AigenticAgent[], never>('/api')
    .get('agents')
    .then((res) => res.body);

export const AgentClient = {
  findAll,
};
