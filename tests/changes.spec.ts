import { expect, type Page, test } from '@playwright/test';
import { Given_I_am_logged_in_as_user } from './steps/workdaySteps';

const changes = (page: Page) =>
  page.getByRole('table', { name: 'Changes', exact: true });

async function choose(page: Page, filter: string, option: string) {
  await page.getByRole('combobox', { name: filter }).click();
  await page.getByRole('option', { name: option, exact: true }).click();
}

test.describe('Changes', () => {
  test('shows who changed a laptop, and what it was before', async ({
    page,
  }) => {
    await Given_I_am_logged_in_as_user(page, 'bert');
    // A serial number can only be used once, also by an earlier run
    const stamp = Date.now();
    const name = `Audit laptop ${stamp}`;
    const before = `OLD-${stamp}`;
    const after = `NEW-${stamp}`;
    const laptop = (serialNumber: string) => ({
      data: { name, serialNumber, contractSigned: false },
    });
    const created = await page.request.post('/api/laptops', laptop(before));
    expect(created.ok()).toBe(true);
    const { code } = await created.json();
    const updated = await page.request.put(
      `/api/laptops/${code}`,
      laptop(after),
    );
    expect(updated.ok()).toBe(true);

    await page.goto('/changes');
    await choose(page, 'Item', 'Laptop');
    await choose(page, 'Action', 'Changed');
    const line = changes(page).getByRole('row').filter({ hasText: name });
    await expect(line).toHaveCount(1);
    await expect(line).toContainText('Bert');
    await expect(line).toContainText('Website');
    await expect(line).toContainText('Serial number');

    await line.click();
    const dialog = page.getByRole('dialog');
    const change = dialog
      .getByRole('table', { name: 'What changed' })
      .getByRole('row')
      .filter({ hasText: 'Serial number' });
    await expect(change).toContainText(before);
    await expect(change).toContainText(after);
    await expect(
      dialog.getByTestId('audit-item').locator('[data-changed]'),
    ).toContainText([`${before}${after}`]);
    await dialog.getByRole('button', { name: 'Close' }).last().click();

    await choose(page, 'Action', 'Deleted');
    await expect(line).toHaveCount(0);
  });
});
