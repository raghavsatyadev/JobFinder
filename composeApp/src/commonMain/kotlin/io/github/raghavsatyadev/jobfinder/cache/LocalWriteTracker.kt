@file:OptIn(ExperimentalAtomicApi::class)

package io.github.raghavsatyadev.jobfinder.cache

import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.incrementAndFetch
import kotlinx.collections.immutable.persistentHashMapOf

/**
 * Tracks local job mutations by a monotonic sequence number so an in-flight [PhoneSync] that
 * started fetching before a local write does not overwrite or drop the updated job.
 */
internal class LocalWriteTracker {
  private val seq = AtomicLong(0)
  private val writes = AtomicReference(persistentHashMapOf<Pair<String, Long>, Long>())

  fun marker(): Long = seq.load()

  fun mark(computer: String, id: Long) {
    val next = seq.incrementAndFetch()
    while (true) {
      val current = writes.load()
      if (writes.compareAndSet(current, current.put(computer to id, next))) break
    }
  }

  fun writtenSince(computer: String, since: Long): Set<Long> {
    if (since == Long.MAX_VALUE) return emptySet()
    return writes
      .load()
      .entries
      .filter { (key, value) -> key.first == computer && value > since }
      .map { it.key.second }
      .toSet()
  }

  fun forget(computer: String) {
    while (true) {
      val current = writes.load()
      val next =
        current.entries.fold(current) { acc, (key, _) ->
          if (key.first == computer) acc.remove(key) else acc
        }
      if (writes.compareAndSet(current, next)) break
    }
  }
}
