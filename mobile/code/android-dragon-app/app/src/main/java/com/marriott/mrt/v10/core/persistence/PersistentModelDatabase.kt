package com.marriott.mrt.v10.core.persistence

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.marriott.mrt.v10.core.persistence.PersistentModelDatabase.Companion.DB_VERSION
import com.marriott.mrt.v10.core.persistence.daos.feature_flag.FeatureFlagDao
import com.marriott.mrt.v10.core.persistence.daos.search.RecentBookingSearchDao
import com.marriott.mrt.v10.core.persistence.daos.search.RecentViewedDao
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.persistence.models.search.RecentBookingSearchModel
import com.marriott.mrt.v10.core.persistence.models.search.RecentViewedModel

/**
 *  [PersistentModelDatabase] is created to store the data that we want to retain after the app upgrade.
 *
 *  Everytime the app is upgraded to new version, the [ModelDatabase] is destroyed and recreated, therefore,
 *  all data stored in it is gone. There are few cases -  like Recent Search & Recently Viewed properties - we want to
 *  retain the data after the app upgrade. This database is meant for those kind of scenarios.
 *
 *  This database relies on [AutoMigration] policy to preserve the data after app upgrade so we need
 *  to be extra careful while making any changes into existing tables or adding any new table into
 *  this database.
 *  There are following rules we need to follow if we are changing anything into this database:
 *
 *  1. If we are updating any existing model, we need to follow these rules:
 *      * If we are changing the parent model class, then we should
 *          * Update the [PersistentModelDatabase.DB_VERSION].
 *          * If we adding a new field into a parent model , then we need to define AutoMigration policy
 *            along with DB version update.
 *          * If we are deleting/renaming any field into parent table, then we need to define
 *               AutoMigration policy with the AutoMigrationSpec.
 *          * We need to upgrade the model version to ensure the consistency of the model data.
 *      * If we are modifying any nested model, then
 *          * We need to update the model version ( version # passed to [BaseModel]).
 *          * Please be sure we define default values for non-nullable columns we add.
 *  2. If we are adding any new model , we just need to
 *      * Update  [PersistentModelDatabase.DB_VERSION].
 *      * Define Auto Migration policy.
 *
 *  Please follow [AutoMigration Guide](https://developer.android.com/reference/androidx/room/AutoMigration) for more information
 *  on auto migration.
 *
 */

@Database(
        version = DB_VERSION,
        exportSchema = true,
        entities = [
            RecentBookingSearchModel::class,
            RecentViewedModel::class,
            FeatureFlagModel::class
        ],
        /**
         * Auto Migration will be needed when we increase the version of this database
         */
        // Uncomment following when we upgrade this database.
        /*autoMigrations = [
            AutoMigration(1, 2),
           ]*/
)
@TypeConverters(
        Converters::class
)
abstract class PersistentModelDatabase : RoomDatabase() {
    companion object {
        const val NAME = "PersistentModelDatabase.db"
        const val DB_VERSION = 1
    }

    abstract fun recentBookingSearchDao(): RecentBookingSearchDao

    abstract fun recentViewedDao(): RecentViewedDao

    abstract fun featureFlagDao(): FeatureFlagDao
}
