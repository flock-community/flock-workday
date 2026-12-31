import type { Job } from '../../clients/JobClient';

/** The rate of a job as text: a range, one amount, or only its lowest or highest; null when not known. */
export const formatRate = ({
  rateMin,
  rateMax,
}: Pick<Job, 'rateMin' | 'rateMax'>): string | null => {
  if (rateMin == null && rateMax == null) return null;
  if (rateMin == null) return `up to ${rateMax}`;
  if (rateMax == null) return `from ${rateMin}`;
  return rateMin === rateMax ? `${rateMin}` : `${rateMin} – ${rateMax}`;
};
