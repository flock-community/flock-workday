import Grid from '@mui/material/Grid';
import { Field, Form, Formik } from 'formik';
import { TextField } from 'formik-mui';
import type { Job } from '../../clients/JobClient';
import { ClientSelectorField } from '../../components/fields/ClientSelectorField';
import { DatePickerField } from '../../components/fields/DatePickerField';
import { DateTimePickerField } from '../../components/fields/DateTimePickerField';
import { JobLinkField } from './JobLinkField';
import {
  jobAssignmentLink,
  jobCvLink,
  loadAssignmentLinks,
  loadCvLinks,
} from './links';
import { JOB_FORM_SCHEMA, type JobFormValues } from './schema';

export const JOB_FORM_ID = 'job-form';

type JobFormProps = {
  /** The job that is edited; none for a new one. */
  job?: Job | null;
  value?: JobFormValues;
  onSubmit: (values: JobFormValues) => void;
};

export function JobForm({ job, value, onSubmit }: JobFormProps) {
  const handleSubmit = (values: JobFormValues, { setSubmitting }) => {
    onSubmit(JOB_FORM_SCHEMA.cast(values) as JobFormValues);
    setSubmitting(false);
  };

  const initialValues = { ...JOB_FORM_SCHEMA.getDefault(), ...value };

  return (
    <Formik
      enableReinitialize
      initialValues={{ ...initialValues, rate: initialValues.rate ?? '' }}
      validationSchema={JOB_FORM_SCHEMA}
      onSubmit={handleSubmit}
    >
      <Form id={JOB_FORM_ID}>
        <Grid container spacing={2}>
          <Grid size={{ xs: 12 }}>
            <Field
              name="title"
              type="text"
              label="Title"
              fullWidth
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 8 }}>
            <ClientSelectorField name="clientCode" label="Client" fullWidth />
          </Grid>
          <Grid size={{ xs: 12, sm: 4 }}>
            <Field
              name="reference"
              type="text"
              label="Reference"
              fullWidth
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12 }}>
            <Field
              name="description"
              type="text"
              label="Description"
              fullWidth
              multiline
              minRows={4}
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <DatePickerField name="startDate" label="Start date" />
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <DatePickerField name="endDate" label="End date" />
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <Field
              name="rate"
              type="number"
              label="Rate"
              fullWidth
              inputProps={{ min: 0, step: 'any' }}
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <DateTimePickerField name="deadline" label="Deadline" />
          </Grid>
          <Grid size={{ xs: 12 }}>
            <JobLinkField
              name="cvCode"
              label="CV"
              current={job?.cv && jobCvLink(job.cv)}
              load={loadCvLinks}
            />
          </Grid>
          <Grid size={{ xs: 12 }}>
            <JobLinkField
              name="assignmentCode"
              label="Assignment"
              current={job?.assignment && jobAssignmentLink(job.assignment)}
              load={loadAssignmentLinks}
            />
          </Grid>
        </Grid>
      </Form>
    </Formik>
  );
}
