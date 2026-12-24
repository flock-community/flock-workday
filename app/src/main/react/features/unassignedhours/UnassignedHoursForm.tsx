import Grid from '@mui/material/Grid';
import dayjs, { type Dayjs } from 'dayjs';
import { Field, Form, Formik } from 'formik';
import { TextField } from 'formik-mui';
import * as Yup from 'yup';
import { DatePickerField } from '../../components/fields/DatePickerField';
import { PeriodInputField } from '../../components/fields/PeriodInputField';

export const UNASSIGNED_HOURS_FORM_ID = 'unassigned-hours-form';

export type UnassignedHoursFormValues = {
  description: string;
  from: Dayjs;
  to: Dayjs;
  days: number[] | null;
};

export const schemaUnassignedHoursForm = Yup.object().shape({
  description: Yup.string().max(255).default(''),
  from: Yup.mixed<Dayjs>()
    .required('From date is required')
    .default(() => dayjs()),
  to: Yup.mixed<Dayjs>()
    .required('To date is required')
    .default(() => dayjs()),
  days: Yup.array().default([8]).nullable(),
});

type UnassignedHoursFormProps = {
  value: UnassignedHoursFormValues;
  onSubmit: (value: UnassignedHoursFormValues) => void;
};

export function UnassignedHoursForm({
  value,
  onSubmit,
}: UnassignedHoursFormProps) {
  return (
    <Formik
      enableReinitialize
      initialValues={value}
      onSubmit={onSubmit}
      validationSchema={schemaUnassignedHoursForm}
    >
      {({ values }) => (
        <Form id={UNASSIGNED_HOURS_FORM_ID}>
          <Grid container spacing={1}>
            <Grid size={{ xs: 12 }}>
              <Field
                name="description"
                type="text"
                label="Description"
                component={TextField}
                fullWidth
              />
            </Grid>
            <Grid size={{ xs: 6 }}>
              <DatePickerField name="from" label="From" maxDate={values.to} />
            </Grid>
            <Grid size={{ xs: 6 }}>
              <DatePickerField name="to" label="To" minDate={values.from} />
            </Grid>
            <Grid size={{ xs: 12 }}>
              <PeriodInputField name="days" from={values.from} to={values.to} />
            </Grid>
          </Grid>
        </Form>
      )}
    </Formik>
  );
}
