// State the worker publishes in chrome.storage.session so the popup and options page can render it.

export type ConnectionState =
  | 'off'
  | 'connecting'
  | 'connected'
  | 'app_not_running'
  | 'host_not_installed'
  | 'forbidden';

export interface ConnectionInfo {
  state: ConnectionState;
  appVersion?: string;
  detail?: string;
  /** When the app was last found closed (ms since the epoch); only with `app_not_running`. */
  closedAt?: number;
  /** Whether the connected app can be checked on 127.0.0.1 while closed; only with `connected`. */
  canProbe?: boolean;
}

export interface TabJob {
  url: string;
  found: boolean;
  jobId?: string;
  title?: string;
  company?: string;
  atsScore?: number;
}

const CONNECTION_KEY = 'connection';
const PROBE_BACKOFF_KEY = 'probeBackoff';

/** How often in a row a check found JobFinder but connecting then failed, and when it last did. */
export interface ProbeBackoff {
  failures: number;
  failedAt: number;
}

export async function getProbeBackoff(): Promise<ProbeBackoff | undefined> {
  const got = await chrome.storage.session.get(PROBE_BACKOFF_KEY);
  return got[PROBE_BACKOFF_KEY] as ProbeBackoff | undefined;
}

export function setProbeBackoff(backoff: ProbeBackoff): Promise<void> {
  return chrome.storage.session.set({ [PROBE_BACKOFF_KEY]: backoff });
}

export function clearProbeBackoff(): Promise<void> {
  return chrome.storage.session.remove(PROBE_BACKOFF_KEY);
}

/** False once [ms] have passed since [since], and when the clock was set back past it. */
export function isWithin(since: number, ms: number): boolean {
  const passed = Date.now() - since;
  return passed >= 0 && passed < ms;
}
const tabKey = (tabId: number) => `tabJob:${tabId}`;

export async function getConnection(): Promise<ConnectionInfo> {
  const got = await chrome.storage.session.get(CONNECTION_KEY);
  return (got[CONNECTION_KEY] as ConnectionInfo | undefined) ?? { state: 'connecting' };
}

export function setConnection(info: ConnectionInfo): Promise<void> {
  return chrome.storage.session.set({ [CONNECTION_KEY]: info });
}

export function onConnectionChange(listener: (info: ConnectionInfo) => void): void {
  chrome.storage.onChanged.addListener((changes, area) => {
    const change = changes[CONNECTION_KEY];
    if (area === 'session' && change?.newValue) listener(change.newValue as ConnectionInfo);
  });
}

export async function getTabJob(tabId: number): Promise<TabJob | undefined> {
  const got = await chrome.storage.session.get(tabKey(tabId));
  return got[tabKey(tabId)] as TabJob | undefined;
}

export function setTabJob(tabId: number, job: TabJob): Promise<void> {
  return chrome.storage.session.set({ [tabKey(tabId)]: job });
}

export function clearTabJob(tabId: number): Promise<void> {
  return chrome.storage.session.remove(tabKey(tabId));
}

export function onTabJobChange(tabId: number, listener: (job: TabJob | undefined) => void): void {
  chrome.storage.onChanged.addListener((changes, area) => {
    const change = changes[tabKey(tabId)];
    if (area === 'session' && change) listener(change.newValue as TabJob | undefined);
  });
}
