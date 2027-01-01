// The small "Autofill" and "AI help" buttons shown under a form field in focus, and the panel for
// their results. Lives in a shadow root so the page's styles never reach it. Nothing goes into a
// field until the user presses Insert, and nothing is ever submitted.
import { describeAutofill, describeProblem } from '../shared/formText';
import { areFieldButtonsOn, getTheme, onThemeChange, type ThemeMode } from '../shared/settings';
import type { AutofillResult, DraftResult, UiRequest } from '../shared/ui-messages';
import { describeControl, fillControl, isControl, typeOf, type Control } from './fields';

/** Field types the buttons appear for. */
const TEXT_TYPES = new Set(['text', 'email', 'tel', 'url', 'number', 'date', 'textarea', 'select', 'radio']);

const DRAFT_MIN_WIDTH = 320;
const DRAFT_MAX_WIDTH = 560;
const DRAFT_MAX_ROWS = 12;
const DRAFT_CHARS_PER_ROW = 60;

const STYLE = `
:host { all: initial; position: fixed; z-index: 2147483647; color-scheme: light; font: 13px/1.4 'Google Sans Flex', 'Google Sans', system-ui, 'Segoe UI', sans-serif; font-variant-numeric: tabular-nums; }
.box { color: #0B1220; background: #FFFFFF; border: 1px solid rgba(11,18,32,.14); border-radius: 14px; box-shadow: 0 4px 16px rgba(11,18,32,.14); padding: 4px; max-width: 360px; }
.row { display: flex; gap: 4px; }
button { font: inherit; font-weight: 600; border: none; border-radius: 999px; padding: 4px 10px; cursor: pointer; background: linear-gradient(135deg, #2563EB, #38BDF8); color: #07130D; }
button:hover { filter: brightness(1.06); }
button:focus-visible, textarea:focus-visible { outline: 2px solid #2563EB; outline-offset: 1px; }
button.plain { background: transparent; color: #2563EB; }
.panel { padding: 6px 4px 2px; }
.panel p { margin: 0 0 6px; }
.box.wide { box-sizing: border-box; max-width: none; }
textarea { box-sizing: border-box; width: 100%; min-height: 72px; max-height: 50vh; font: inherit; border: 1px solid rgba(11,18,32,.16); border-radius: 8px; padding: 6px; resize: vertical; color: inherit; background: transparent; }
.error { color: #DC2626; }
:host([data-theme='dark']) { color-scheme: dark; }
:host([data-theme='dark']) .box { color: #F2F6FF; background: #0C0F14; border-color: rgba(255,255,255,.14); box-shadow: 0 6px 20px rgba(0,0,0,.55); }
:host([data-theme='dark']) button { background: linear-gradient(135deg, #4B8CFF, #77C6FE); color: #07130D; }
:host([data-theme='dark']) button:hover { filter: brightness(1.08); }
:host([data-theme='dark']) button.plain { color: #77C6FE; background: transparent; }
:host([data-theme='dark']) textarea { border-color: rgba(255,255,255,.16); }
:host([data-theme='dark']) :is(button, textarea):focus-visible { outline-color: #77C6FE; }
:host([data-theme='dark']) .error { color: #FF8A7A; }`;

export class FieldButtons {
  private host: HTMLElement | null = null;
  private root: ShadowRoot | null = null;
  private field: Control | null = null;
  /** A draft or a message is showing: the box stays until the user closes it. */
  private pinned = false;
  private hideTimer: ReturnType<typeof setTimeout> | undefined;
  /** The field the box just handed the focus back to: no new box for that focus. */
  private returning: Control | null = null;
  private theme: ThemeMode = 'light';
  private themeReady = false;

  attach(doc: Document): void {
    if (!this.themeReady) {
      this.themeReady = true;
      void getTheme().then((theme) => this.setTheme(theme));
      onThemeChange((theme) => this.setTheme(theme));
    }
    doc.addEventListener('focusin', (e) => void this.onFocus(e.target), true);
    doc.addEventListener('focusout', (e) => this.onBlur(e.target), true);
    doc.addEventListener('keydown', (e) => {
      if (e.key === 'Escape' && this.host) this.hide(true);
    });
    const view = doc.defaultView;
    view?.addEventListener('scroll', () => this.place(), true);
    view?.addEventListener('resize', () => this.place());
  }

  private async onFocus(target: EventTarget | null): Promise<void> {
    if (target === this.host || !isControl(target)) return;
    if (target === this.returning) {
      this.returning = null;
      return;
    }
    if (this.pinned && this.field === target) return;
    if (!TEXT_TYPES.has(typeOf(target)) || !describeControl(target)) return;
    if (!(await areFieldButtonsOn())) return;
    clearTimeout(this.hideTimer);
    this.pinned = false;
    this.field = target;
    this.show(target);
    this.renderButtons();
    this.place();
  }

  private onBlur(target: EventTarget | null): void {
    if (target !== this.field || this.pinned) return;
    clearTimeout(this.hideTimer);
    // Long enough for a click on the box to land first.
    this.hideTimer = setTimeout(() => {
      if (!this.pinned && this.host?.ownerDocument.activeElement !== this.host) this.hide(false);
    }, 250);
  }

  private show(field: Control): void {
    const doc = field.ownerDocument;
    // A modal <dialog> (LinkedIn's Easy Apply) sits in the top layer and makes everything outside it
    // inert, so the buttons must live inside the dialog to be seen and clicked.
    const parent = field.closest('dialog[open]') ?? doc.body ?? doc.documentElement;
    if (this.host && this.host.parentElement === parent && this.host.isConnected) return;
    this.host?.remove();
    const host = doc.createElement('jobfinder-helper');
    host.setAttribute('data-jobfinder', 'buttons');
    host.dataset.theme = this.theme;
    const root = host.attachShadow({ mode: 'open' });
    const style = doc.createElement('style');
    style.textContent = STYLE;
    root.append(style);
    // Keeps the focus in the field when a button is pressed (but lets the draft box take it).
    host.addEventListener('mousedown', (e) => {
      if (!(e.composedPath()[0] instanceof (doc.defaultView ?? window).HTMLTextAreaElement)) e.preventDefault();
    });
    parent.append(host);
    this.host = host;
    this.root = root;
  }

  private setTheme(theme: ThemeMode): void {
    this.theme = theme;
    if (this.host) this.host.dataset.theme = theme;
  }

  private hide(refocus: boolean): void {
    const field = this.field;
    this.host?.remove();
    this.host = null;
    this.root = null;
    this.pinned = false;
    if (refocus && field) {
      this.returning = field;
      field.focus();
    }
  }

  /** Under the field, or above it when there is no room below. */
  private place(): void {
    const host = this.host;
    const field = this.field;
    if (!host || !field) return;
    if (!field.isConnected) {
      this.hide(false);
      return;
    }
    const view = field.ownerDocument.defaultView;
    const rect = anchorRect(field);
    const below = rect.bottom + 4;
    const height = host.getBoundingClientRect().height || 36;
    const top = below + height > (view?.innerHeight ?? 0) && rect.top > height + 4 ? rect.top - height - 4 : below;
    const width = host.getBoundingClientRect().width;
    const left = Math.max(4, Math.min(rect.left, (view?.innerWidth ?? 0) - width - 4));
    host.style.top = `${Math.round(top)}px`;
    host.style.left = `${Math.round(left)}px`;
    // Inside a transformed parent, `fixed` is relative to that parent: correct by the drift.
    const at = host.getBoundingClientRect();
    if (Math.abs(at.top - top) > 1 || Math.abs(at.left - left) > 1) {
      host.style.top = `${Math.round(2 * top - at.top)}px`;
      host.style.left = `${Math.round(2 * left - at.left)}px`;
    }
  }

  private box(): HTMLElement {
    const root = this.root!;
    root.querySelector('.box')?.remove();
    const box = root.ownerDocument.createElement('div');
    box.className = 'box';
    box.setAttribute('role', 'group');
    box.setAttribute('aria-label', 'JobFinder');
    root.append(box);
    return box;
  }

  private button(parent: HTMLElement, label: string, onClick: () => void, plain = false): HTMLButtonElement {
    const b = parent.ownerDocument.createElement('button');
    b.type = 'button';
    b.textContent = label;
    if (plain) b.className = 'plain';
    b.addEventListener('click', (e) => {
      e.preventDefault();
      e.stopPropagation();
      onClick();
    });
    parent.append(b);
    return b;
  }

  private renderButtons(): void {
    if (!this.root) return;
    const box = this.box();
    const row = box.ownerDocument.createElement('div');
    row.className = 'row';
    box.append(row);
    this.button(row, 'Autofill', () => void this.autofill());
    this.button(row, 'AI help', () => void this.draft());
  }

  private message(text: string, isError = false): void {
    if (!this.root) return;
    this.pinned = true;
    const box = this.box();
    const panel = box.ownerDocument.createElement('div');
    panel.className = 'panel';
    const p = box.ownerDocument.createElement('p');
    p.textContent = text;
    p.setAttribute('role', 'status');
    if (isError) p.className = 'error';
    panel.append(p);
    box.append(panel);
    this.button(panel, 'Close', () => this.hide(true), true);
    this.place();
  }

  private async autofill(): Promise<void> {
    this.message('Filling the form…');
    let result: AutofillResult;
    try {
      result = await chrome.runtime.sendMessage({ kind: 'autofill' } satisfies UiRequest);
    } catch {
      result = { problem: 'failed', filled: 0, kept: 0, failed: 0, unmatched: 0, files: [] };
    }
    this.message(describeAutofill(result), result.problem !== undefined);
  }

  private async draft(): Promise<void> {
    const field = this.field;
    const info = field ? describeControl(field) : undefined;
    if (!field || !info) return;
    this.message('Writing a draft… It can take a minute when the AI model has to load.');
    let result: DraftResult;
    try {
      const current = typeOf(field) === 'radio' || typeOf(field) === 'select' ? undefined : field.value || undefined;
      result = await chrome.runtime.sendMessage({ kind: 'draftAnswer', field: info, current } satisfies UiRequest);
    } catch {
      result = { problem: 'failed' };
    }
    if (this.field !== field || !this.root) return;
    if ('problem' in result) {
      this.message(describeProblem(result.problem), true);
      return;
    }
    this.showDraft(field, result.text);
  }

  /** The draft in an editable box; it goes into the field only on Insert. */
  private showDraft(field: Control, text: string): void {
    this.pinned = true;
    const box = this.box();
    const doc = box.ownerDocument;
    // As wide as the field (within reason), so a long answer reads like it will in the form.
    const fieldWidth = field.getBoundingClientRect().width;
    const viewWidth = doc.defaultView?.innerWidth ?? DRAFT_MAX_WIDTH;
    box.classList.add('wide');
    box.style.width = `${Math.round(Math.min(Math.max(fieldWidth, DRAFT_MIN_WIDTH), DRAFT_MAX_WIDTH, viewWidth - 8))}px`;
    const panel = doc.createElement('div');
    panel.className = 'panel';
    const p = doc.createElement('p');
    p.textContent = 'AI draft. Edit it, then insert it.';
    const area = doc.createElement('textarea');
    area.value = text;
    area.rows = Math.min(DRAFT_MAX_ROWS, Math.max(3, Math.ceil(text.length / DRAFT_CHARS_PER_ROW)));
    area.setAttribute('aria-label', 'AI draft');
    const row = doc.createElement('div');
    row.className = 'row';
    panel.append(p, area, row);
    box.append(panel);
    this.button(row, 'Insert', () => {
      const value = area.value.trim();
      if (value) fillControl(field, value);
      this.hide(true);
    });
    this.button(row, 'Cancel', () => this.hide(true), true);
    this.place();
    area.focus();
  }
}

/**
 * The area the buttons must not cover: a radio's whole group with its labels (so the chip sits under
 * the last option, not over "Yes"/"No"), otherwise the field itself.
 */
function anchorRect(field: Control): DOMRect {
  if (typeOf(field) !== 'radio' || !(field as HTMLInputElement).name) return field.getBoundingClientRect();
  const input = field as HTMLInputElement;
  const scope = input.form ?? input.closest('dialog[open]') ?? input.ownerDocument;
  const radios = [...scope.querySelectorAll<HTMLInputElement>(`input[type="radio"][name="${CSS.escape(input.name)}"]`)];
  const parts = radios.flatMap((r) => [r, ...(r.labels ? [...r.labels] : [])]);
  const rects = parts.map((p) => p.getBoundingClientRect()).filter((r) => r.width > 0 || r.height > 0);
  if (!rects.length) return field.getBoundingClientRect();
  const left = Math.min(...rects.map((r) => r.left));
  const top = Math.min(...rects.map((r) => r.top));
  const right = Math.max(...rects.map((r) => r.right));
  const bottom = Math.max(...rects.map((r) => r.bottom));
  return new DOMRect(left, top, right - left, bottom - top);
}
