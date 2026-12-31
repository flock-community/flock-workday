import { expect, test } from '@playwright/test';
import { workingDayInMay } from './steps/dates';
import {
  changeStatusOnLocator,
  selectPersonInLayout,
} from './steps/dayListSteps';
import {
  Given_I_am_logged_in_as_user,
  When_I_click_the_button,
  When_I_fill_in_the_date_range_from_till,
} from './steps/workdaySteps';

const DESCRIPTION = `Unassigned spec ${Date.now()}`;

const ISO = 'YYYY-MM-DD';

test.describe
  .serial('Unassigned /api/unassigned-days', () => {
    test.beforeEach(async ({ context }) => {
      await context.clearCookies();
    });

    test('Worker submits unassigned', async ({ page }) => {
      await Given_I_am_logged_in_as_user(page, 'pino');
      await page.goto('/unassigned');

      await When_I_click_the_button(page, 'Add');
      const dialog = page.getByRole('dialog');
      await dialog.getByLabel('Description').fill(DESCRIPTION);
      await When_I_fill_in_the_date_range_from_till(
        page,
        workingDayInMay(1, 0),
        workingDayInMay(1, 4),
      );
      await When_I_click_the_button(page, 'Save');
      await expect(dialog).toBeHidden({ timeout: 10000 });

      const row = page
        .locator('table tbody tr')
        .filter({ hasText: DESCRIPTION });
      await expect(row).toContainText('40');
      await expect(
        row.getByRole('button', { name: 'REQUESTED' }),
      ).toBeDisabled();
    });

    test('Admin finds them in the todos and approves them', async ({
      page,
    }) => {
      await Given_I_am_logged_in_as_user(page, 'bert');
      await page.goto('/todo');
      await page.getByRole('tab', { name: 'UNASSIGNED', exact: true }).click();
      await expect(
        page
          .getByRole('cell', {
            name: `${workingDayInMay(1, 0, ISO)} - ${workingDayInMay(1, 4, ISO)}`,
          })
          .first(),
      ).toBeVisible();

      await page.goto('/unassigned');
      await selectPersonInLayout(page, 'Pino Woodpecker');
      await changeStatusOnLocator(
        page,
        page.locator('table tbody tr').filter({ hasText: DESCRIPTION }),
        'REQUESTED',
        'APPROVED',
      );
    });

    test('Worker can no longer change them once approved', async ({ page }) => {
      await Given_I_am_logged_in_as_user(page, 'pino');
      await page.goto('/unassigned');

      const row = page
        .locator('table tbody tr')
        .filter({ hasText: DESCRIPTION });
      await row.getByRole('button').last().click();
      const dialog = page.getByRole('dialog');
      await expect(dialog.getByLabel('Description')).toHaveValue(DESCRIPTION);
      await expect(dialog.getByRole('button', { name: 'Save' })).toHaveCount(0);
      await expect(dialog.getByRole('button', { name: 'Delete' })).toHaveCount(
        0,
      );
    });
  });
