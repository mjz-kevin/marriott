package com.marriott.mrt.core.persistence;

import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;

import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.persistence.MarriottDatabaseTables.UniversalColumnNames;
import com.marriott.mrt.core.util.StringConstants;

/**
 * Content provider to the app database storing all persisted data locally. This uses the {@link
 * com.marriott.mrt.core.persistence.MarriottContentUris} to access the database tables. directly.
 *
 * @author Steven Byle
 */
public class MarriottContentProvider extends ContentProvider {

    // Logging Tag
    private static final String TAG = MarriottContentProvider.class.getSimpleName();

    /**
     * The unique authority for this provider. Must match the entry in the manifest. (This is set by
     * the build flavor in gradle)
     */
    public static final String AUTHORITY = BuildConfig.PROVIDER_AUTHORITY;
    private static final String MIME_TYPE_DATA = ContentResolver.CURSOR_DIR_BASE_TYPE + "/" + "vnd.com.marriott.mrt.data";

    private MarriottDatabaseHelper mMarriottDatabaseHelper;

    @Override
    public boolean onCreate() {
        TLogger.d(TAG, "onCreate");

        mMarriottDatabaseHelper = new MarriottDatabaseHelper(getContext());
        return true;
    }

    @Override
    public String getType(Uri uri) {
        int uriCode = MarriottContentUris.matchUri(uri);
        if (uriCode == -1) {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        else {
            return MIME_TYPE_DATA;
        }
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
            String[] selectionArgs, String sortOrder) {

        String dbTable = null;
        Uri uriToNotify = null;
        int uriCode = MarriottContentUris.matchUri(uri);
        dbTable = MarriottContentUris.getDbTableNameByContentUri(uri);
        uriToNotify = uri;
        SQLiteDatabase sqlDB = mMarriottDatabaseHelper.getReadableDatabase();
        if (dbTable == null) {
            throw new IllegalArgumentException("No valid database table for URI = " + uri);
        }
        if (uriCode == UriMatcher.NO_MATCH) {
            throw new IllegalArgumentException("Unknown URI = " + uri);
        }
        else if (uriCode == MarriottContentUris.URI_CODE_CUSTOM_TABLE) {
            // Use the end portion of the URI as the table statement
            dbTable = uri.getLastPathSegment();

            // Get the initial DB table, and use its URI to notify of changes
            uriToNotify = MarriottContentUris.getContentUriByDbTableName(dbTable.split(StringConstants.NEW_LINE_SINGLE)[0]);
        }
        else if (uriCode == MarriottContentUris.URI_CODE_COUNT_ALL_ROWS) {
            String query = "select count(*) as " + UniversalColumnNames.COLUMN_TOTAL_COUNT + " from " + dbTable;
            Cursor cursor = sqlDB.rawQuery(query, null);
            cursor.setNotificationUri(getContext().getContentResolver(), uriToNotify);
            return cursor;
        }
        else if (uriCode == MarriottContentUris.URI_MAX_VALUE) {
            String lastPathSegmant = uri.getLastPathSegment();
            String query = "select max(" + lastPathSegmant + ") as " + UniversalColumnNames.COLUMN_MAX_VAL + " from " + dbTable;
            Cursor cursor = sqlDB.rawQuery(query, null);
            cursor.setNotificationUri(getContext().getContentResolver(), uriToNotify);
            return cursor;
        }
        // Using SQLiteQueryBuilder instead of query() method
        SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
        // Set the table to query from
        queryBuilder.setTables(dbTable);

        Cursor cursor = queryBuilder.query(sqlDB, projection, selection,
                selectionArgs, null, null, sortOrder);

        // Register to listen to this URI and be notified of any changes to it
        cursor.setNotificationUri(getContext().getContentResolver(), uriToNotify);

        return cursor;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {

        String dbTable = null;
        int uriCode = MarriottContentUris.matchUri(uri);

        if (uriCode == UriMatcher.NO_MATCH) {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        else {
            dbTable = MarriottContentUris.getDbTableNameByContentUri(uri);
            if (dbTable == null) {
                throw new IllegalArgumentException("No valid database table for URI: " + uri);
            }
        }

        SQLiteDatabase sqlDB = mMarriottDatabaseHelper.getWritableDatabase();
        long id = sqlDB.insert(dbTable, null, values);
        Uri newlyInsertedUri = uri.buildUpon().appendPath(StringConstants.EMPTY_STRING + id).build();

        // Make sure that potential listeners are getting notified
        getContext().getContentResolver().notifyChange(uri, null);

        return newlyInsertedUri;
    }

    @Override
    public int bulkInsert(Uri uri, ContentValues[] values) {

        String dbTable = null;
        int uriCode = MarriottContentUris.matchUri(uri);

        if (uriCode == UriMatcher.NO_MATCH) {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        else {
            dbTable = MarriottContentUris.getDbTableNameByContentUri(uri);
            if (dbTable == null) {
                throw new IllegalArgumentException("No valid database table for URI: " + uri);
            }
        }

        SQLiteDatabase sqlDB = mMarriottDatabaseHelper.getWritableDatabase();
        int rowsInserted = 0;
        try {
            sqlDB.beginTransaction();
            for (ContentValues v : values) {
                if (v != null) {
                    sqlDB.insert(dbTable, null, v);
                    rowsInserted++;
                }
            }
            sqlDB.setTransactionSuccessful();
        }
        catch (SQLException e) {
            TLogger.e(TAG, "bulkInsert: exception inserting rows ", e);
        }
        finally {
            sqlDB.endTransaction();
        }

        // Make sure that potential listeners are getting notified
        getContext().getContentResolver().notifyChange(uri, null);

        return rowsInserted;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {

        String dbTable = null;
        int uriCode = MarriottContentUris.matchUri(uri);

        if (uriCode == UriMatcher.NO_MATCH) {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        else {
            dbTable = MarriottContentUris.getDbTableNameByContentUri(uri);
            if (dbTable == null) {
                throw new IllegalArgumentException("No valid database table for URI: " + uri);
            }
        }

        SQLiteDatabase sqlDB = mMarriottDatabaseHelper.getWritableDatabase();
        int rowsUpdated = sqlDB.update(dbTable, values, selection, selectionArgs);

        // Make sure that potential listeners are getting notified
        getContext().getContentResolver().notifyChange(uri, null);

        return rowsUpdated;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        TLogger.d(TAG, "delete: " + uri.toString());

        SQLiteDatabase sqlDB = mMarriottDatabaseHelper.getWritableDatabase();
        String dbTable = null;
        int uriCode = MarriottContentUris.matchUri(uri);

        if (uriCode == UriMatcher.NO_MATCH) {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        else {
            dbTable = MarriottContentUris.getDbTableNameByContentUri(uri);
            if (dbTable == null) {
                throw new IllegalArgumentException("No valid database table for URI: " + uri);
            }
        }

        int rowsDeleted = sqlDB.delete(dbTable, selection, selectionArgs);

        // Make sure that potential listeners are getting notified
        getContext().getContentResolver().notifyChange(uri, null);

        return rowsDeleted;
    }

}
