// Options page: connection switch and test, per-site switches, form answers, fallback reader permission.
import { initAutoReconnectSwitch } from '../shared/autoReconnect';
import {
  applyTheme,
  areFieldButtonsOn,
  getSites,
  getTheme,
  isBridgeEnabled,
  isRecordingAnswers,
  onThemeChange,
  setBridgeEnabled,
  setFieldButtonsOn,
  setRecordingAnswers,
  setTheme,
} from '../shared/settings';
import {
  ALL_URLS,
  ATS_SITES,
  KNOWN_SITES,
  areSitesOn,
  isSiteOn,
  turnSiteOff,
  turnSiteOn,
  turnSitesOff,
  turnSitesOn,
} from '../shared/sites';
import { areSignInsShared, shareSignIns, stopSharingSignIns } from '../shared/signInSharing';
import { getConnection, onConnectionChange } from '../shared/state';
import { describeConnection, renderStatus } from '../shared/statusText';
import { reconnect } from '../shared/ui-messages';

const byId = <T extends HTMLElement>(id: string) => document.getElementById(id) as T;

async function initConnection(): Promise<void> {
  const status = byId('status');
  renderStatus(status, await getConnection());
  onConnectionChange((info) => renderStatus(status, info));

  const bridge = byId<HTMLInputElement>('bridge-toggle');
  bridge.checked = await isBridgeEnabled();
  bridge.addEventListener('change', () => void setBridgeEnabled(bridge.checked));

  const autoReconnect = byId<HTMLInputElement>('auto-reconnect-toggle');
  const syncAutoReconnect = () => (byId<HTMLFieldSetElement>('auto-reconnect').disabled = !bridge.checked);
  syncAutoReconnect(); // It does nothing while the connection is off.
  bridge.addEventListener('change', syncAutoReconnect);
  void initAutoReconnectSwitch(autoReconnect, byId('auto-reconnect-note'));

  const test = byId<HTMLButtonElement>('test');
  const result = byId('test-result');
  test.addEventListener('click', async () => {
    test.disabled = true;
    result.textContent = 'Testing…';
    const info = await reconnect();
    result.textContent = info.state === 'connected' ? 'It works.' : `Not working: ${describeConnection(info).label}.`;
    test.disabled = false;
  });
}

async function initSites(): Promise<void> {
  const others = (await getSites()).filter((site) => !ATS_SITES.includes(site));
  const boards = [...new Set([...KNOWN_SITES, ...others])].sort();
  await renderSwitches(byId('site-list'), boards);

  // Company career sites: one switch for every hiring system at once.
  byId('ats-names').textContent = ATS_SITES.join(', ');
  const ats = byId<HTMLInputElement>('ats-toggle');
  ats.checked = await areSitesOn(ATS_SITES);
  ats.addEventListener('change', async () => {
    ats.disabled = true;
    if (ats.checked) ats.checked = await turnSitesOn(ATS_SITES);
    else await turnSitesOff(ATS_SITES);
    ats.disabled = false;
  });
}

/** One switch per site in [list]. */
async function renderSwitches(list: HTMLElement, sites: string[]): Promise<void> {
  for (const site of sites) {
    const input = document.createElement('input');
    input.type = 'checkbox';
    input.setAttribute('role', 'switch');
    input.checked = await isSiteOn(site);
    input.addEventListener('change', async () => {
      input.disabled = true;
      if (input.checked) input.checked = await turnSiteOn(site);
      else await turnSiteOff(site);
      input.disabled = false;
    });

    const label = document.createElement('label');
    label.className = 'toggle';
    label.append(input, Object.assign(document.createElement('span'), { textContent: site }));
    const item = document.createElement('li');
    item.append(label);
    list.append(item);
  }
}

async function initReader(): Promise<void> {
  const reader = byId<HTMLInputElement>('reader-toggle');
  reader.checked = await chrome.permissions.contains({ origins: [ALL_URLS] });
  reader.addEventListener('change', async () => {
    reader.disabled = true;
    if (reader.checked) reader.checked = await chrome.permissions.request({ origins: [ALL_URLS] });
    else await chrome.permissions.remove({ origins: [ALL_URLS] });
    reader.disabled = false;
  });
}

async function initSignIns(): Promise<void> {
  byId('signins-section').hidden = false;
  const toggle = byId<HTMLInputElement>('signins-toggle');
  toggle.checked = await areSignInsShared();
  toggle.addEventListener('change', async () => {
    toggle.disabled = true;
    if (toggle.checked) toggle.checked = await shareSignIns();
    else await stopSharingSignIns();
    toggle.disabled = false;
  });
}

async function initForms(): Promise<void> {
  const record = byId<HTMLInputElement>('record-toggle');
  record.checked = await isRecordingAnswers();
  record.addEventListener('change', () => void setRecordingAnswers(record.checked));
  const buttons = byId<HTMLInputElement>('buttons-toggle');
  buttons.checked = await areFieldButtonsOn();
  buttons.addEventListener('change', () => void setFieldButtonsOn(buttons.checked));
}

async function initTheme(): Promise<void> {
  const toggle = byId<HTMLInputElement>('theme-toggle');
  const sync = (theme: 'light' | 'dark') => {
    applyTheme(theme);
    toggle.checked = theme === 'dark';
  };
  sync(await getTheme());
  onThemeChange(sync);
  toggle.addEventListener('change', () => {
    const theme = toggle.checked ? 'dark' : 'light';
    applyTheme(theme);
    void setTheme(theme);
  });
}

void initTheme();
void initConnection();
void initForms();
void initSites();
void initReader();
if (__SIGNINS__) void initSignIns(); // The store build has no Sign-ins section.
