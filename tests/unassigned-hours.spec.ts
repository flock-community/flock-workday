import { expect, test } from '@playwright/test';
import { selectPersonInLayout } from './steps/dayListSteps';
import {
  Given_I_am_logged_in_as_user,
  When_I_click_the_button,
  When_I_fill_in_the_date_range_from_till,
} from './steps/workdaySteps';

const DESCRIPTION = `Unassigned spec ${Date.now()}`;

test.describe
  .serial('Unassigned hours /api/unassigned-hours', () => {
    test.beforeEach(async ({ context }) => {
      await context.clearCookies();
    });

    test('Admin registers unassigned hours for somebody', async ({ page }) => {
      await Given_I_am_logged_in_as_user(page, 'bert');
      await page.goto('/unassigned-hours');
      await selectPersonInLayout(page, 'Pino Woodpecker');

      await When_I_click_the_button(page, 'Add');
      const dialog = page.getByRole('dialog');
      await dialog.getByLabel('Description').fill(DESCRIPTION);
      await When_I_fill_in_the_date_range_from_till(
        page,
        '11-05-2026',
        '15-05-2026',
      );
      await When_I_click_the_button(page, 'Save');
      await expect(dialog).toBeHidden({ timeout: 10000 });

      await expect(
        page.locator('table tbody tr').filter({ hasText: DESCRIPTION }),
      ).toContainText('40');
    });

    test('The person sees them, but cannot change them', async ({ page }) => {
      await Given_I_am_logged_in_as_user(page, 'pino');
      await page.goto('/unassigned-hours');

      const row = page
        .locator('table tbody tr')
        .filter({ hasText: DESCRIPTION });
      await expect(row).toBeVisible();
      await expect(row.getByRole('button')).toHaveCount(0);
      await expect(page.getByRole('button', { name: 'Add' })).toHaveCount(0);
    });
  });
