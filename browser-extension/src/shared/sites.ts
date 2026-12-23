// Per-site switches. A site is on only when it is in settings AND its host permission is granted,
// so a popup that closes mid-prompt can never leave a half-enabled site behind.
import { getSites, isAutoReconnectEnabled, setSites } from './settings';

/** Job boards offered in the options page; any other site can be turned on from the popup. */
export const KNOWN_SITES = [
  'linkedin.com',
  'glassdoor.com',
  'glassdoor.co.in',
  'ambitionbox.com',
  'naukri.com',
  'indeed.com',
  'wellfound.com',
];

/**
 * Hiring systems (ATS) that host company career pages and application forms, often inside an
 * iframe on the company's own site. Kept apart from [KNOWN_SITES] so sign-in sharing never covers them.
 */
export const ATS_SITES = [
  'greenhouse.io',
  'lever.co',
  'ashbyhq.com',
  'myworkdayjobs.com',
  'myworkdaysite.com',
  'smartrecruiters.com',
  'icims.com',
  'jobvite.com',
  'workable.com',
  'bamboohr.com',
  'recruitee.com',
  'breezy.hr',
  'teamtailor.com',
  'personio.com',
  'personio.de',
  'applytojob.com',
  'taleo.net',
  'successfactors.com',
  'darwinbox.in',
  'keka.com',
  'zohorecruit.com',
  'zohorecruit.in',
  'freshteam.com',
  'rippling.com',
  'recooty.com',
  'pyjamahr.com',
];

export const ALL_URLS = '<all_urls>';

export function originsFor(site: string): string[] {
  return [`*://${site}/*`, `*://*.${site}/*`];
}

function hostMatches(host: string, site: string): boolean {
  return host === site || host.endsWith(`.${site}`);
}

function hostOf(url: string): string | undefined {
  try {
    const parsed = new URL(url);
    return parsed.protocol === 'https:' || parsed.protocol === 'http:' ? parsed.hostname : undefined;
  } catch {
    return undefined;
  }
}

/** This computer's own addresses. */
export function isLoopback(host: string): boolean {
  return /^127\./.test(host) || host === '[::1]' || host === 'localhost' || host.endsWith('.localhost');
}

/** The site a URL belongs to: a known board or ATS if it matches, else the host without "www.". */
export function siteForUrl(url: string): string | undefined {
  const host = hostOf(url);
  if (!host) return undefined;
  const known = [...KNOWN_SITES, ...ATS_SITES].find((site) => hostMatches(host, site));
  return known ?? host.replace(/^www\./, '');
}

export async function isSiteOn(site: string): Promise<boolean> {
  if (!(await getSites()).includes(site)) return false;
  return chrome.permissions.contains({ origins: originsFor(site) });
}

/** True when the URL belongs to a site that is on. */
export async function isUrlWatched(url: string): Promise<boolean> {
  const host = hostOf(url);
  if (!host) return false;
  const site = (await getSites()).find((s) => hostMatches(host, s));
  return site !== undefined && chrome.permissions.contains({ origins: originsFor(site) });
}

/** Call from a click handler: Chrome only shows the permission prompt on a user gesture. */
export async function turnSiteOn(site: string): Promise<boolean> {
  await setSites([...(await getSites()), site]);
  const granted = await chrome.permissions.request({ origins: originsFor(site) });
  if (!granted) await turnSiteOff(site);
  return granted;
}

/** Turns [sites] on with one permission prompt; returns whether it was granted. Click handlers only. */
export async function turnSitesOn(sites: string[]): Promise<boolean> {
  const before = await getSites();
  await setSites([...before, ...sites]);
  const granted = await chrome.permissions.request({ origins: sites.flatMap(originsFor) });
  if (!granted) await setSites(before);
  return granted;
}

export async function turnSitesOff(sites: string[]): Promise<void> {
  await setSites((await getSites()).filter((s) => !sites.includes(s)));
  await chrome.permissions.remove({ origins: sites.flatMap(originsFor) }).catch(() => false);
}

/** True when every one of [sites] is on. */
export async function areSitesOn(sites: string[]): Promise<boolean> {
  const on = await getSites();
  if (!sites.every((s) => on.includes(s))) return false;
  return chrome.permissions.contains({ origins: sites.flatMap(originsFor) });
}

export async function turnSiteOff(site: string): Promise<void> {
  await setSites((await getSites()).filter((s) => s !== site));
  // Auto-reconnect still needs the permission for this computer.
  if (isLoopback(site) && (await isAutoReconnectEnabled())) return;
  // Fails harmlessly when the origin is only covered by the fallback reader's <all_urls> grant.
  await chrome.permissions.remove({ origins: originsFor(site) }).catch(() => false);
}
