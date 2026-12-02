package io.appfactory.reefgauge.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-network FOSS cloud sync stub — all aquarium data remains 100% local on-device.
 */
class PlatformCloudSyncRepository : CloudSyncRepository {
    private val _syncState = MutableStateFlow(CloudSyncState())
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    override suspend fun syncNow(uid: String): Result<CloudSyncState> =
        Result.failure(UnsupportedOperationException("Use Local JSON Backup in the FOSS build."))

    override suspend fun deleteUserCloudData(uid: String): Result<Unit> = Result.success(Unit)

    override suspend fun resetLocalSyncMetadata() {
        _syncState.value = CloudSyncState(status = CloudSyncStatus.IDLE)
    }
}
