import { DateTimePicker, type DateTimePickerProps } from '@mui/x-date-pickers';
import type { Dayjs } from 'dayjs';
import { Field } from 'formik';
import { DMY_DATE_TIME } from '../../clients/util/DateFormats';

type DateTimePickerFieldProps = Omit<
  DateTimePickerProps<Dayjs>,
  'value' | 'onChange'
> & {
  name: string;
};

/** A date with a time of day (24 hours, to the minute), in the time zone of the browser. */
export const DateTimePickerField = ({
  name,
  label,
  format,
  ...slotProps
}: DateTimePickerFieldProps) => {
  return (
    <Field name={name}>
      {({ field: { value }, form: { setFieldValue, isSubmitting } }) => (
        <DateTimePicker
          label={label}
          value={value || null}
          format={DMY_DATE_TIME}
          ampm={false}
          onChange={(it) => {
            setFieldValue(name, it?.startOf('minute') ?? null);
          }}
          disabled={isSubmitting}
          slotProps={{
            ...slotProps,
            textField: {
              fullWidth: true,
            },
          }}
        />
      )}
    </Field>
  );
};
