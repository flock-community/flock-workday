import { expect, type Page, test } from '@playwright/test';
import { Given_I_am_logged_in_as_user } from './steps/workdaySteps';

const PASSWORD_URL = '/passwords';

type PasswordData = {
  name: string;
  url: string;
  username: string;
  password: string;
};

// The list is sorted by name; "Test password ..." sorts after the seeded entries, so
// passwords left behind by earlier runs never push those off the first page.
function buildPasswordData(suffix: string): PasswordData {
  const stamp = `${Date.now()}${Math.floor(Math.random() * 1000)}`;
  return {
    name: `Test password ${suffix} ${stamp}`,
    url: `https://${suffix.toLowerCase()}-${stamp}.sesam.straat/login`,
    username: `user-${stamp}`,
    password: `S3cret! ${stamp}`,
  };
}

function passwordRow(page: Page, name: string) {
  return page.locator('table tbody tr').filter({ hasText: name }).first();
}

async function openPasswords(page: Page, username: string) {
  await Given_I_am_logged_in_as_user(page, username);
  await page.goto(PASSWORD_URL);
  await expect(page.getByRole('heading', { name: 'Passwords' })).toBeVisible();
  await page.waitForLoadState('networkidle');
}

async function openCreateDialog(page: Page) {
  await page.getByRole('button', { name: 'Add' }).click();
  await expect(page.getByRole('dialog')).toBeVisible();
  await expect(page.getByText('Add a password')).toBeVisible();
}

async function openEditDialog(page: Page, name: string) {
  await passwordRow(page, name).getByText(name).click();
  await expect(page.getByRole('dialog')).toBeVisible();
  await expect(page.getByText('Edit password')).toBeVisible();
}

async function fillPasswordForm(page: Page, data: PasswordData) {
  const dialog = page.getByRole('dialog');
  await dialog
    .getByRole('textbox', { name: 'Name', exact: true })
    .fill(data.name);
  await dialog.getByRole('textbox', { name: 'Website' }).fill(data.url);
  await dialog.getByRole('textbox', { name: 'Username' }).fill(data.username);
  await dialog.getByLabel('Password', { exact: true }).fill(data.password);
}

async function saveDialog(page: Page) {
  await page.getByRole('dialog').getByRole('button', { name: 'Save' }).click();
  await expect(page.getByRole('dialog')).toBeHidden({ timeout: 10000 });
  await page.waitForLoadState('networkidle');
}

async function createPassword(page: Page, data: PasswordData) {
  await openCreateDialog(page);
  await fillPasswordForm(page, data);
  await saveDialog(page);
  await expect(passwordRow(page, data.name)).toBeVisible({ timeout: 30000 });
}

async function copiedText(page: Page) {
  return page.evaluate(() => navigator.clipboard.readText());
}

test.describe('Password manager', () => {
  test.beforeEach(async ({ context }) => {
    await context.clearCookies();
    await context.grantPermissions(['clipboard-read', 'clipboard-write']);
  });

  test('shows my own and the shared passwords, never the password itself', async ({
    page,
  }) => {
    await openPasswords(page, 'bert');

    const shared = passwordRow(page, 'Sesamstraat intranet');
    await expect(shared).toBeVisible();
    await expect(shared).toContainText('https://intranet.sesam.straat/login');
    await expect(shared).toContainText('flock');
    await expect(shared).toContainText('Shared by you');
    await expect(shared).not.toContainText('koekjes-zijn-lekker-42');

    const mine = passwordRow(page, 'Duivenvereniging');
    await expect(mine).toContainText('Only you');
    await expect(mine).toContainText('Not set up');

    // Tommy did not share this one
    await expect(passwordRow(page, 'Hondenschool')).toHaveCount(0);
  });

  test('someone else sees what is shared with them, not what is private', async ({
    page,
  }) => {
    await openPasswords(page, 'tommy');

    await expect(passwordRow(page, 'Sesamstraat intranet')).toContainText(
      'Shared',
    );
    await expect(passwordRow(page, 'Hondenschool')).toContainText('Only you');
    await expect(passwordRow(page, 'Duivenvereniging')).toHaveCount(0);

    await passwordRow(page, 'Sesamstraat intranet')
      .getByRole('button', { name: 'Copy password' })
      .click();
    await expect(page.getByText('Password copied')).toBeVisible();
    expect(await copiedText(page)).toBe('koekjes-zijn-lekker-42');
  });

  test('adds a password and copies the username and the password', async ({
    page,
  }) => {
    const data = buildPasswordData('Create');
    await openPasswords(page, 'bert');

    await createPassword(page, data);

    const row = passwordRow(page, data.name);
    await expect(row).toContainText(data.url);
    await expect(row).toContainText(data.username);
    await expect(row).toContainText('Only you');
    await expect(row).not.toContainText(data.password);

    await row.getByRole('button', { name: 'Copy username' }).click();
    await expect(page.getByText('Username copied')).toBeVisible();
    expect(await copiedText(page)).toBe(data.username);

    await row.getByRole('button', { name: 'Copy password' }).click();
    await expect(page.getByText('Password copied')).toBeVisible();
    expect(await copiedText(page)).toBe(data.password);
  });

  test('gives one-time codes for a password with two-factor authentication', async ({
    page,
  }) => {
    const data = buildPasswordData('Otp');
    await openPasswords(page, 'bert');

    await openCreateDialog(page);
    await fillPasswordForm(page, data);
    await page
      .getByRole('dialog')
      .getByRole('textbox', { name: 'Two-factor authentication key' })
      .fill('JBSW Y3DP EHPK 3PXP');
    await saveDialog(page);

    const row = passwordRow(page, data.name);
    await row.getByRole('button', { name: 'Show code' }).click();
    await expect(row.getByTestId('otp-code')).toHaveText(/^\d{3} \d{3}$/);

    await row.getByRole('button', { name: 'Copy code' }).click();
    await expect(page.getByText('One-time code copied')).toBeVisible();
    expect(await copiedText(page)).toMatch(/^\d{6}$/);

    // Asking for a code does not open the edit dialog
    await expect(page.getByRole('dialog')).toHaveCount(0);
  });

  test('edits a password: the dialog shows what is stored and keeps the one-time codes', async ({
    page,
  }) => {
    const data = buildPasswordData('Edit');
    await openPasswords(page, 'bert');
    await openCreateDialog(page);
    await fillPasswordForm(page, data);
    await page
      .getByRole('dialog')
      .getByRole('textbox', { name: 'Two-factor authentication key' })
      .fill('JBSWY3DPEHPK3PXP');
    await saveDialog(page);

    await openEditDialog(page, data.name);
    const dialog = page.getByRole('dialog');
    await expect(
      dialog.getByRole('textbox', { name: 'Name', exact: true }),
    ).toHaveValue(data.name);
    const secret = dialog.getByLabel('Password', { exact: true });
    await expect(secret).toHaveAttribute('type', 'password');
    await expect(secret).toHaveValue(data.password);
    await dialog.getByRole('button', { name: 'Show password' }).click();
    await expect(secret).toHaveAttribute('type', 'text');
    await expect(
      dialog.getByText('One-time codes are set up. Leave empty to keep them.'),
    ).toBeVisible();

    const updatedName = `${data.name} (renamed)`;
    await dialog
      .getByRole('textbox', { name: 'Name', exact: true })
      .fill(updatedName);
    await secret.fill('rotated password');
    await dialog.getByRole('checkbox', { name: 'Share with everyone' }).check();
    await saveDialog(page);

    const row = passwordRow(page, updatedName);
    await expect(row).toContainText('Shared by you');
    await expect(row.getByRole('button', { name: 'Show code' })).toBeVisible();
    await row.getByRole('button', { name: 'Copy password' }).click();
    await expect(page.getByText('Password copied')).toBeVisible();
    expect(await copiedText(page)).toBe('rotated password');
  });

  test('keeps a history of who added, changed and opened a password', async ({
    page,
  }) => {
    const data = buildPasswordData('History');
    await openPasswords(page, 'bert');
    await createPassword(page, data);
    await passwordRow(page, data.name)
      .getByRole('button', { name: 'Copy password' })
      .click();
    await expect(page.getByText('Password copied')).toBeVisible();

    await openEditDialog(page, data.name);

    // Newest first: opening the dialog shows the password, copying it did, and Bert added it
    const lines = page.getByTestId('password-history').getByRole('listitem');
    await expect(lines).toHaveCount(3);
    await expect(lines.nth(0)).toContainText('Password opened by Bert');
    await expect(lines.nth(1)).toContainText('Password opened by Bert');
    await expect(lines.nth(2)).toContainText('Added by Bert');
  });

  test('finds a password by searching', async ({ page }) => {
    const data = buildPasswordData('Search');
    await openPasswords(page, 'bert');
    await createPassword(page, data);

    await page
      .getByRole('searchbox', { name: 'Search passwords' })
      .fill(data.username);

    await expect(passwordRow(page, data.name)).toBeVisible();
    await expect(passwordRow(page, 'Sesamstraat intranet')).toHaveCount(0);

    await page
      .getByRole('searchbox', { name: 'Search passwords' })
      .fill('nothing like this');
    await expect(
      page.getByText('No passwords match "nothing like this"'),
    ).toBeVisible();
  });

  test('deletes a password via the confirmation dialog', async ({ page }) => {
    const data = buildPasswordData('Delete');
    await openPasswords(page, 'bert');
    await createPassword(page, data);

    await openEditDialog(page, data.name);
    await page
      .getByRole('dialog')
      .getByRole('button', { name: 'Delete' })
      .click();
    await expect(
      page.getByText(
        `Are you sure you would like to delete the password '${data.name}'?`,
      ),
    ).toBeVisible();
    await page.getByRole('button', { name: 'Confirm' }).click();

    await expect(page.getByRole('dialog')).toHaveCount(0, { timeout: 10000 });
    await page.waitForLoadState('networkidle');
    await expect(passwordRow(page, data.name)).toHaveCount(0);
  });

  test('blocks submission without a name or a password, and with a code instead of a key', async ({
    page,
  }) => {
    await openPasswords(page, 'bert');
    await openCreateDialog(page);

    const dialog = page.getByRole('dialog');
    await dialog
      .getByRole('textbox', { name: 'Two-factor authentication key' })
      .fill('123456');
    await dialog.getByRole('button', { name: 'Save' }).click();

    await expect(dialog).toBeVisible();
    await expect(dialog.getByText('Name is required')).toBeVisible();
    await expect(dialog.getByText('Password is required')).toBeVisible();
    await expect(
      dialog.getByText(
        'Enter the key or the otpauth:// address the website shows',
      ),
    ).toBeVisible();
  });
});
