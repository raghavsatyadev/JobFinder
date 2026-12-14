package io.github.raghavsatyadev.jobfinder.update

import androidx.core.content.FileProvider

/**
 * Shares the downloaded update APK with the package installer. Its own class, so no library's
 * `androidx.core.content.FileProvider` entry merges into it. Declared in src/Git and src/debug
 * only.
 */
class UpdateFileProvider : FileProvider()
