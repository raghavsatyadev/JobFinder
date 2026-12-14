package io.github.raghavsatyadev.jobfinder.update

import org.koin.core.module.Module

/**
 * Google Play updates the Prod build: no self-updater is bound, so the app shows no update UI,
 * never calls GitHub and never links AppKit's installer (it is Dev/Git only).
 */
@Suppress("UnusedReceiverParameter") internal fun Module.bindSelfUpdater() = Unit
