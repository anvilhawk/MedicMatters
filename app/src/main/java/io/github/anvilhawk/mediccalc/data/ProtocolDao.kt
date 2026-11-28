package io.github.anvilhawk.mediccalc.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProtocolDao {

    // --- Agency Profiles ---
    @Query("SELECT * FROM agency_profiles ORDER BY id ASC")
    fun observeProfiles(): Flow<List<AgencyProfileEntity>>

    @Query("SELECT * FROM agency_profiles WHERE id = :id LIMIT 1")
    fun observeProfileById(id: Long): Flow<AgencyProfileEntity?>

    @Query("SELECT * FROM agency_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Long): AgencyProfileEntity?

    @Query("SELECT * FROM agency_profiles ORDER BY id ASC LIMIT 1")
    suspend fun getFirstProfile(): AgencyProfileEntity?

    @Query("SELECT COUNT(*) FROM agency_profiles")
    suspend fun countProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(entity: AgencyProfileEntity): Long

    @Update
    suspend fun updateProfile(entity: AgencyProfileEntity)

    @Query("DELETE FROM agency_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    // --- Scoped Drip Protocols ---
    @Query("SELECT * FROM drip_protocols WHERE profileId = :profileId ORDER BY sortOrder ASC, id ASC")
    fun observeDripProtocols(profileId: Long): Flow<List<DripProtocolEntity>>

    @Query("SELECT * FROM drip_protocols WHERE profileId = :profileId ORDER BY sortOrder ASC, id ASC")
    suspend fun getDripProtocolsForProfile(profileId: Long): List<DripProtocolEntity>

    @Query("SELECT COUNT(*) FROM drip_protocols WHERE profileId = :profileId")
    suspend fun countDripProtocols(profileId: Long): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM drip_protocols WHERE profileId = :profileId")
    suspend fun maxDripSortOrder(profileId: Long): Int

    @Query("SELECT COALESCE(MIN(sortOrder), 0) FROM drip_protocols WHERE profileId = :profileId")
    suspend fun minDripSortOrder(profileId: Long): Int

    @Query("SELECT COUNT(*) FROM drip_protocols WHERE profileId = :profileId AND LOWER(name) = LOWER(:name)")
    suspend fun countDripByName(profileId: Long, name: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDripProtocol(entity: DripProtocolEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDripProtocols(entities: List<DripProtocolEntity>)

    @Update
    suspend fun updateDripProtocol(entity: DripProtocolEntity)

    @Query("DELETE FROM drip_protocols WHERE id = :id")
    suspend fun deleteDripProtocolById(id: Long)

    @Query("DELETE FROM drip_protocols WHERE profileId = :profileId")
    suspend fun deleteDripProtocolsForProfile(profileId: Long)

    // --- Scoped Syringe Protocols ---
    @Query("SELECT * FROM syringe_protocols WHERE profileId = :profileId ORDER BY sortOrder ASC, id ASC")
    fun observeSyringeProtocols(profileId: Long): Flow<List<SyringeProtocolEntity>>

    @Query("SELECT * FROM syringe_protocols WHERE profileId = :profileId ORDER BY sortOrder ASC, id ASC")
    suspend fun getSyringeProtocolsForProfile(profileId: Long): List<SyringeProtocolEntity>

    @Query("SELECT COUNT(*) FROM syringe_protocols WHERE profileId = :profileId")
    suspend fun countSyringeProtocols(profileId: Long): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM syringe_protocols WHERE profileId = :profileId")
    suspend fun maxSyringeSortOrder(profileId: Long): Int

    @Query("SELECT COALESCE(MIN(sortOrder), 0) FROM syringe_protocols WHERE profileId = :profileId")
    suspend fun minSyringeSortOrder(profileId: Long): Int

    @Query("SELECT COUNT(*) FROM syringe_protocols WHERE profileId = :profileId AND LOWER(name) = LOWER(:name)")
    suspend fun countSyringeByName(profileId: Long, name: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyringeProtocol(entity: SyringeProtocolEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyringeProtocols(entities: List<SyringeProtocolEntity>)

    @Update
    suspend fun updateSyringeProtocol(entity: SyringeProtocolEntity)

    @Query("DELETE FROM syringe_protocols WHERE id = :id")
    suspend fun deleteSyringeProtocolById(id: Long)

    @Query("DELETE FROM syringe_protocols WHERE profileId = :profileId")
    suspend fun deleteSyringeProtocolsForProfile(profileId: Long)

    // --- Transactions ---
    @Transaction
    suspend fun replaceProfileProtocols(
        profileId: Long,
        drips: List<DripProtocolEntity>,
        syringes: List<SyringeProtocolEntity>
    ) {
        deleteDripProtocolsForProfile(profileId)
        deleteSyringeProtocolsForProfile(profileId)
        insertDripProtocols(drips.map { it.copy(profileId = profileId) })
        insertSyringeProtocols(syringes.map { it.copy(profileId = profileId) })
    }

    @Transaction
    suspend fun createProfileWithProtocols(
        profile: AgencyProfileEntity,
        drips: List<DripProtocolEntity>,
        syringes: List<SyringeProtocolEntity>
    ): Long {
        val newProfileId = insertProfile(profile.copy(id = 0L))
        insertDripProtocols(drips.map { it.copy(id = 0L, profileId = newProfileId) })
        insertSyringeProtocols(syringes.map { it.copy(id = 0L, profileId = newProfileId) })
        return newProfileId
    }

    @Transaction
    suspend fun deleteProfileAndProtocols(profileId: Long) {
        deleteDripProtocolsForProfile(profileId)
        deleteSyringeProtocolsForProfile(profileId)
        deleteProfileById(profileId)
    }
}
