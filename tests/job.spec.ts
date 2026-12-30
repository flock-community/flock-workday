import { expect, type Page, test } from '@playwright/test';
import {
  Given_I_am_logged_in_as_user,
  selectDateInPicker,
} from './steps/workdaySteps';

const JOB_URL = '/jobs';
const ADMIN_USERNAME = 'bert';

// The list is sorted by title; "Test job ..." sorts after the seeded jobs.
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
    await expect(jobRow(page, 'Senior Kotlin developer')).toContainText('105');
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
    await page.getByRole('dialog').getByLabel('Rate').fill('97.5');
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
    await expect(row).toContainText('97.5');
    await expect(row).toContainText('Client C');
    await expect(row).toContainText('SRQ177963');
    await expect(row).toContainText('20-04-2027 14:30');

    // Edit: clear the rate
    await row.click();
    const dialog = page.getByRole('dialog');
    await expect(dialog.getByText('Edit job')).toBeVisible();
    await expect(dialog.getByLabel('Rate')).toHaveValue('97.5');
    await dialog.getByLabel('Rate').fill('');
    await saveDialog(page);
    await expect(jobRow(page, title)).not.toContainText('97.5');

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

  test('links a CV and an assignment to a job, and unlinks them', async ({
    page,
  }) => {
    const title = buildTitle('Link');
    const dialog = page.getByRole('dialog');

    await createJob(page, title, 'Somebody is placed on this one');
    const cv = dialog.getByRole('combobox', { name: 'CV' });
    await cv.click();
    await page.getByRole('option').first().click();
    const cvLabel = await cv.inputValue();
    const assignment = dialog.getByRole('combobox', { name: 'Assignment' });
    await assignment.fill('Test engineer');
    await page.getByRole('option', { name: 'Ieniemienie' }).first().click();
    await saveDialog(page);

    const row = jobRow(page, title);
    await expect(row).toContainText('Ieniemienie');
    await expect(row).toContainText(cvLabel.split(' | ')[0]);

    // Both are still there on opening the job again; clear them
    await row.click();
    await expect(cv).toHaveValue(cvLabel);
    await expect(assignment).toHaveValue(/Test engineer/);
    await cv.fill('');
    await assignment.fill('');
    await saveDialog(page);
    await expect(jobRow(page, title)).not.toContainText('Ieniemienie');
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
