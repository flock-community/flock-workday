import Visibility from '@mui/icons-material/Visibility';
import VisibilityOff from '@mui/icons-material/VisibilityOff';
import {
  FormControl,
  FormHelperText,
  IconButton,
  InputAdornment,
  TextField as MuiTextField,
  Tooltip,
} from '@mui/material';
import Grid from '@mui/material/Grid';
import { Field, Form, Formik, useField, useFormikContext } from 'formik';
import { CheckboxWithLabel, TextField } from 'formik-mui';
import { useState } from 'react';
import { PASSWORD_FORM_SCHEMA, type PasswordFormValues } from './schema';

export const PASSWORD_FORM_ID = 'password-form';

type PasswordFormProps = {
  value?: PasswordFormValues;
  /** Whether the entry already has two-factor authentication set up. */
  hasOtp: boolean;
  /** Only the owner decides who else sees an entry. */
  canShare: boolean;
  onSubmit: (values: PasswordFormValues) => void;
};

/** The password itself: hidden until someone asks to see it, and never offered to the browser to remember as its own. */
function SecretField() {
  const [field, meta] = useField<string>('password');
  const [visible, setVisible] = useState(false);
  const error = meta.touched && meta.error ? meta.error : undefined;
  return (
    <MuiTextField
      {...field}
      id="password-entry-password"
      label="Password"
      type={visible ? 'text' : 'password'}
      fullWidth
      autoComplete="new-password"
      error={error != null}
      helperText={error}
      slotProps={{
        htmlInput: { spellCheck: false, style: { fontFamily: 'monospace' } },
        input: {
          endAdornment: (
            <InputAdornment position="end">
              <Tooltip title={visible ? 'Hide password' : 'Show password'}>
                <IconButton
                  aria-label={visible ? 'Hide password' : 'Show password'}
                  onClick={() => setVisible(!visible)}
                  edge="end"
                >
                  {visible ? <VisibilityOff /> : <Visibility />}
                </IconButton>
              </Tooltip>
            </InputAdornment>
          ),
        },
      }}
    />
  );
}

function OtpFields({ hasOtp }: { hasOtp: boolean }) {
  const { values } = useFormikContext<PasswordFormValues>();
  return (
    <>
      <Grid size={{ xs: 12 }}>
        <Field
          name="otp"
          type="text"
          label={
            hasOtp
              ? 'New two-factor authentication key'
              : 'Two-factor authentication key'
          }
          fullWidth
          autoComplete="off"
          disabled={values.removeOtp}
          helperText={
            hasOtp
              ? 'One-time codes are set up. Leave empty to keep them.'
              : 'Optional. The key or otpauth:// address the website shows when you set up an authenticator app.'
          }
          component={TextField}
        />
      </Grid>
      {hasOtp && (
        <Grid size={{ xs: 12 }}>
          <FormControl fullWidth>
            <Field
              name="removeOtp"
              type="checkbox"
              Label={{ label: 'Remove two-factor authentication' }}
              component={CheckboxWithLabel}
            />
          </FormControl>
        </Grid>
      )}
    </>
  );
}

export function PasswordForm({
  value,
  hasOtp,
  canShare,
  onSubmit,
}: PasswordFormProps) {
  const handleSubmit = (values: PasswordFormValues, { setSubmitting }) => {
    // Cast trims the readable fields; the password goes as it was typed
    onSubmit({
      ...(PASSWORD_FORM_SCHEMA.cast(values) as PasswordFormValues),
      password: values.password,
    });
    setSubmitting(false);
  };

  return (
    <Formik
      enableReinitialize
      initialValues={{ ...PASSWORD_FORM_SCHEMA.getDefault(), ...value }}
      validationSchema={PASSWORD_FORM_SCHEMA}
      onSubmit={handleSubmit}
    >
      <Form id={PASSWORD_FORM_ID} autoComplete="off">
        <Grid container spacing={2}>
          <Grid size={{ xs: 12 }}>
            <Field
              name="name"
              type="text"
              label="Name"
              fullWidth
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12 }}>
            <Field
              name="url"
              type="text"
              label="Website"
              placeholder="https://"
              fullWidth
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12 }}>
            <Field
              name="username"
              type="text"
              label="Username"
              fullWidth
              autoComplete="off"
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12 }}>
            <SecretField />
          </Grid>
          <OtpFields hasOtp={hasOtp} />
          <Grid size={{ xs: 12 }}>
            <Field
              name="notes"
              type="text"
              label="Notes"
              fullWidth
              multiline
              minRows={2}
              helperText="Stored encrypted, like the password. For recovery codes and the like."
              component={TextField}
            />
          </Grid>
          <Grid size={{ xs: 12 }}>
            <FormControl fullWidth>
              <Field
                name="shared"
                type="checkbox"
                disabled={!canShare}
                Label={{ label: 'Share with everyone who uses the passwords' }}
                component={CheckboxWithLabel}
              />
              <FormHelperText sx={{ ml: 0 }}>
                {canShare
                  ? 'Without this, only you can see and use this password.'
                  : 'Only the person who added this password can stop sharing it.'}
              </FormHelperText>
            </FormControl>
          </Grid>
        </Grid>
      </Form>
    </Formik>
  );
}
