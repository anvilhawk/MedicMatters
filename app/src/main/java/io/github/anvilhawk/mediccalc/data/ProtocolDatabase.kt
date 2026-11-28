package io.github.anvilhawk.mediccalc.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AgencyProfileEntity::class,
        DripProtocolEntity::class,
        SyringeProtocolEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ProtocolDatabase : RoomDatabase() {
    abstract fun protocolDao(): ProtocolDao

    companion object {
        @Volatile
        private var INSTANCE: ProtocolDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `agency_profiles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `defaultDropFactor` INTEGER NOT NULL,
                        `safeResidualPsi` REAL NOT NULL,
                        `defaultOxygenCylinderName` TEXT NOT NULL,
                        `defaultWeightUnitName` TEXT NOT NULL,
                        `defaultVentPressureModeName` TEXT NOT NULL,
                        `defaultVentVtMlPerKg` REAL NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `agency_profiles` (
                        `id`, `name`, `defaultDropFactor`, `safeResidualPsi`,
                        `defaultOxygenCylinderName`, `defaultWeightUnitName`,
                        `defaultVentPressureModeName`, `defaultVentVtMlPerKg`
                    ) VALUES (1, 'Default Agency', 60, 200.0, 'D', 'KG', 'PCV_PLUS', 7.0)
                    """.trimIndent()
                )
                db.execSQL(
                    "ALTER TABLE `drip_protocols` ADD COLUMN `profileId` INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "ALTER TABLE `syringe_protocols` ADD COLUMN `profileId` INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_drip_protocols_profileId` ON `drip_protocols` (`profileId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_syringe_protocols_profileId` ON `syringe_protocols` (`profileId`)"
                )
            }
        }

        fun getInstance(context: Context): ProtocolDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProtocolDatabase::class.java,
                    "medic_protocols.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        @androidx.annotation.VisibleForTesting
        fun resetInstanceForTesting() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }
    }
}
