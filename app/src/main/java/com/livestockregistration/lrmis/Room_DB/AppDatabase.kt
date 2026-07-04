package com.livestockregistration.lrmis.Room_DB

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.livestockregistration.lrmis.Common.ArrayConverters
import com.livestockregistration.lrmis.Common.LSOUpdateAnimalCountConverter
import com.livestockregistration.lrmis.Common.MarkingTransactionsConverter
import com.livestockregistration.lrmis.Common.MenuAccessForMobConverter
import com.livestockregistration.lrmis.model.Api_model.Area
import com.livestockregistration.lrmis.model.Api_model.Category
import com.livestockregistration.lrmis.model.Api_model.Cattle
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.Api_model.Color
import com.livestockregistration.lrmis.model.Api_model.District
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.Api_model.LiveStock
import com.livestockregistration.lrmis.model.Api_model.LiveStockSummary
import com.livestockregistration.lrmis.model.Api_model.Marking
import com.livestockregistration.lrmis.model.Api_model.MarkingSummary
import com.livestockregistration.lrmis.model.Api_model.User
import com.livestockregistration.lrmis.model.Api_model.Ward
import com.livestockregistration.lrmis.model.LSOUpdate
import com.livestockregistration.lrmis.model.LSOUpdateAnimalCount
import com.livestockregistration.lrmis.model.MarkingTransactions
import com.livestockregistration.lrmis.model.MarkingUpdate

/**
 * AppDatabase is the main database class for the LRMIS application.
 * It defines the entities and their relationships, and provides access
 * to DAOs (Data Access Objects) for interacting with the database.
 *
 * @property userDao: Provides access to User-related database operations.
 * @property cattleDao: Provides access to Cattle-related database operations.
 * @property chiefDao: Provides access to Chief-related database operations.
 * @property districtDao: Provides access to District-related database operations.
 * @property liveStockDao: Provides access to LiveStock-related database operations.
 * @property liveStockSummaryDao: Provides access to LiveStockSummary-related database operations.
 * @property lsoListDao: Provides access to LSOList-related database operations.
 * @property lsoUpdateDao: Provides access to LSOUpdate-related database operations.
 * @property lsoUpdateAnimalCountDao: Provides access to LSOUpdateAnimalCount-related database operations.
 * @property categoryDao: Provides access to Category-related database operations.
 * @property colorDao: Provides access to Color-related database operations.
 * @property areaDao: Provides access to Area-related database operations.
 * @property markingDao: Provides access to Marking-related database operations.
 * @property markingUpdateDao: Provides access to MarkingUpdate-related database operations.
 * @property markingTransactionDao: Provides access to MarkingTransactions-related database operations.
 * @property wardDao: Provides access to Ward-related database operations.
 * @property markingSummaryDao: Provides access to MarkingSummary-related database operations.
 *
 */
@Database(
    entities = [User::class, Cattle::class, Chief::class, District::class, LiveStock::class, LiveStockSummary::class, LSO::class, LSOUpdate::class, LSOUpdateAnimalCount::class, Category::class, Color::class, Area::class, Marking::class, MarkingUpdate::class, MarkingTransactions::class, Ward::class, MarkingSummary::class],
    version = 14,
    exportSchema = false
)
@TypeConverters(
    ArrayConverters::class,
    LSOUpdateAnimalCountConverter::class,
    MarkingTransactionsConverter::class,
    MenuAccessForMobConverter::class
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun cattleDao(): CattleDao
    abstract fun chiefDao(): ChiefDao
    abstract fun districtDao(): DistrictDao
    abstract fun liveStockDao(): LiveStockDao
    abstract fun liveStockSummaryDao(): LiveStockSummaryDao
    abstract fun lsoListDao(): LSOListDao
    abstract fun lsoUpdateDao(): LSOUpdateDao
    abstract fun lsoUpdateAnimalCountDao(): LSOUpdateAnimalCountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun colorDao(): ColorDao
    abstract fun areaDao(): AreaDao
    abstract fun markingDao(): MarkingDao
    abstract fun markingUpdateDao(): MarkingUpdateDao
    abstract fun markingTransactionDao(): MarkingTransactionsDao
    abstract fun wardDao(): WardDao
    abstract fun markingSummaryDao(): MarkingSummaryDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /**
         * Returns an instance of the AppDatabase using the singleton pattern.
         *
         * @param context: The application context.
         * @return An instance of the AppDatabase.
         */
        fun getDatabase(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        }

        /**
         * Builds the AppDatabase instance.
         *
         * @param context: The application context.
         * @return The built AppDatabase instance.
         */
        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, "LRMIS_DB")
                .addMigrations(
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10,
                    MIGRATION_10_11,
                    MIGRATION_11_12,
                    MIGRATION_12_13,
                    MIGRATION_13_14
                ) // Add the migration here
                .build()
        }


        private val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Migration logic for version 1 to version 2

                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `Livestock_Summary` " +
                            "(`Id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`lrmisNumber` TEXT, " +
                            "`lrmisNumberIdu` TEXT, " +
                            "`categoryID` INTEGER, " +
                            "`categoryName` TEXT, " +
                            "`animalKindID` INTEGER, " +
                            "`animalKind` TEXT, " +
                            "`initCount` INTEGER, " +
                            "`maleCount` INTEGER, " +
                            "`femaleCount` INTEGER, " +
                            "`total` INTEGER, " +
                            "`transactionDate` TEXT, " +
                            "`stockBookletNumber` TEXT, " +
                            "`pageNumber` TEXT, " +
                            "`districtID` INTEGER, " +
                            "`wardID` INTEGER, " +
                            "`areaID` INTEGER)"
                )

                /**  can execute SQL statements to add new columns
                database.execSQL("ALTER TABLE your_table_name ADD COLUMN new_column_name TEXT")**/
            }
        }

        private val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `Marking` " +
                            "(`DBId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`id` INTEGER, " +
                            "`firstMarkingDate` TEXT, " +
                            "`lrmisNumber` TEXT, " +
                            "`lrmisNumberIdu` TEXT, " +
                            "`categoryID` INTEGER, " +
                            "`categoryName` TEXT, " +
                            "`animalKindID` INTEGER, " +
                            "`animalKind` TEXT, " +
                            "`maleCount` INTEGER, " +
                            "`maleMarkedCount` INTEGER, " +
                            "`femaleCount` INTEGER, " +
                            "`femaleMarkedCount` INTEGER, " +
                            "`lastMarkingDate` TEXT, " +
                            "`markedBy` TEXT, " +
                            "`areaID` INTEGER, " +
                            "`wardID` INTEGER, " +
                            "`districtID` INTEGER, " +
                            "`reason` TEXT)"
                )

            }
        }

        private val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Migration logic for version 3 to version 4

                database.execSQL("ALTER TABLE `Marking_Update` ADD COLUMN `LastMarkDate` TEXT")
            }
        }
        private val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Migration logic for version 3 to version 4

                database.execSQL("ALTER TABLE `Marking_Update` ADD COLUMN `LRMISNumberOfChief` TEXT")
            }
        }

        private val MIGRATION_5_6: Migration = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `Ward` " +
                            "(`DBId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`id` INTEGER, " +
                            "`name` TEXT, " +
                            "`districtId` INTEGER, " +
                            "`districtName` TEXT, " +
                            "`code` TEXT, " +
                            "`active` INTEGER)"
                )
            }
        }

        private val MIGRATION_6_7: Migration = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Migration logic for version 6 to version 7
                database.execSQL("ALTER TABLE `LSO_Update` ADD COLUMN `Date` TEXT")
            }
        }

        private val MIGRATION_7_8: Migration = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Migration logic for version 7 to version 8
                database.execSQL("ALTER TABLE `User` ADD COLUMN `designation` TEXT")
                database.execSQL("ALTER TABLE `User` ADD COLUMN `identificationNumber` TEXT")
                database.execSQL("ALTER TABLE `User` ADD COLUMN `babeisiNumber` TEXT")
            }
        }

        private val MIGRATION_8_9: Migration = object : Migration(8, 9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Migration logic for version 8 to version 9
                database.execSQL("ALTER TABLE `Chief` ADD COLUMN `chiefName` TEXT DEFAULT ''")
            }
        }

        private val MIGRATION_9_10: Migration = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Migration logic for version 9 to version 10
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `Marking_Summary` " +
                            "(`DBId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`id` INTEGER, " +
                            "`markingDate` TEXT, " +
                            "`lrmisNumber` TEXT, " +
                            "`lrmisNumberIdu` TEXT, " +
                            "`categoryID` INTEGER, " +
                            "`categoryName` TEXT, " +
                            "`animalKindID` INTEGER, " +
                            "`animalKind` TEXT, " +
                            "`maleCount` INTEGER, " +
                            "`maleMarkedCount` INTEGER, " +
                            "`femaleCount` INTEGER, " +
                            "`femaleMarkedCount` INTEGER, " +
                            "`markedBy` TEXT, " +
                            "`areaID` INTEGER, " +
                            "`wardID` INTEGER, " +
                            "`districtID` INTEGER, " +
                            "`reason` TEXT)"
                )
            }
        }

        private val MIGRATION_10_11: Migration = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE `User` ADD COLUMN `menuAccessForMob` TEXT")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Check if the column already exists
                val cursor = database.query("PRAGMA table_info(LSO_Update)")
                var columnExists = false
                cursor.use {
                    while (it.moveToNext()) {
                        val columnName = it.getString(it.getColumnIndexOrThrow("name"))
                        if (columnName == "isPhotoUpload") {
                            columnExists = true
                            break
                        }
                    }
                }

                // Add the column if it does not exist
                if (!columnExists) {
                    database.execSQL("ALTER TABLE LSO_Update ADD COLUMN isPhotoUpload INTEGER NOT NULL DEFAULT 0")
                }
            }
        }


        private val MIGRATION_12_13: Migration = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE `Chief` ADD COLUMN `serialNo` TEXT")
            }
        }

        private val MIGRATION_13_14: Migration = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE `User` ADD COLUMN `serialNo` TEXT")
            }
        }

    }
}
