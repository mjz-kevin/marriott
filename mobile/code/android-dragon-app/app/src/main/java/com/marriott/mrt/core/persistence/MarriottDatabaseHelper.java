package com.marriott.mrt.core.persistence;

import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.persistence.MarriottDatabaseTables.PropertyInfoTable;
import com.marriott.mrt.core.persistence.MarriottDatabaseTables.ResponseQueueTable;
import com.marriott.mrt.core.persistence.MarriottDatabaseTables.SalesforceChatTable;

/**
 * This is a database helper for the app database. It provides access to the database and its
 * tables. It also defines the creation of all database tables and upgrade scenarios.
 *
 * @author Steven Byle
 */
@SuppressWarnings("javadoc")
public class MarriottDatabaseHelper extends SQLiteOpenHelper {

    private static final String LOG_TAG = MarriottDatabaseHelper.class.getSimpleName();

    // Database name
    public static final String DB_NAME = "marriott.db";

    // Production versions
    public static final int DB_VERSION_4_1_0 = 1;
    public static final int DB_VERSION_4_4_0 = 3;
    public static final int DB_VERSION_4_5_0 = 5;
    public static final int DB_VERSION_9_2_0 = 6;
    public static final int DB_VERSION_9_11_0 = 7;

    // ***The DB version must ONLY be incremented if the DB schema changes, and the upgrade scenarios MUST be handled***
    public static final int DB_VERSION_CURRENT = DB_VERSION_9_11_0;

    /**
     * Default constructor.
     *
     * @param context
     *         {@link android.content.Context} to create the database helper in.
     */
    public MarriottDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION_CURRENT);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create all the tables needed in the DB
        createResponseQueueTable(db);
        createSalesforceChatTable(db);
        createPropertyInfoTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        TLogger.d(LOG_TAG, "onUpgrade: upgrading database from version "
                           + oldVersion + " to " + newVersion);

        // If upgrading the database from any previous version, handle creating
        // any new tables and data migration needed
        if (oldVersion < DB_VERSION_4_1_0) {
            // This is the first version of the DB, this should never happen, but if it does just
            // recreate the table
            dropAllTablesAndRecreate(db);
        }
        // Otherwise, handle the upgrade.
        else {
            // Handle upgrade paths. This will be done by comparing the old version number so that
            // we only upgrade once for each new database version and can handle jumps (ie v1 to v3).
            // Put upgrade logic from old to new to make sure the flow is consistent. (ie v2 upgrade
            // comes before v3 upgrade).

            // This is the first upgrade path - we're adding a new table for salesforce chat to
            // keep it separate from guestware chat for loose coupling.
            if (oldVersion < DB_VERSION_4_4_0) {
                // We don't need to do anything but add the new table. All the original data may
                // stay in place.
                createSalesforceChatTable(db);
                // create the propertyInfo table if the db version > DB_VERSION_4_4_0
                createPropertyInfoTable(db);
            }

            if (oldVersion < DB_VERSION_4_5_0) {
                alterTableSalesforce(db);
            }

            if (oldVersion < DB_VERSION_9_2_0 || oldVersion < DB_VERSION_9_11_0) {
                dropTable(db, ResponseQueueTable.TABLE_NAME);
                createResponseQueueTable(db);

                alterPropertyInfoTable(db);
            }
        }
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        TLogger.d(LOG_TAG, "onDowngrade: downgrading database from version "
                           + oldVersion + " to " + newVersion);

        // Handle downgrade paths. This will be done by comparing the new version number so that
        // we only downgrade once for each new database version and can handle jumps (ie v3 to v1).
        // Put upgrade logic from new to old to make sure the flow is consistent (ie v3 downgrade
        // comes before v2 downgrade).

        if (newVersion < DB_VERSION_4_4_0) {
            // We don't need to do anything but remove the Salesforce chat table - that was the
            // only thing added/changed.
            dropTable(db, SalesforceChatTable.TABLE_NAME);
            // Remove the propertyInfo table
            dropTable(db, PropertyInfoTable.TABLE_NAME);
        }
        else if (newVersion < DB_VERSION_4_1_0) {
            // This should never happen since DB_VERSION_4_1_0 is the first version of the DB
            TLogger.e(LOG_TAG, "onDowngrade: Trying to downgrade past first version of the database from version "
                           + oldVersion + " to " + newVersion);
        }
    }

    private void dropAllTablesAndRecreate(SQLiteDatabase db) {

        // Drop every table in the database
        dropTables(db, MarriottDatabaseTables.DB_TABLE_NAMES);

        // Recreate all the tables with the new schema
        onCreate(db);
    }

    private static void dropTables(SQLiteDatabase db, String[] dbTableNames) {
        // Drop all tables in the list
        for (String dbTableName : dbTableNames) {
            dropTable(db, dbTableName);
        }
    }

    private static void dropTable(SQLiteDatabase db, String dbTableName) {
        try {
            db.execSQL("DROP TABLE IF EXISTS " + dbTableName);
        }
        catch (SQLException e) {
            TLogger.e(LOG_TAG, "dropTable: exception trying to drop a table ", e);
        }
    }

    private static void createResponseQueueTable(SQLiteDatabase db) {
        String sql = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(ResponseQueueTable.TABLE_NAME).append("(")
                .append(ResponseQueueTable.COL_ID).append(" INTEGER PRIMARY KEY AUTOINCREMENT, ")
                .append(ResponseQueueTable.COL_SENDER_TAG).append(" text, ")
                .append(ResponseQueueTable.COL_REQUEST_TAG).append(" text, ")
                .append(ResponseQueueTable.COL_RESPONSE_TAG).append(" text, ")
                .append(ResponseQueueTable.COL_TIME_OF_REQUEST).append(" integer, ")
                .append(ResponseQueueTable.COL_RESPONSE_OBJECT_FULL_CLASS_NAME).append(" text, ")
                .append(ResponseQueueTable.COL_RESPONSE_OBJECT_JSON).append(" blob)")
                .toString();
        try {
            TLogger.d(LOG_TAG, "createResponseQueueTable: sql = " + sql);
            db.execSQL(sql);
        }
        catch (SQLException e) {
            TLogger.e(LOG_TAG, "createResponseQueueTable: exception trying to create table ", e);
        }
    }

    private static void createSalesforceChatTable(SQLiteDatabase db) {
        String sql = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(SalesforceChatTable.TABLE_NAME).append("(")
                .append(SalesforceChatTable.COL_ID).append(" INTEGER PRIMARY KEY AUTOINCREMENT, ")
                .append(SalesforceChatTable.COL_CASE_ID).append(" text, ")
                .append(SalesforceChatTable.COL_FEED_ID).append(" text, ")
                .append(SalesforceChatTable.COL_MESSAGE_ID).append(" text, ")
                .append(SalesforceChatTable.COL_MESSAGE_TEXT).append(" text, ")
                .append(SalesforceChatTable.COL_SENDER_ID).append(" text, ")
                .append(SalesforceChatTable.COL_SENDER_NAME).append(" text, ")
                .append(SalesforceChatTable.COL_SENDER_TYPE).append(" integer, ")
                .append(SalesforceChatTable.COL_SEND_STATUS).append(" integer, ")
                .append(SalesforceChatTable.COL_TIME_IN_MS).append(" integer,")
                .append(SalesforceChatTable.COL_CONFIRMATION_ID).append(" integer,")
                .append(SalesforceChatTable.COL_RECEIVE_TIMESTAMP).append(" integer)")
                .toString();
        try {
            TLogger.d(LOG_TAG, "createSalesforceChatTable: sql = " + sql);

            db.execSQL(sql);
        }
        catch (SQLException e) {
            TLogger.e(LOG_TAG, "createSalesforceChatTable: exception trying to create table ", e);
        }
    }

    private void alterTableSalesforce(SQLiteDatabase db) {
        try {
            String sql = new StringBuilder("ALTER TABLE ").append(SalesforceChatTable.TABLE_NAME).append(" ADD ").append(SalesforceChatTable.COL_RECEIVE_TIMESTAMP).append(" integer ").toString();
            db.execSQL(sql);
            sql = new StringBuilder("ALTER TABLE ").append(SalesforceChatTable.TABLE_NAME).append(" ADD ").append(SalesforceChatTable.COL_CONFIRMATION_ID).append(" integer ").toString();
            db.execSQL(sql);

        }
        catch (SQLException ex) {
            TLogger.e(LOG_TAG, ex.getMessage(), ex);
        }
    }

    private static void createPropertyInfoTable(SQLiteDatabase db) {
        String createSql = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(PropertyInfoTable.TABLE_NAME).append("(")
                .append(PropertyInfoTable.COL_ID).append(" INTEGER PRIMARY KEY AUTOINCREMENT, ")
                .append(PropertyInfoTable.COL_MARSHA_CODE).append(" text, ")
                .append(PropertyInfoTable.COL_CITY).append(" text, ")
                .append(PropertyInfoTable.COL_TIME_ZONE).append(" text, ")
                .append(PropertyInfoTable.COL_OPEN_DATE).append(" text, ")
                .append(PropertyInfoTable.COL_LATITUDE).append(" text, ")
                .append(PropertyInfoTable.COL_LONGITUDE).append(" text, ")
                .append(PropertyInfoTable.COL_CATEGORY).append(" text, ")
                .append(PropertyInfoTable.COL_LOCAL_NAMES).append(" text, ")
                .append(PropertyInfoTable.COL_BRAND).append(" text, ")
                .append(PropertyInfoTable.COL_IMAGE_COLOR).append(" text, ")
                .append(PropertyInfoTable.COL_IMAGE_FP_X).append(" text, ")
                .append(PropertyInfoTable.COL_IMAGE_FP_Y).append(" text, ")
                .append(PropertyInfoTable.COL_REGION).append(" text, ")
                .append(PropertyInfoTable.COL_COUNTRY_CODE).append(" text, ")
                .append(PropertyInfoTable.COL_NAME).append(" text, ")
                .append(PropertyInfoTable.COL_PHONES).append(" text, ")
                .append(PropertyInfoTable.COL_IMAGE_URL).append(" text, ")
                .append(PropertyInfoTable.COL_IMAGE_SIZE_WIDTH).append(" text, ")
                .append(PropertyInfoTable.COL_IMAGE_SIZE_HEIGHT).append(" text, ")
                .append(PropertyInfoTable.COL_AMENITIES_FLAGS).append(" integer)")
                .toString();

        String indexSql = new StringBuilder("CREATE INDEX ").append(PropertyInfoTable.INDEX_NAME).append(" ON ")
                .append(PropertyInfoTable.TABLE_NAME).append(" (")
                .append(PropertyInfoTable.COL_MARSHA_CODE).append(" collate nocase )")
                .toString();
        try {
            TLogger.d(LOG_TAG, "createPropertyInfoTable: sql = " + createSql);
            TLogger.d(LOG_TAG, "createPropertyInfoIndex: sql = " + indexSql);

            db.execSQL(createSql);
            db.execSQL(indexSql);
        }
        catch (SQLException e) {
            TLogger.e(LOG_TAG, "createPropertyInfoTable: exception trying to create table ", e);
        }
    }

    private void alterPropertyInfoTable(SQLiteDatabase db) {
        try {
            db.execSQL("ALTER TABLE " + PropertyInfoTable.TABLE_NAME +
                       " ADD " + PropertyInfoTable.COL_AMENITIES_FLAGS + " integer ");

        }
        catch (SQLException ex) {
            TLogger.e(LOG_TAG, ex.getMessage(), ex);
        }
    }
}
