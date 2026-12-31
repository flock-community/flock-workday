import Grid from '@mui/material/Grid';
import { Field, Form, Formik } from 'formik';
import { TextField } from 'formik-mui';
import { ClientSelectorField } from '../../components/fields/ClientSelectorField';
import { DatePickerField } from '../../components/fields/DatePickerField';
import { DateTimePickerField } from '../../components/fields/DateTimePickerField';
import { JOB_FORM_SCHEMA, type JobFormValues } from './schema';

export const JOB_FORM_ID = 'job-form';

type JobFormProps = {
  value?: JobFormValues;
  onSubmit: (values: JobFormValues) => void;
};

export function JobForm({ value, onSubmit }: JobFormProps) {
  const handleSubmit = (values: JobFormValues, { setSubmitting }) => {
    onSubmit(JOB_FORM_SCHEMA.cast(values) as JobFormValues);
    setSubmitting(false);
  };

  const initialValues = { ...JOB_FORM_SCHEMA.getDefault(), ...value };

  return (
    <Formik
      enableReinitialize
      initialValues={{
        ...initialValues,
        rateMin: initialValues.rateMin ?? '',
        rateMax: initialValues.rateMax ?? '',
      }}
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
              name="rateMin"
              type="number"
              label="Minimum rate"
              fullWidth
              inputProps={{ min: 0, step: 'any' }}
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <Field
              name="rateMax"
              type="number"
              label="Maximum rate"
              fullWidth
              inputProps={{ min: 0, step: 'any' }}
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12 }}>
            <DateTimePickerField name="deadline" label="Deadline" />
          </Grid>
        </Grid>
      </Form>
    </Formik>
  );
}
