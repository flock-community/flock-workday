import Grid from '@mui/material/Grid';
import UserAuthorityUtil from '@workday-user/user_utils/UserAuthorityUtil';
import dayjs, { type Dayjs } from 'dayjs';
import { Field, Form, Formik } from 'formik';
import { TextField } from 'formik-mui';
import * as Yup from 'yup';
import { DatePickerField } from '../../components/fields/DatePickerField';
import { PeriodInputField } from '../../components/fields/PeriodInputField';
import { StatusSelect } from '../../components/status/StatusSelect';
import type { UnassignedDayStatus } from '../../wirespec/model';

export const UNASSIGNED_DAY_FORM_ID = 'unassigned-day-form';

export type UnassignedDayFormValues = {
  description: string;
  status: UnassignedDayStatus;
  from: Dayjs;
  to: Dayjs;
  days: number[] | null;
};

export const schemaUnassignedDayForm = Yup.object().shape({
  description: Yup.string().max(255).default(''),
  status: Yup.mixed<UnassignedDayStatus>()
    .required('Field required')
    .default('REQUESTED'),
  from: Yup.mixed<Dayjs>()
    .required('From date is required')
    .default(() => dayjs()),
  to: Yup.mixed<Dayjs>()
    .required('To date is required')
    .default(() => dayjs()),
  days: Yup.array().default([8]).nullable(),
});

type UnassignedDayFormProps = {
  value: UnassignedDayFormValues;
  onSubmit: (value: UnassignedDayFormValues) => void;
};

export function UnassignedDayForm({ value, onSubmit }: UnassignedDayFormProps) {
  return (
    <Formik
      enableReinitialize
      initialValues={value}
      onSubmit={onSubmit}
      validationSchema={schemaUnassignedDayForm}
    >
      {({ values, setFieldValue }) => (
        <Form id={UNASSIGNED_DAY_FORM_ID}>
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
            <UserAuthorityUtil has={'UnassignedDayAuthority.ADMIN'}>
              <Grid size={{ xs: 12 }}>
                <StatusSelect
                  value={values.status}
                  onChange={(status) => setFieldValue('status', status)}
                />
              </Grid>
            </UserAuthorityUtil>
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
