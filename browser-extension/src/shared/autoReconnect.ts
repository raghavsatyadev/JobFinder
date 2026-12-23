// Opt-in local auto-reconnect: requests only `http://127.0.0.1/*` on a user click so the worker
// can check whether the JobFinder desktop app restarted without launching JobFinder.exe itself.
import { LOCAL_PROBE } from './constants';
import { isAutoReconnectEnabled, onAutoReconnectChange, setAutoReconnectEnabled } from './settings';
import { isUrlWatched } from './sites';
import { getConnection, onConnectionChange, type ConnectionInfo } from './state';

const TEXT = {
  denied: 'Permission was denied. Turn this switch on again to allow checking for JobFinder on this PC.',
  waiting: 'Checks this PC once a minute and connects after you open JobFinder.',
  unsupported:
    'The running JobFinder app cannot be checked, so this will not work with it. Update the app, or restart it if it is up to date.',
};

export function hasLocalProbePermission(): Promise<boolean> {
  return chrome.permissions.contains({ origins: [LOCAL_PROBE.origin] });
}

/** True only when both the setting and the `http://127.0.0.1/*` host permission are present. */
export async function isAutoReconnectOn(): Promise<boolean> {
  if (!(await isAutoReconnectEnabled())) return false;
  return hasLocalProbePermission();
}

/**
 * Call from a click handler: Chrome only shows the permission prompt on a user gesture. The setting
 * is saved first because the prompt can close the popup, which ends this code before the answer;
 * the worker then starts checking when the permission arrives.
 */
async function enableAutoReconnect(): Promise<boolean> {
  // Not awaited before the request, which would use up the user gesture.
  const saved = setAutoReconnectEnabled(true);
  const granted = await chrome.permissions.request({ origins: [LOCAL_PROBE.origin] }).catch(() => false);
  await saved;
  if (!granted) await setAutoReconnectEnabled(false);
  return granted;
}

async function disableAutoReconnect(): Promise<void> {
  await setAutoReconnectEnabled(false);
  // The user may have turned on a site at this address, which needs the same permission.
  if (await isUrlWatched(LOCAL_PROBE.siteUrl)) return;
  // Fails harmlessly when `http://127.0.0.1/*` is also covered by the fallback reader's `<all_urls>`.
  await chrome.permissions.remove({ origins: [LOCAL_PROBE.origin] }).catch(() => false);
}

/** Wires the switch and the note under it; the popup and the options page show the same pair. */
export async function initAutoReconnectSwitch(toggle: HTMLInputElement, note: HTMLElement): Promise<void> {
  let busy = false;
  let connection: ConnectionInfo = await getConnection();
  // Left on by a prompt that was denied after the popup had closed.
  if ((await isAutoReconnectEnabled()) && !(await hasLocalProbePermission())) await setAutoReconnectEnabled(false);

  const showNote = () => {
    if (!toggle.checked) note.textContent = '';
    else if (connection.state === 'connected' && connection.canProbe === false) note.textContent = TEXT.unsupported;
    else if (connection.state === 'app_not_running') note.textContent = TEXT.waiting;
    else note.textContent = '';
  };
  const sync = async () => {
    if (busy) return;
    const on = await isAutoReconnectOn();
    if (busy) return;
    const changed = toggle.checked !== on;
    toggle.checked = on;
    if (on || changed) showNote(); // Otherwise a "denied" note would vanish before it is read.
  };
  await sync();
  onAutoReconnectChange(() => void sync());
  chrome.permissions.onAdded.addListener(() => void sync());
  chrome.permissions.onRemoved.addListener(() => void sync());
  onConnectionChange((info) => {
    connection = info;
    if (!busy && toggle.checked) showNote();
  });

  toggle.addEventListener('change', async () => {
    const wanted = toggle.checked;
    const hadFocus = document.activeElement === toggle;
    busy = true;
    toggle.disabled = true;
    note.textContent = '';
    try {
      if (wanted) toggle.checked = await enableAutoReconnect();
      else await disableAutoReconnect();
    } finally {
      busy = false;
      toggle.disabled = false;
      if (hadFocus) toggle.focus(); // A disabled control loses the keyboard focus.
    }
    if (wanted && !toggle.checked) note.textContent = TEXT.denied;
    else showNote();
  });
}
