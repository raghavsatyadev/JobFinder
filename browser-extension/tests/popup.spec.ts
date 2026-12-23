// Loads the built extension into Chromium and checks the popup explains a missing JobFinder app,
// plus the opt-in local auto-reconnect switch, alarm lifecycle, and health verification.
// No native host is registered for Playwright's Chromium, so the worker must land in an error state.
import { chromium, expect, test, type BrowserContext } from '@playwright/test';
import { mkdtempSync, rmSync } from 'node:fs';
import { createServer, type Server } from 'node:http';
import type { AddressInfo } from 'node:net';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';

const extensionPath = resolve('dist-e2e');
/** Derived from the manifest `key`; the native host manifest allows this id. */
const DEV_EXTENSION_ID = 'cnleajglbkmfgfkfihheoacmojpklpop';
let context: BrowserContext;
let profileDir: string;

test.beforeAll(async () => {
  profileDir = mkdtempSync(join(tmpdir(), 'jobfinder-ext-'));
  context = await chromium.launchPersistentContext(profileDir, {
    channel: 'chromium', // The full Chromium build; the headless shell cannot load extensions.
    args: [`--disable-extensions-except=${extensionPath}`, `--load-extension=${extensionPath}`],
  });
});

test.afterAll(async () => {
  await context?.close();
  rmSync(profileDir, { recursive: true, force: true });
});

test('popup shows that the JobFinder app cannot be reached', async () => {
  const worker = context.serviceWorkers()[0] ?? (await context.waitForEvent('serviceworker'));
  const extensionId = new URL(worker.url()).host;
  expect(extensionId).toBe(DEV_EXTENSION_ID);

  const popup = await context.newPage();
  await popup.goto(`chrome-extension://${extensionId}/popup.html`);

  const status = popup.locator('#status');
  await expect(status).toHaveAttribute('data-state', /^(host_not_installed|app_not_running)$/);
  await expect(status).toContainText(/desktop app is not installed|app is not running/);
  await expect(popup.getByRole('button', { name: 'Try again' })).toBeVisible();
  await popup.close();
});

test('auto-reconnect switch schedules probe alarm and verifies JobFinder /health', async () => {
  const worker = context.serviceWorkers()[0] ?? (await context.waitForEvent('serviceworker'));
  const extensionId = new URL(worker.url()).host;

  let mode: 'other' | 'jobfinder' = 'other';
  const server: Server = createServer((req, res) => {
    if (req.url === '/health') {
      const body = mode === 'jobfinder' ? { status: 'ok', app: 'jobfinder' } : { status: 'ok', app: 'other' };
      res.writeHead(200, { 'content-type': 'application/json' }).end(JSON.stringify(body));
      return;
    }
    res.writeHead(404).end();
  });
  await new Promise<void>((done) => server.listen(0, '127.0.0.1', done));
  const port = (server.address() as AddressInfo).port;

  const options = await context.newPage();
  try {
    await worker.evaluate(async (p) => {
      await chrome.storage.local.set({ bridgeEnabled: true, autoReconnect: false, probePort: p });
      await chrome.storage.session.set({ connection: { state: 'app_not_running', closedAt: Date.now() - 60_000 } });
    }, port);

    await options.goto(`chrome-extension://${extensionId}/options.html`);
    const toggle = options.getByRole('switch', { name: 'Reconnect by itself when JobFinder restarts' });
    await expect(toggle).not.toBeChecked();

    // Off by default: alarm is not scheduled and probe does nothing.
    expect(await worker.evaluate(() => chrome.alarms.get('probeApp'))).toBeUndefined();
    expect(await options.evaluate(() => chrome.runtime.sendMessage({ kind: 'e2eProbeNow' }))).toBe(false);

    // Turn on via click: schedules the 1-minute alarm.
    await toggle.click();
    await expect(toggle).toBeChecked();
    await expect
      .poll(() => worker.evaluate(async () => (await chrome.alarms.get('probeApp'))?.periodInMinutes ?? null))
      .toBe(1);

    // Another program on the port must never trigger connectNative.
    expect(await options.evaluate(() => chrome.runtime.sendMessage({ kind: 'e2eProbeNow' }))).toBe(false);

    // Shutdown cooldown: recent quit must not probe even if JobFinder answers.
    mode = 'jobfinder';
    await worker.evaluate(async () => {
      await chrome.storage.session.set({ connection: { state: 'app_not_running', closedAt: Date.now() } });
    });
    expect(await options.evaluate(() => chrome.runtime.sendMessage({ kind: 'e2eProbeNow' }))).toBe(false);

    // After a failed connect it waits before starting the helper again; a closed port ends the wait.
    await worker.evaluate(async () => {
      await chrome.storage.session.set({
        connection: { state: 'app_not_running', closedAt: Date.now() - 60_000 },
        probeBackoff: { failures: 1, failedAt: Date.now() - 90_000 },
      });
    });
    expect(await options.evaluate(() => chrome.runtime.sendMessage({ kind: 'e2eProbeNow' }))).toBe(false);
    expect(await worker.evaluate(async () => (await chrome.storage.session.get('probeBackoff')).probeBackoff)).toBeTruthy();
    await worker.evaluate(() => chrome.storage.local.set({ probePort: 1 }));
    expect(await options.evaluate(() => chrome.runtime.sendMessage({ kind: 'e2eProbeNow' }))).toBe(false);
    expect(await worker.evaluate(async () => (await chrome.storage.session.get('probeBackoff')).probeBackoff ?? null)).toBeNull();
    await worker.evaluate((p) => chrome.storage.local.set({ probePort: p }), port);

    // After cooldown, verified JobFinder /health triggers the connect path.
    await worker.evaluate(async () => {
      await chrome.storage.session.set({ connection: { state: 'app_not_running', closedAt: Date.now() - 60_000 } });
    });
    expect(await options.evaluate(() => chrome.runtime.sendMessage({ kind: 'e2eProbeNow' }))).toBe(true);

    // Turn off via click: clears the probe alarm.
    await toggle.click();
    await expect(toggle).not.toBeChecked();
    await expect
      .poll(() => worker.evaluate(async () => (await chrome.alarms.get('probeApp')) ?? null))
      .toBeNull();
  } finally {
    await options.close();
    server.close();
  }
});
