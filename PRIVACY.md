# Privacy

- No account, telemetry or server of ours.
- Your data stays in one folder on your computer: `%LOCALAPPDATA%\jobfinder-data`
  (`~/.jobfinder-data` on Linux), in an encrypted local database (also encrypted on Android).
- Job boards see the same requests your own browser makes when you search.
- The phone talks to the computer only on your local network, after you allow it there.
- Online AI is off until you add a key. Keys stay on the computer, protected by Windows DPAPI (or
  macOS Keychain), and go only into locked backups made on the computer. On Linux there is no
  system key store yet, so only the local Ollama model is available there.
- The browser extension has permission to contact 127.0.0.1, which is this computer only, so it can reconnect to the JobFinder desktop app. It does not use this permission to contact any other computer. It never sends a form.

Full policy: <https://raghavsatyadev.github.io/projects/jobfinder/privacy/>
