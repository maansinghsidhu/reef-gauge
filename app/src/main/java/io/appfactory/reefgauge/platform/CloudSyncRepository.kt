package io.appfactory.reefgauge.platform

import kotlinx.coroutines.flow.StateFlow

enum class CloudSyncStatus {
    IDLE,
    SYNCING,
    SYNCED,
    ERROR,
}

data class CloudSyncState(
    val status: CloudSyncStatus = CloudSyncStatus.IDLE,
    val lastSyncedAtMs: Long? = null,
    val syncedItemCount: Int = 0,
    val message: String? = null,
)

/**
 * Optional cloud backup & preferences sync abstraction.
 * `foss` stays 100% local; `play` syncs strictly to ReefGauge's named Firestore database.
 */
interface CloudSyncRepository {
    val syncState: StateFlow<CloudSyncState>

    suspend fun syncNow(uid: String): Result<CloudSyncState>

    suspend fun deleteUserCloudData(uid: String): Result<Unit>

    suspend fun resetLocalSyncMetadata()
}
