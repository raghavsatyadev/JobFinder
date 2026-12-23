// Service worker entry: wires the native port to the page reader, job lookup and UI requests.
import { hasLocalProbePermission, isAutoReconnectOn } from '../shared/autoReconnect';
import { LOCAL_PROBE, RECONNECT } from '../shared/constants';
import { errorMsg, type HostToExt } from '../shared/protocol';
import {
  isBridgeEnabled,
  onAutoReconnectChange,
  onBridgeEnabledChange,
  onSitesChange,
  setAutoReconnectEnabled,
} from '../shared/settings';
import { clearProbeBackoff, getConnection, getProbeBackoff, isWithin, setProbeBackoff } from '../shared/state';
import type { UiRequest } from '../shared/ui-messages';
import { probeLocalApp } from './appProbe';
import { FormAssistant } from './forms';
import { HostRequests } from './hostRequests';
import { JobLookup } from './jobLookup';
import { NativeLink } from './nativeLink';
import { PageReader } from './pageReader';
import { readSignIns } from './signIns';

/** The store build has no cookies permission, so sign-in sharing is not available there. */
const SIGNINS_LEFT_OUT =
  'Sign-in sharing is not in the store version of JobFinder Helper. Sign in inside the JobFinder app instead.';

const link = new NativeLink(onHostMessage);
const reader = new PageReader((msg) => link.send(msg));
const jobs = new JobLookup(link);
const requests = new HostRequests(link);
const forms = new FormAssistant(requests);
link.onClosed = () => requests.failAll();
link.onStateChange = (info) => {
  if (info.state === 'connected') void clearProbeBackoff();
  void syncProbeAlarm();
};

function onHostMessage(msg: HostToExt): void {
  if (requests.onReply(msg)) return;
  switch (msg.type) {
    case 'readPage':
      reader.enqueue(msg);
      break;
    case 'getCookies':
      if (__SIGNINS__) void readSignIns(msg).then((reply) => link.send(reply));
      else link.send(errorMsg('no_permission', SIGNINS_LEFT_OUT, typeof msg.id === 'string' ? msg.id : undefined));
      break;
    case 'answersSaved':
    case 'answers':
    case 'draft':
      break; // A reply that came after its request gave up.
    case 'job':
    case 'error':
      void jobs.onReply(msg);
      break;
    default: {
      const unknown = msg as { type: string; id?: unknown };
      const id = typeof unknown.id === 'string' ? unknown.id : undefined;
      link.send(errorMsg('unknown_type', `Unknown message type "${unknown.type}".`, id));
    }
  }
}

async function startIfEnabled(): Promise<void> {
  if (!(await isBridgeEnabled())) link.stop();
  // Kept for the browser session: a worker that wakes up must not start a closed app's host again.
  else if ((await getConnection()).state !== 'app_not_running') link.start();
  await syncProbeAlarm();
}

let alarmSync: Promise<void> = Promise.resolve();

/** Keeps the local probe alarm active only while auto-reconnect is on and the app is closed. */
function syncProbeAlarm(): Promise<void> {
  // One at a time, or an older call that read an older state could finish last.
  alarmSync = alarmSync.then(syncProbeAlarmNow).catch(() => undefined);
  return alarmSync;
}

async function syncProbeAlarmNow(): Promise<void> {
  const shouldProbe =
    !link.isOpen &&
    (await isBridgeEnabled()) &&
    (await isAutoReconnectOn()) &&
    (await getConnection()).state === 'app_not_running';
  if (!shouldProbe) {
    await chrome.alarms.clear(LOCAL_PROBE.alarmName);
    return;
  }
  const existing = await chrome.alarms.get(LOCAL_PROBE.alarmName);
  if (!existing) {
    await chrome.alarms.create(LOCAL_PROBE.alarmName, {
      delayInMinutes: LOCAL_PROBE.alarmMinutes,
      periodInMinutes: LOCAL_PROBE.alarmMinutes,
    });
  }
}

let probing = false;

/** Checks 127.0.0.1 once; calls the normal connect path only when JobFinder itself answers. */
async function probeAndConnect(): Promise<boolean> {
  if (probing) return false;
  probing = true;
  try {
    if (!(await mayProbe())) {
      await syncProbeAlarm();
      return false;
    }
    const found = await probeLocalApp();
    if (found === 'closed') await clearProbeBackoff(); // The app quit, so its next start is a fresh one.
    // The user may have changed something, or the app may have quit, while the check ran.
    if (found !== 'jobfinder' || (await isBackingOff()) || !(await mayProbe())) return false;
    link.start();
    void link.settled(LOCAL_PROBE.connectTimeoutMs).then(async (info) => {
      if (info.state === 'app_not_running') await countFailedConnect();
    });
    return true;
  } finally {
    probing = false;
  }
}

async function mayProbe(): Promise<boolean> {
  if (!(await isBridgeEnabled()) || !(await isAutoReconnectOn())) return false;
  const { state, closedAt } = await getConnection();
  if (state !== 'app_not_running' || link.isOpen) return false;
  return closedAt === undefined || !isWithin(closedAt, LOCAL_PROBE.cooldownMs);
}

/**
 * True for a while after JobFinder answered on 127.0.0.1 but its helper could not reach it. Without
 * this the browser would start a new JobFinder.exe every minute for as long as that lasts.
 */
async function isBackingOff(): Promise<boolean> {
  const backoff = await getProbeBackoff();
  if (!backoff) return false;
  const { minMs, maxMs } = LOCAL_PROBE.failedConnect;
  return isWithin(backoff.failedAt, Math.min(minMs * 2 ** backoff.failures, maxMs));
}

async function countFailedConnect(): Promise<void> {
  const failures = ((await getProbeBackoff())?.failures ?? 0) + 1;
  await setProbeBackoff({ failures, failedAt: Date.now() });
}

// Runs on every worker wake-up; an open native port then keeps the worker alive.
void startIfEnabled();
void chrome.alarms.create(RECONNECT.alarmName, { periodInMinutes: RECONNECT.alarmMinutes });

chrome.alarms.onAlarm.addListener((alarm) => {
  if (alarm.name === RECONNECT.alarmName && !link.isOpen) void startIfEnabled();
  else if (alarm.name === LOCAL_PROBE.alarmName) void probeAndConnect();
});

onBridgeEnabledChange(() => void startIfEnabled());
onAutoReconnectChange(() => void syncProbeAlarm());

// The form content script follows the sites that are on.
const syncForms = () => void forms.syncContentScript().catch(() => undefined);
syncForms();
onSitesChange(syncForms);
chrome.permissions.onAdded.addListener(() => {
  syncForms();
  void syncProbeAlarm();
});
chrome.permissions.onRemoved.addListener(() => {
  syncForms();
  void hasLocalProbePermission().then(async (has) => {
    if (!has) await setAutoReconnectEnabled(false);
    await syncProbeAlarm();
  });
});

chrome.tabs.onUpdated.addListener((tabId, info) => {
  // `url` is only reported for sites we hold a permission for, which is exactly the watched set.
  if (info.url && !reader.owns(tabId)) void jobs.lookup(tabId, info.url, RECONNECT.visitGapMs);
});

chrome.tabs.onRemoved.addListener((tabId) => void jobs.forget(tabId));

chrome.runtime.onMessage.addListener((request: UiRequest, sender, sendResponse) => {
  if (sender.id !== chrome.runtime.id) return false;
  if (request.kind === 'reconnect') {
    void isBridgeEnabled().then(async (enabled) => {
      if (!enabled) {
        link.stop();
        sendResponse({ state: 'off' });
        return;
      }
      sendResponse(await link.restart());
    });
    return true;
  }
  if (request.kind === 'autofillTab' || request.kind === 'autofill') {
    const tabId = request.kind === 'autofillTab' ? request.tabId : sender.tab?.id;
    if (tabId === undefined) return false;
    void forms
      .autofill(tabId)
      .catch(() => ({ problem: 'failed' as const, filled: 0, kept: 0, failed: 0, unmatched: 0, files: [] }))
      .then(sendResponse);
    return true;
  }
  if (request.kind === 'formSubmitted') {
    void forms.saved(sender.url, sender.tab?.url, request.fields).catch(() => undefined);
    return false;
  }
  if (request.kind === 'draftAnswer') {
    void forms
      .draft(sender.tab?.url, sender.url, request.field, request.current)
      .catch(() => ({ problem: 'failed' as const }))
      .then(sendResponse);
    return true;
  }
  if (request.kind === 'lookupTab') {
    void jobs.lookup(request.tabId, request.url).then(() => sendResponse());
    return true;
  }
  if (__E2E__ && request.kind === 'e2eProbeNow') {
    void probeAndConnect().then(sendResponse);
    return true;
  }
  return false;
});
