// User settings in chrome.storage.local.
import { LOCAL_PROBE } from './constants';

const BRIDGE_KEY = 'bridgeEnabled';
const SITES_KEY = 'sites';
const AUTO_RECONNECT_KEY = 'autoReconnect';
const PROBE_PORT_KEY = 'probePort';

export async function isBridgeEnabled(): Promise<boolean> {
  const got = await chrome.storage.local.get(BRIDGE_KEY);
  return got[BRIDGE_KEY] !== false;
}

export function setBridgeEnabled(enabled: boolean): Promise<void> {
  return chrome.storage.local.set({ [BRIDGE_KEY]: enabled });
}

export function onBridgeEnabledChange(listener: (enabled: boolean) => void): void {
  chrome.storage.onChanged.addListener((changes, area) => {
    const change = changes[BRIDGE_KEY];
    if (area === 'local' && change) listener(change.newValue !== false);
  });
}

/** Sites the user turned on, as bare hostnames like "linkedin.com". */
export async function getSites(): Promise<string[]> {
  const got = await chrome.storage.local.get(SITES_KEY);
  return (got[SITES_KEY] as string[] | undefined) ?? [];
}

export function setSites(sites: string[]): Promise<void> {
  return chrome.storage.local.set({ [SITES_KEY]: [...new Set(sites)].sort() });
}

const RECORD_KEY = 'recordAnswers';
const BUTTONS_KEY = 'fieldButtons';

/** Save what the user typed when a form is sent on a site that is on. On unless turned off. */
export async function isRecordingAnswers(): Promise<boolean> {
  const got = await chrome.storage.local.get(RECORD_KEY);
  return got[RECORD_KEY] !== false;
}

export function setRecordingAnswers(on: boolean): Promise<void> {
  return chrome.storage.local.set({ [RECORD_KEY]: on });
}

/** Show the Autofill and AI help buttons next to a form field in focus. On unless turned off. */
export async function areFieldButtonsOn(): Promise<boolean> {
  const got = await chrome.storage.local.get(BUTTONS_KEY);
  return got[BUTTONS_KEY] !== false;
}

export function setFieldButtonsOn(on: boolean): Promise<void> {
  return chrome.storage.local.set({ [BUTTONS_KEY]: on });
}

/** Calls [listener] when the list of sites changes. */
export function onSitesChange(listener: () => void): void {
  chrome.storage.onChanged.addListener((changes, area) => {
    if (area === 'local' && changes[SITES_KEY]) listener();
  });
}

/** Check 127.0.0.1 while the app is closed so the extension reconnects after restart. Off by default. */
export async function isAutoReconnectEnabled(): Promise<boolean> {
  const got = await chrome.storage.local.get(AUTO_RECONNECT_KEY);
  return got[AUTO_RECONNECT_KEY] === true;
}

export function setAutoReconnectEnabled(on: boolean): Promise<void> {
  return chrome.storage.local.set({ [AUTO_RECONNECT_KEY]: on });
}

export function onAutoReconnectChange(listener: (on: boolean) => void): void {
  chrome.storage.onChanged.addListener((changes, area) => {
    const change = changes[AUTO_RECONNECT_KEY];
    if (area === 'local' && change) listener(change.newValue === true);
  });
}

export async function getProbePort(): Promise<number> {
  const got = await chrome.storage.local.get(PROBE_PORT_KEY);
  const port = got[PROBE_PORT_KEY];
  return typeof port === 'number' && Number.isInteger(port) && port >= 1 && port <= 65535
    ? port
    : LOCAL_PROBE.defaultPort;
}

export function setProbePort(port: number): Promise<void> {
  if (!Number.isInteger(port) || port < 1 || port > 65535) return Promise.resolve();
  return chrome.storage.local.set({ [PROBE_PORT_KEY]: port });
}

export type ThemeMode = 'light' | 'dark';
const THEME_KEY = 'theme';

export async function getTheme(): Promise<ThemeMode> {
  const got = await chrome.storage.local.get(THEME_KEY);
  return got[THEME_KEY] === 'light' ? 'light' : 'dark';
}

export function setTheme(theme: ThemeMode): Promise<void> {
  return chrome.storage.local.set({ [THEME_KEY]: theme });
}

export function onThemeChange(listener: (theme: ThemeMode) => void): void {
  chrome.storage.onChanged.addListener((changes, area) => {
    const change = changes[THEME_KEY];
    if (area === 'local' && change) listener(change.newValue === 'light' ? 'light' : 'dark');
  });
}

export function applyTheme(theme: ThemeMode, doc: Document = document): void {
  doc.documentElement.dataset.theme = theme;
  const meta = doc.querySelector<HTMLMetaElement>('meta[name="color-scheme"]');
  if (meta) meta.content = theme;
}
