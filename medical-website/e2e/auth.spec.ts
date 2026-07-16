import { test, expect } from '@playwright/test';

test('注册登录后进入个人中心，可登出', async ({ page }) => {
  const username = `e2e_${Date.now()}`;

  await page.goto('/register');
  await page.fill('#reg-username', username);
  await page.fill('#reg-password', 'pw123456');
  await page.fill('#reg-confirm', 'pw123456');
  await page.click('button[type="submit"]');

  await page.waitForURL('**/profile');
  await expect(page.getByRole('heading', { name: '个人中心' })).toBeVisible();
  await expect(page.getByText(username)).toBeVisible();

  await Promise.all([
    page.waitForResponse((r) => r.url().includes('/api/auth/logout')),
    page.getByRole('button', { name: '退出登录' }).click(),
  ]);
  await page.goto('/profile');
  await expect(page).toHaveURL(/\/login/);
});

test('匿名用户从门禁路由重定向到登录页', async ({ page }) => {
  await page.goto('/drugs/anylevel?page=5');
  await expect(page).toHaveURL(/\/login\?redirect=/);

  await page.goto('/profile');
  await expect(page).toHaveURL(/\/login/);
});

test('详情页公开可达', async ({ page }) => {
  const resp = await page.goto('/diseases/detail/some-slug');
  expect(page.url()).not.toContain('/login');
  expect(resp?.status()).toBe(404);
});

test('前三页列表保持公开（预览）', async ({ page }) => {
  const resp = await page.goto('/drugs/anylevel?page=2');
  expect(page.url()).not.toContain('/login');
  expect([200, 404]).toContain(resp?.status() ?? 0);
});
