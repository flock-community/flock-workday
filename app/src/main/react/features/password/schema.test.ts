import {
  isOtpKey,
  PASSWORD_FORM_SCHEMA,
  toPasswordFormValues,
  toPasswordRequest,
} from './schema';

const errorsOf = async (values: Record<string, unknown>) => {
  try {
    await PASSWORD_FORM_SCHEMA.validate(values, { abortEarly: false });
    return [];
  } catch (error) {
    return error.inner.map((inner) => inner.path);
  }
};

const valid = {
  name: 'GitHub',
  url: 'https://github.com/login',
  username: 'bert@sesam.straat',
  password: 'hunter2',
  otp: '',
  removeOtp: false,
  notes: '',
  shared: false,
  agents: [],
};

describe('PASSWORD_FORM_SCHEMA', () => {
  it('defaults to an empty, private entry', () => {
    expect(PASSWORD_FORM_SCHEMA.getDefault()).toEqual({
      name: '',
      url: '',
      username: '',
      password: '',
      otp: '',
      removeOtp: false,
      notes: '',
      shared: false,
      agents: [],
    });
  });

  it('requires a name and a password', async () => {
    await expect(errorsOf(PASSWORD_FORM_SCHEMA.getDefault())).resolves.toEqual(
      expect.arrayContaining(['name', 'password']),
    );
    await expect(errorsOf({ ...valid, name: '   ' })).resolves.toEqual(
      expect.arrayContaining(['name']),
    );
    await expect(errorsOf({ ...valid, password: '' })).resolves.toEqual([
      'password',
    ]);
  });

  it('accepts an entry with only a name and a password', async () => {
    await expect(
      PASSWORD_FORM_SCHEMA.isValid({
        ...valid,
        url: '',
        username: '',
      }),
    ).resolves.toBe(true);
  });

  it('applies the limits of the contract and the service', async () => {
    await expect(
      errorsOf({
        ...valid,
        name: 'x'.repeat(256),
        url: 'x'.repeat(2049),
        username: 'x'.repeat(256),
        password: 'x'.repeat(1025),
        notes: 'x'.repeat(10001),
      }),
    ).resolves.toEqual(
      expect.arrayContaining(['name', 'url', 'username', 'password', 'notes']),
    );
  });

  it('accepts a one-time password key or otpauth address, and nothing else', async () => {
    await expect(
      PASSWORD_FORM_SCHEMA.isValid({ ...valid, otp: 'jbsw y3dp ehpk 3pxp' }),
    ).resolves.toBe(true);
    await expect(
      PASSWORD_FORM_SCHEMA.isValid({
        ...valid,
        otp: 'otpauth://totp/GitHub:bert?secret=JBSWY3DPEHPK3PXP&issuer=GitHub',
      }),
    ).resolves.toBe(true);
    await expect(errorsOf({ ...valid, otp: 'not a key!' })).resolves.toEqual([
      'otp',
    ]);
    await expect(
      errorsOf({
        ...valid,
        otp: 'otpauth://hotp/GitHub?secret=JBSWY3DPEHPK3PXP',
      }),
    ).resolves.toEqual(['otp']);
  });
});

describe('isOtpKey', () => {
  it('knows a base32 key from a six digit code', () => {
    expect(isOtpKey('JBSWY3DPEHPK3PXP')).toBe(true);
    expect(isOtpKey('JBSW-Y3DP-EHPK-3PXP')).toBe(true);
    // The code an authenticator shows is not the key it is made from
    expect(isOtpKey('123456')).toBe(false);
    expect(isOtpKey('otpauth://totp/GitHub')).toBe(false);
  });
});

describe('toPasswordRequest', () => {
  it('trims the readable fields and leaves the password as typed', () => {
    expect(
      toPasswordRequest({
        ...valid,
        name: ' GitHub ',
        url: '  ',
        username: ' bert ',
        password: ' hunter2 ',
        notes: '   ',
      }),
    ).toEqual({
      name: 'GitHub',
      url: undefined,
      username: 'bert',
      password: ' hunter2 ',
      otp: undefined,
      removeOtp: false,
      notes: undefined,
      shared: false,
      agents: [],
    });
  });

  it('sends a new one-time password key, unless two-factor authentication is removed', () => {
    expect(toPasswordRequest({ ...valid, otp: ' JBSWY3DPEHPK3PXP ' }).otp).toBe(
      'JBSWY3DPEHPK3PXP',
    );
    const removed = toPasswordRequest({
      ...valid,
      otp: 'JBSWY3DPEHPK3PXP',
      removeOtp: true,
    });
    expect(removed.otp).toBeUndefined();
    expect(removed.removeOtp).toBe(true);
  });
});

describe('toPasswordFormValues', () => {
  it('fills the form with the entry and its opened secrets, never with the one-time password key', () => {
    expect(
      toPasswordFormValues(
        {
          id: 1,
          code: 'abc',
          name: 'GitHub',
          url: undefined,
          username: 'bert',
          hasOtp: true,
          shared: true,
          mine: true,
          agents: ['stedin-vms'],
          updatedAt: '2026-12-10T10:00:00Z',
        },
        { password: 'hunter2', notes: undefined },
      ),
    ).toEqual({
      name: 'GitHub',
      url: '',
      username: 'bert',
      password: 'hunter2',
      otp: '',
      removeOtp: false,
      notes: '',
      shared: true,
      agents: ['stedin-vms'],
    });
  });
});

describe('agents', () => {
  it('sends the agents that may use the login', () => {
    expect(
      toPasswordRequest({ ...valid, agents: ['stedin-vms'] }).agents,
    ).toEqual(['stedin-vms']);
  });

  it('only lets an agent use a password that has a website', async () => {
    await expect(
      errorsOf({ ...valid, url: ' ', agents: ['stedin-vms'] }),
    ).resolves.toEqual(['agents']);
    await expect(
      errorsOf({ ...valid, agents: ['stedin-vms'] }),
    ).resolves.toEqual([]);
  });
});
