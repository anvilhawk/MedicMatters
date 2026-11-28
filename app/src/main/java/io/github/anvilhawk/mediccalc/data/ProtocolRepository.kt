package io.github.anvilhawk.mediccalc.data

import android.content.Context
import io.github.anvilhawk.mediccalc.domain.AgencyProfile
import io.github.anvilhawk.mediccalc.domain.DripPreset
import io.github.anvilhawk.mediccalc.domain.MedicMath
import io.github.anvilhawk.mediccalc.domain.ProfileSeedSource
import io.github.anvilhawk.mediccalc.domain.SyringePreset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@OptIn(ExperimentalCoroutinesApi::class)
class ProtocolRepository(
    private val context: Context,
    private val dao: ProtocolDao
) {
    private val seedMutex = Mutex()
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val _activeProfileId = MutableStateFlow(
        prefs.getLong(KEY_ACTIVE_PROFILE_ID, DEFAULT_PROFILE_ID)
    )

    val profiles: Flow<List<AgencyProfile>> =
        dao.observeProfiles().map { list -> list.map { it.toDomain() } }

    val activeProfile: Flow<AgencyProfile?> =
        _activeProfileId.flatMapLatest { profileId ->
            dao.observeProfileById(profileId).map { it?.toDomain() }
        }

    val dripProtocols: Flow<List<DripPreset>> =
        _activeProfileId.flatMapLatest { profileId ->
            dao.observeDripProtocols(profileId).map { list -> list.map { it.toPreset() } }
        }

    val syringeProtocols: Flow<List<SyringePreset>> =
        _activeProfileId.flatMapLatest { profileId ->
            dao.observeSyringeProtocols(profileId).map { list -> list.map { it.toPreset() } }
        }

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            var resolvedProfileId = prefs.getLong(KEY_ACTIVE_PROFILE_ID, DEFAULT_PROFILE_ID)
            if (dao.countProfiles() == 0) {
                resolvedProfileId = dao.insertProfile(
                    AgencyProfile(id = 0L, name = DEFAULT_PROFILE_NAME).toEntity()
                )
            } else if (dao.getProfileById(resolvedProfileId) == null) {
                resolvedProfileId = dao.getFirstProfile()?.id ?: dao.insertProfile(
                    AgencyProfile(id = 0L, name = DEFAULT_PROFILE_NAME).toEntity()
                )
            }

            prefs.edit().putLong(KEY_ACTIVE_PROFILE_ID, resolvedProfileId).apply()
            _activeProfileId.value = resolvedProfileId

            val alreadySeeded = prefs.getBoolean(KEY_SEEDED, false)
            if (!alreadySeeded) {
                val dripCount = dao.countDripProtocols(resolvedProfileId)
                val syringeCount = dao.countSyringeProtocols(resolvedProfileId)
                if (dripCount == 0 && syringeCount == 0) {
                    dao.replaceProfileProtocols(
                        profileId = resolvedProfileId,
                        drips = defaultDripEntities(resolvedProfileId),
                        syringes = defaultSyringeEntities(resolvedProfileId)
                    )
                }
                prefs.edit()
                    .putBoolean(KEY_SEEDED, true)
                    .putBoolean(KEY_GENERIC_ADDED_V2, true)
                    .apply()
            } else if (!prefs.getBoolean(KEY_GENERIC_ADDED_V2, false)) {
                if (dao.countDripByName(resolvedProfileId, "Generic") == 0) {
                    val minOrder = dao.minDripSortOrder(resolvedProfileId)
                    MedicMath.findDripPreset("Generic")?.let { genericDrip ->
                        dao.insertDripProtocol(
                            genericDrip.copy(id = 0L, sortOrder = minOrder - 1)
                                .toEntity(profileId = resolvedProfileId, sortOrderOverride = minOrder - 1)
                        )
                    }
                }
                if (dao.countSyringeByName(resolvedProfileId, "Generic") == 0) {
                    val minOrder = dao.minSyringeSortOrder(resolvedProfileId)
                    MedicMath.findSyringePreset("Generic")?.let { genericSyringe ->
                        dao.insertSyringeProtocol(
                            genericSyringe.copy(id = 0L, sortOrder = minOrder - 1)
                                .toEntity(profileId = resolvedProfileId, sortOrderOverride = minOrder - 1)
                        )
                    }
                }
                prefs.edit().putBoolean(KEY_GENERIC_ADDED_V2, true).apply()
            }
        }
    }

    suspend fun switchProfile(profileId: Long) {
        seedMutex.withLock {
            val target = dao.getProfileById(profileId) ?: return
            prefs.edit().putLong(KEY_ACTIVE_PROFILE_ID, target.id).apply()
            _activeProfileId.value = target.id
        }
    }

    suspend fun createProfile(
        profile: AgencyProfile,
        seedSource: ProfileSeedSource
    ): Long {
        return seedMutex.withLock {
            val currentId = _activeProfileId.value
            val drips = when (seedSource) {
                ProfileSeedSource.DEFAULTS -> defaultDripEntities(0L)
                ProfileSeedSource.COPY_CURRENT -> dao.getDripProtocolsForProfile(currentId)
                ProfileSeedSource.EMPTY -> listOfNotNull(
                    MedicMath.findDripPreset("Generic")
                        ?.copy(id = 0L, sortOrder = 0)
                        ?.toEntity(profileId = 0L, sortOrderOverride = 0)
                )
            }
            val syringes = when (seedSource) {
                ProfileSeedSource.DEFAULTS -> defaultSyringeEntities(0L)
                ProfileSeedSource.COPY_CURRENT -> dao.getSyringeProtocolsForProfile(currentId)
                ProfileSeedSource.EMPTY -> listOfNotNull(
                    MedicMath.findSyringePreset("Generic")
                        ?.copy(id = 0L, sortOrder = 0)
                        ?.toEntity(profileId = 0L, sortOrderOverride = 0)
                )
            }
            val newId = dao.createProfileWithProtocols(
                profile = profile.copy(id = 0L).toEntity(),
                drips = drips,
                syringes = syringes
            )
            prefs.edit().putLong(KEY_ACTIVE_PROFILE_ID, newId).apply()
            _activeProfileId.value = newId
            newId
        }
    }

    suspend fun updateProfile(profile: AgencyProfile) {
        seedMutex.withLock {
            dao.updateProfile(profile.toEntity())
        }
    }

    suspend fun deleteProfile(profileId: Long): Boolean {
        return seedMutex.withLock {
            if (dao.countProfiles() <= 1) return@withLock false
            dao.deleteProfileAndProtocols(profileId)
            if (_activeProfileId.value == profileId) {
                val fallback = dao.getFirstProfile()
                if (fallback != null) {
                    prefs.edit().putLong(KEY_ACTIVE_PROFILE_ID, fallback.id).apply()
                    _activeProfileId.value = fallback.id
                }
            }
            true
        }
    }

    suspend fun saveDripProtocol(preset: DripPreset): Long {
        val profileId = _activeProfileId.value
        return if (preset.id > 0L) {
            dao.updateDripProtocol(preset.toEntity(profileId = profileId))
            preset.id
        } else {
            val nextOrder = dao.maxDripSortOrder(profileId) + 1
            dao.insertDripProtocol(
                preset.toEntity(profileId = profileId, sortOrderOverride = nextOrder).copy(id = 0L)
            )
        }
    }

    suspend fun deleteDripProtocol(id: Long) {
        dao.deleteDripProtocolById(id)
    }

    suspend fun saveSyringeProtocol(preset: SyringePreset): Long {
        val profileId = _activeProfileId.value
        return if (preset.id > 0L) {
            dao.updateSyringeProtocol(preset.toEntity(profileId = profileId))
            preset.id
        } else {
            val nextOrder = dao.maxSyringeSortOrder(profileId) + 1
            dao.insertSyringeProtocol(
                preset.toEntity(profileId = profileId, sortOrderOverride = nextOrder).copy(id = 0L)
            )
        }
    }

    suspend fun deleteSyringeProtocol(id: Long) {
        dao.deleteSyringeProtocolById(id)
    }

    suspend fun resetToDefaults() {
        seedMutex.withLock {
            val profileId = _activeProfileId.value
            dao.replaceProfileProtocols(
                profileId = profileId,
                drips = defaultDripEntities(profileId),
                syringes = defaultSyringeEntities(profileId)
            )
            prefs.edit()
                .putBoolean(KEY_SEEDED, true)
                .putBoolean(KEY_GENERIC_ADDED_V2, true)
                .apply()
        }
    }

    private fun defaultDripEntities(profileId: Long): List<DripProtocolEntity> =
        MedicMath.DRIP_PRESETS.mapIndexed { index, preset ->
            preset.copy(id = 0L, sortOrder = index)
                .toEntity(profileId = profileId, sortOrderOverride = index)
        }

    private fun defaultSyringeEntities(profileId: Long): List<SyringeProtocolEntity> =
        MedicMath.SYRINGE_PRESETS.mapIndexed { index, preset ->
            preset.copy(id = 0L, sortOrder = index)
                .toEntity(profileId = profileId, sortOrderOverride = index)
        }

    companion object {
        private const val PREFS_NAME = "medic_calc_protocol_prefs"
        private const val KEY_SEEDED = "protocols_seeded_v1"
        private const val KEY_GENERIC_ADDED_V2 = "generic_preset_added_v2"
        private const val KEY_ACTIVE_PROFILE_ID = "active_profile_id_v2"
        private const val DEFAULT_PROFILE_ID = 1L
        const val DEFAULT_PROFILE_NAME = "Default Agency"
    }
}
