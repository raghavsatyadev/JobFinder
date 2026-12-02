# Settings for AI agents

Every JobFinder setting can be saved to one plain JSON file, edited, and loaded back. The format is
[settings.schema.json](settings.schema.json). JobFinder has no account, so this file is the whole
configuration of the computer app (the phone app takes its settings from the paired computer).

## Over MCP

Connect the agent as in [AI agents (MCP)](guides/ai-agents.md), then use:

| Tool | What it does |
| --- | --- |
| `export_settings_json` | Writes every setting to a new `.json` file (`path`). `include_api_keys` (default true) also writes the online API keys. |
| `import_settings_json` | Loads such a file (`path`). Only the parts in the file change; a part left out or `null` stays as it is. API keys in it are added to the computer's key store. A part with a bad value is skipped and listed in `errors`; the rest still apply. It returns `{"ok", "applied", "ignored", "errors", "searchesAdded", "apiKeysRestored"}`. |
| `get_all_settings` | Reads every setting in one answer, without keys. |

Only the file's path passes through MCP, never its contents. The file is **not encrypted**: with API
keys it holds them in plain text, so keep it private. For a locked copy use `export_settings_backup`
instead.

## The file

It is the same JSON as a settings backup, plus `$schema` and `apiKeys`:

| Key | Part |
| --- | --- |
| `searches` | Saved job searches: title, URL and job board |
| `matching` | The AI filter |
| `scanner` | Scan schedule, sound, in-app browser, concurrency, how long excluded jobs are kept, AI pause, translation |
| `resume`, `resumeProfile` | Resume text, LinkedIn data and resume PDF preferences |
| `server` | The phone API's port and network |
| `ai`, `aiRouting` | AI provider and model, and which AI does which work |
| `prompts` | AI instructions the user edited |
| `detailLayout` | The job page's section order and hidden sections |
| `apiKeys` | Online API keys with their secrets |

`kind` must stay `"settings"` and `formatVersion` `1`. The exact fields of each part are the Kotlin classes in
`shared/src/commonMain/kotlin/io/github/raghavsatyadev/jobfinder/shared/model/` (`Backup.kt` and the
classes it names); export once to see real values before editing. Jobs, site sign-ins and the
phone pairing token are never in the file.
