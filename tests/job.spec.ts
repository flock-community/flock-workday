import { expect, type Page, test } from '@playwright/test';
import {
  Given_I_am_logged_in_as_user,
  selectDateInPicker,
} from './steps/workdaySteps';

const JOB_URL = '/jobs';
const ADMIN_USERNAME = 'bert';

// The list has the newest job first, so a job a test adds is on the first page.
function buildTitle(suffix: string): string {
  return `Test job ${suffix} ${Date.now()}${Math.floor(Math.random() * 1000)}`;
}

function jobRow(page: Page, title: string) {
  return page.locator('table tbody tr').filter({ hasText: title }).first();
}

async function saveDialog(page: Page) {
  await page.getByRole('dialog').getByRole('button', { name: 'Save' }).click();
  await expect(page.getByRole('dialog')).toBeHidden({ timeout: 10000 });
  await page.waitForLoadState('networkidle');
}

async function createJob(page: Page, title: string, description: string) {
  await page.getByRole('button', { name: 'Add' }).click();
  const dialog = page.getByRole('dialog');
  await expect(dialog.getByText('Add a job')).toBeVisible();
  await dialog.getByRole('textbox', { name: 'Title' }).fill(title);
  await dialog.getByRole('textbox', { name: 'Description' }).fill(description);
}

test.describe('Jobs', () => {
  test.beforeEach(async ({ page, context }) => {
    await context.clearCookies();
    await Given_I_am_logged_in_as_user(page, ADMIN_USERNAME);
    await page.goto(JOB_URL);
    await expect(page.getByRole('heading', { name: 'Jobs' })).toBeVisible();
    await page.waitForLoadState('networkidle');
  });

  test('shows the seeded jobs', async ({ page }) => {
    await expect(jobRow(page, 'Senior Kotlin developer')).toContainText(
      '95 – 105',
    );
    await expect(jobRow(page, 'Senior Kotlin developer')).toContainText(
      'REQ-2027-001',
    );
    await expect(jobRow(page, 'Senior Kotlin developer')).toContainText(
      'Client A',
    );
    await expect(jobRow(page, 'Cloud architect')).toContainText('Unknown');
  });

  test('adds a job for a client with dates and a rate, then edits and deletes it', async ({
    page,
  }) => {
    const title = buildTitle('Create');

    await createJob(page, title, 'Build a backend in Kotlin');
    await page.getByRole('dialog').getByRole('combobox').first().click();
    await page.getByRole('option', { name: 'Client C' }).click();
    await selectDateInPicker(page, 'Start date', 3, 5, 2027);
    await page.getByRole('dialog').getByLabel('Minimum rate').fill('90');
    await page.getByRole('dialog').getByLabel('Maximum rate').fill('97.5');
    await page.getByRole('dialog').getByLabel('Reference').fill('SRQ177963');
    const deadline = page
      .getByRole('dialog')
      .getByLabel('Deadline', { exact: true });
    await deadline.click();
    await deadline.fill('20-04-2027 14:30');
    await deadline.press('Tab');
    await saveDialog(page);

    const row = jobRow(page, title);
    await expect(row).toBeVisible({ timeout: 30000 });
    await expect(row).toContainText('Build a backend in Kotlin');
    await expect(row).toContainText('03-05-2027');
    await expect(row).toContainText('90 – 97.5');
    await expect(row).toContainText('Client C');
    await expect(row).toContainText('SRQ177963');
    await expect(row).toContainText('20-04-2027 14:30');
    await expect(page.locator('table tbody tr').first()).toContainText(title);
    // The day it was created, next to the title
    await expect(row.getByRole('cell').nth(1)).toHaveText(
      /^\d{2}-\d{2}-\d{4}$/,
    );

    // Edit: clear the maximum rate
    await row.click();
    const dialog = page.getByRole('dialog');
    await expect(dialog.getByText('Edit job')).toBeVisible();
    await expect(
      dialog.getByText(/^Created: \d{2}-\d{2}-\d{4} \d{2}:\d{2}$/),
    ).toBeVisible();
    await expect(dialog.getByLabel('Maximum rate')).toHaveValue('97.5');
    await dialog.getByLabel('Maximum rate').fill('');
    await saveDialog(page);
    await expect(jobRow(page, title)).not.toContainText('97.5');
    await expect(jobRow(page, title)).toContainText('from 90');

    // Delete
    await jobRow(page, title).click();
    await page
      .getByRole('dialog')
      .getByRole('button', { name: 'Delete' })
      .click();
    await expect(
      page.getByText(`Are you sure you would like to delete job '${title}'?`),
    ).toBeVisible();
    await page.getByRole('button', { name: 'Confirm' }).click();
    await expect(page.getByRole('dialog')).toHaveCount(0, { timeout: 10000 });
    await page.waitForLoadState('networkidle');
    await expect(jobRow(page, title)).toHaveCount(0);
  });

  test('requires a title and a description', async ({ page }) => {
    await page.getByRole('button', { name: 'Add' }).click();
    await page
      .getByRole('dialog')
      .getByRole('button', { name: 'Save' })
      .click();
    await expect(page.getByText('Title is required')).toBeVisible();
    await expect(page.getByText('Description is required')).toBeVisible();
  });
});
