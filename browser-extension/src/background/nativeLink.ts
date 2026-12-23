// Owns the native messaging port: connect, handshake, reconnect with backoff, publish state.
// The native host is a JobFinder.exe process, so the port is closed, and this class does not open it
// again by itself, while the app is closed. Otherwise the browser would keep starting JobFinder.exe
// after Quit. With auto-reconnect on, the worker (index.ts) asks for it once the app is seen running.
import { HOST_NAME, PROTOCOL_VERSION, RECONNECT } from '../shared/constants';
import { errorMsg, newId, type ExtToHost, type HostToExt } from '../shared/protocol';
import { isBridgeEnabled, setProbePort } from '../shared/settings';
import { getConnection, isWithin, setConnection, type ConnectionInfo } from '../shared/state';

export class NativeLink {
  private port: chrome.runtime.Port | null = null;
  private retryMs = RECONNECT.minMs;
  private retryTimer: ReturnType<typeof setTimeout> | undefined;
  private info: ConnectionInfo = { state: 'connecting' };
  private waiters: Array<(info: ConnectionInfo) => void> = [];
  /** Called whenever the open port goes away, on purpose or not. */
  onClosed: (() => void) | undefined;
  /** Called whenever the published connection state changes. */
  onStateChange: ((info: ConnectionInfo) => void) | undefined;

  constructor(private readonly onMessage: (msg: HostToExt) => void) {}

  get isOpen(): boolean {
    return this.port !== null;
  }

  /** Connects unless a port is already open. */
  start(): void {
    this.clearRetry();
    if (!this.port) this.connect();
  }

  /**
   * Opens the port for something that needs the app, and resolves once the attempt settles. Does
   * nothing when the app was found closed less than [minGapMs] ago.
   */
  async ensure(minGapMs = 0): Promise<void> {
    if (this.port && this.info.state !== 'connecting') return;
    if (!(await isBridgeEnabled())) return;
    if (!this.port) {
      const { closedAt } = await getConnection();
      if (closedAt !== undefined && isWithin(closedAt, minGapMs)) return;
    }
    this.start();
    await this.settled();
  }

  stop(): void {
    this.clearRetry();
    this.drop();
    this.publish({ state: 'off' });
  }

  /** Drops any port and connects again now; resolves once the attempt settles or times out. */
  restart(): Promise<ConnectionInfo> {
    this.retryMs = RECONNECT.minMs;
    this.clearRetry();
    this.drop();
    this.connect();
    return this.settled();
  }

  /** The state once it is no longer `connecting`, or after [timeoutMs]. */
  settled(timeoutMs = 5_000): Promise<ConnectionInfo> {
    if (this.info.state !== 'connecting') return Promise.resolve(this.info);
    return new Promise((resolve) => {
      const timer = setTimeout(() => resolve(this.info), timeoutMs);
      this.waiters.push((info) => {
        clearTimeout(timer);
        resolve(info);
      });
    });
  }

  /** Returns false when there is no open port; callers treat that as "not connected". */
  send(msg: ExtToHost): boolean {
    if (!this.port) return false;
    try {
      this.port.postMessage(msg);
      return true;
    } catch {
      return false;
    }
  }

  private connect(): void {
    const port = chrome.runtime.connectNative(HOST_NAME);
    this.port = port; // Before publishing: listeners look at isOpen.
    this.publish({ state: 'connecting' });
    port.onMessage.addListener((raw: unknown) => this.handle(raw));
    port.onDisconnect.addListener(() => {
      const reason = chrome.runtime.lastError?.message ?? '';
      if (this.port !== port) return; // A port we dropped on purpose.
      this.port = null;
      this.onClosed?.();
      const info = stateFromDisconnect(reason);
      this.publish(info);
      // The host exited, perhaps ended by the user: starting it again is not ours to decide.
      if (info.state !== 'app_not_running') this.scheduleRetry();
    });
    this.send({
      v: PROTOCOL_VERSION,
      type: 'hello',
      id: newId(),
      extensionVersion: chrome.runtime.getManifest().version,
      browser: navigator.userAgent.includes(' Edg/') ? 'edge' : 'chrome',
    });
  }

  private handle(raw: unknown): void {
    const msg = raw as (Partial<HostToExt> & { id?: unknown }) | null;
    if (typeof msg !== 'object' || msg === null || typeof msg.type !== 'string') {
      this.send(errorMsg('bad_request', 'A message must be a JSON object with a string "type".'));
      return;
    }
    if (msg.v !== PROTOCOL_VERSION) {
      // Never answer an error with an error, or two mismatched peers would loop forever.
      if (msg.type !== 'error') {
        const id = typeof msg.id === 'string' ? msg.id : undefined;
        this.send(errorMsg('unsupported_version', `Protocol version ${String(msg.v)} is not supported; use 1.`, id));
      }
      return;
    }
    if (msg.type === 'hello') {
      this.retryMs = RECONNECT.minMs;
      this.onAppState(msg.appRunning !== false, msg.appVersion, msg.probePort);
    } else if (msg.type === 'status') {
      this.onAppState(msg.appRunning === true, msg.appVersion ?? this.info.appVersion, msg.probePort);
    } else {
      this.onMessage(msg as HostToExt);
    }
  }

  /** The host exits once its port closes, so no JobFinder.exe stays behind after the app quits. */
  private onAppState(appRunning: boolean, appVersion: string | undefined, probePort: unknown): void {
    const version = appVersion ? { appVersion } : {};
    if (!appRunning) {
      this.drop();
      this.publish({ state: 'app_not_running', ...version });
      return;
    }
    const canProbe = typeof probePort === 'number';
    if (canProbe) void setProbePort(probePort);
    this.publish({ state: 'connected', ...version, canProbe });
  }

  private publish(next: ConnectionInfo): void {
    const info = next.state === 'app_not_running' ? { ...next, closedAt: Date.now() } : next;
    this.info = info;
    void setConnection(info);
    this.onStateChange?.(info);
    if (info.state === 'connecting') return;
    const waiters = this.waiters;
    this.waiters = [];
    waiters.forEach((resolve) => resolve(info));
  }

  private drop(): void {
    const port = this.port;
    this.port = null;
    port?.disconnect();
    if (port) this.onClosed?.();
  }

  private scheduleRetry(): void {
    this.clearRetry();
    this.retryTimer = setTimeout(() => this.start(), this.retryMs);
    this.retryMs = Math.min(this.retryMs * 2, RECONNECT.maxMs);
  }

  private clearRetry(): void {
    clearTimeout(this.retryTimer);
    this.retryTimer = undefined;
  }
}

/** Maps Chrome's onDisconnect error text to a state the UI can explain. */
function stateFromDisconnect(reason: string): ConnectionInfo {
  if (/not found|failed to start/i.test(reason)) return { state: 'host_not_installed', detail: reason };
  if (/forbidden/i.test(reason)) return { state: 'forbidden', detail: reason };
  return { state: 'app_not_running', detail: reason };
}
