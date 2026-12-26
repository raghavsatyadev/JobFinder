// Toolbar popup: connection state, the current tab's job, and the switch for the current site.
import { initAutoReconnectSwitch } from '../shared/autoReconnect';
import { applyTheme, getTheme, onThemeChange } from '../shared/settings';
import { isSiteOn, siteForUrl, turnSiteOff, turnSiteOn } from '../shared/sites';
import { getConnection, getTabJob, onConnectionChange, onTabJobChange, type ConnectionInfo, type TabJob } from '../shared/state';
import { renderStatus } from '../shared/statusText';
import { describeAutofill } from '../shared/formText';
import { autofillTab, lookupTab, reconnect } from '../shared/ui-messages';

const byId = <T extends HTMLElement>(id: string) => document.getElementById(id) as T;

const status = byId('status');
const retry = byId<HTMLButtonElement>('retry');
const autoReconnectRow = byId('auto-reconnect-row');
const autoReconnectToggle = byId<HTMLInputElement>('auto-reconnect-toggle');
const autoReconnectNote = byId('auto-reconnect-note');
const jobSection = byId('job-section');
const siteSection = byId('site-section');
const siteToggle = byId<HTMLInputElement>('site-toggle');
const formSection = byId('form-section');
const autofill = byId<HTMLButtonElement>('autofill');
const autofillResult = byId('autofill-result');

async function init(): Promise<void> {
  applyTheme(await getTheme());
  onThemeChange((theme) => applyTheme(theme));

  const showConnection = (info: ConnectionInfo) => {
    renderStatus(status, info);
    const hideAuto = info.state === 'off' || info.state === 'host_not_installed' || info.state === 'forbidden';
    autoReconnectRow.hidden = hideAuto;
    autoReconnectNote.hidden = hideAuto;
  };
  const connection = await getConnection();
  showConnection(connection);
  onConnectionChange(showConnection);

  void initAutoReconnectSwitch(autoReconnectToggle, autoReconnectNote);

  const tryAgain = async () => {
    retry.disabled = true;
    try {
      showConnection(await reconnect());
    } catch {
      showConnection({ state: 'app_not_running', detail: 'Could not reconnect. Try again.' });
    } finally {
      retry.disabled = false;
    }
  };
  retry.addEventListener('click', () => void tryAgain());
  // Without auto-reconnect the extension does not look for a closed app; opening the popup does.
  if (connection.state === 'app_not_running') void tryAgain();
  byId('open-options').addEventListener('click', () => void chrome.runtime.openOptionsPage());

  const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
  const site = tab?.url ? siteForUrl(tab.url) : undefined;
  if (tab?.id === undefined || !tab.url || !site) return;
  const { id: tabId, url } = tab;

  byId('site-name').textContent = site;
  siteSection.hidden = false;
  siteToggle.checked = await isSiteOn(site);
  siteToggle.addEventListener('change', async () => {
    siteToggle.disabled = true;
    try {
      if (siteToggle.checked) siteToggle.checked = await turnSiteOn(site);
      else await turnSiteOff(site);
      await showJob(tabId, url, siteToggle.checked);
      formSection.hidden = !siteToggle.checked;
    } finally {
      siteToggle.disabled = false;
    }
  });

  formSection.hidden = !siteToggle.checked;
  autofill.addEventListener('click', async () => {
    autofill.disabled = true;
    autofillResult.textContent = 'Filling the form…';
    try {
      autofillResult.textContent = describeAutofill(await autofillTab(tabId));
    } catch {
      autofillResult.textContent = 'Could not fill this page. Refresh and try again.';
    } finally {
      autofill.disabled = false;
    }
  });

  onTabJobChange(tabId, (job) => renderJob(job?.url === url ? job : undefined));
  await showJob(tabId, url, siteToggle.checked);
}

async function showJob(tabId: number, url: string, siteOn: boolean): Promise<void> {
  jobSection.hidden = !siteOn;
  if (!siteOn) return;
  const job = await getTabJob(tabId);
  if (job?.url === url) renderJob(job);
  else await lookupTab(tabId, url); // The answer arrives through onTabJobChange.
}

function renderJob(job: TabJob | undefined): void {
  const found = job?.found === true;
  byId('job-empty').hidden = found;
  byId('job-details').hidden = !found;
  if (!found) return;
  byId('job-title').textContent = job.title || 'Untitled job';
  byId('job-company').textContent = job.company || 'Unknown';
  byId('job-score').textContent = typeof job.atsScore === 'number' ? `${Math.round(job.atsScore)} / 100` : 'Not scored yet';
}

void init();
