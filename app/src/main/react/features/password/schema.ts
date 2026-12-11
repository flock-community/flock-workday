import { array, boolean, object, string } from 'yup';
import type {
  PasswordEntry,
  PasswordRequest,
  PasswordSecret,
} from '../../clients/PasswordClient';
import { validatePasswordEntryName } from '../../wirespec/model/PasswordEntryName';

export type PasswordFormValues = {
  name: string;
  url: string;
  username: string;
  password: string;
  /** The set-up key of two-factor authentication; '' keeps what the entry has. */
  otp: string;
  removeOtp: boolean;
  notes: string;
  shared: boolean;
  /** The keys of the agents that may log in with the entry. */
  agents: string[];
};

const BASE32_KEY = /^[A-Za-z2-7\s-]+=*$/;

/** A key typed in by hand (base32, often in groups) or the otpauth:// address behind the QR code. */
export const isOtpKey = (value: string): boolean => {
  const text = value.trim();
  if (/^otpauth:\/\//i.test(text)) {
    return /^otpauth:\/\/totp\//i.test(text) && /[?&]secret=[^&]+/i.test(text);
  }
  return BASE32_KEY.test(text) && text.replace(/[\s=-]/g, '').length >= 8;
};

/**
 * Mirrors the wirespec contract (passwords.ws) and the limits of the password service:
 * `required` gives the friendly message for an empty field, the generated `validate*`
 * guard applies the contract's pattern.
 */
export const PASSWORD_FORM_SCHEMA = object({
  name: string()
    .trim()
    .required('Name is required')
    .default('')
    .test('contract', 'Name may be at most 255 characters', (value) =>
      validatePasswordEntryName(value),
    ),
  url: string()
    .trim()
    .max(2048, 'Website may be at most 2048 characters')
    .default(''),
  username: string()
    .trim()
    .max(255, 'Username may be at most 255 characters')
    .default(''),
  // Not trimmed: a password is stored exactly as it was typed
  password: string()
    .required('Password is required')
    .max(1024, 'Password may be at most 1024 characters')
    .default(''),
  otp: string()
    .default('')
    .test(
      'otp',
      'Enter the key or the otpauth:// address the website shows',
      (value) => !value?.trim() || isOtpKey(value),
    ),
  removeOtp: boolean().default(false),
  notes: string()
    .max(10000, 'Notes may be at most 10000 characters')
    .default(''),
  shared: boolean().default(false),
  agents: array(string().required())
    .default([])
    .test(
      'website',
      'An agent can only use a password that has a website',
      function (agents) {
        return !agents?.length || Boolean(this.parent.url?.trim());
      },
    ),
});

export const toPasswordFormValues = (
  entry: PasswordEntry,
  secret: PasswordSecret,
): PasswordFormValues => ({
  name: entry.name,
  url: entry.url ?? '',
  username: entry.username ?? '',
  password: secret.password,
  otp: '',
  removeOtp: false,
  notes: secret.notes ?? '',
  shared: entry.shared,
  agents: entry.agents ?? [],
});

export const toPasswordRequest = (
  values: PasswordFormValues,
): PasswordRequest => ({
  name: values.name.trim(),
  url: values.url.trim() || undefined,
  username: values.username.trim() || undefined,
  password: values.password,
  otp: values.removeOtp ? undefined : values.otp.trim() || undefined,
  removeOtp: values.removeOtp,
  notes: values.notes.trim() ? values.notes : undefined,
  shared: values.shared,
  agents: values.agents,
});
