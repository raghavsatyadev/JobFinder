// Cheap loopback health probe used only when the user enabled auto-reconnect and the app is closed.
// Strictly verifies the JSON answer came from JobFinder before the worker calls connectNative.
import { LOCAL_PROBE } from '../shared/constants';
import { getProbePort } from '../shared/settings';

/** `closed`: nothing listens on the port. `other`: something does, but it is not JobFinder. */
export type ProbeResult = 'jobfinder' | 'other' | 'closed';

function isJobFinderHealth(value: unknown): boolean {
  if (typeof value !== 'object' || value === null) return false;
  const obj = value as { status?: unknown; app?: unknown };
  return obj.status === 'ok' && obj.app === 'jobfinder';
}

/** Asks JobFinder's health route on 127.0.0.1. Callers check that auto-reconnect is on. */
export async function probeLocalApp(): Promise<ProbeResult> {
  const port = await getProbePort();
  try {
    const res = await fetch(`http://127.0.0.1:${port}${LOCAL_PROBE.path}`, {
      method: 'GET',
      cache: 'no-store',
      credentials: 'omit',
      redirect: 'manual',
      signal: AbortSignal.timeout(LOCAL_PROBE.timeoutMs),
    });
    if (!res.ok) return 'other';
    const contentType = res.headers.get('content-type') ?? '';
    if (!contentType.toLowerCase().includes('application/json')) return 'other';
    return isJobFinderHealth(await res.json()) ? 'jobfinder' : 'other';
  } catch (e) {
    // fetch rejects with a TypeError when nothing answers; a timeout or broken JSON is another program.
    return e instanceof TypeError ? 'closed' : 'other';
  }
}
