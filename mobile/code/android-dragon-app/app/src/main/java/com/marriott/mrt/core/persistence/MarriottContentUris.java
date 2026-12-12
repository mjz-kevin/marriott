package com.marriott.mrt.core.persistence;

import android.content.UriMatcher;
import android.net.Uri;

import com.marriott.mrt.core.persistence.MarriottDatabaseTables.PropertyInfoTable;
import com.marriott.mrt.core.persistence.MarriottDatabaseTables.PropertyInfoTable.Paths;
import com.marriott.mrt.core.persistence.MarriottDatabaseTables.ResponseQueueTable;
import com.marriott.mrt.core.persistence.MarriottDatabaseTables.SalesforceChatTable;

import java.util.HashMap;
import java.util.Map;

/**
 * List of all of the content URIs needed to interact with the {@link
 * com.marriott.mrt.core.persistence.MarriottContentProvider}
 *
 * @author Steven Byle
 */
public class MarriottContentUris {

    private static final String CUSTOM_TABLE_STATEMENT = "custom_table_statement";

    /**
     * Special content URI to allow for joins and advanced queries via a content provider. There
     * must be a new line ({@code\n}) after the first database table name added after the custom
     * statement, the {@link com.marriott.mrt.core.persistence.MarriottContentProvider} uses this to
     * set the proper content URI to notify of changes
     */
    public static final Uri CUSTOM_TABLE = Uri.parse("content://" + MarriottContentProvider.AUTHORITY + "/" + CUSTOM_TABLE_STATEMENT);

    // Content URI for each database table
    public static final Uri RESPONSE_QUEUE = Uri.parse("content://" + MarriottContentProvider.AUTHORITY + "/" + ResponseQueueTable.TABLE_NAME);

    public static final Uri SALESFORCE_CHAT = Uri.parse("content://" + MarriottContentProvider.AUTHORITY + "/" + SalesforceChatTable.TABLE_NAME);
    public static final Uri PROPERTY_INFO = Uri.parse("content://" + MarriottContentProvider.AUTHORITY + "/" + PropertyInfoTable.TABLE_NAME);
    public static final Uri PROPERTY_INFO_ALL_ROWS = Uri.parse("content://" + MarriottContentProvider.AUTHORITY + "/" + PropertyInfoTable.TABLE_NAME + "/" + Paths.PATH_ALL_ROWS);

    // URI codes for each content URI
    public static final int URI_CODE_CUSTOM_TABLE = 0;
    public static final int URI_CODE_RESPONSE_QUEUE = 1;
    public static final int URI_CODE_CHAT = 2;
    public static final int URI_CODE_SALESFORCE_CHAT = 3;
    public static final int URI_CODE_COUNT_ALL_ROWS = 4;
    public static final int URI_MAX_VALUE = 5;
    public static final int URI_CODE_PROPERTY_INFO = 6;


    /**
     * InternalLink all of the valid URI codes and their matching database table
     */
    private static final HashMap<Uri, String> URI_TO_TABLE_NAME_MAP;

    static {
        URI_TO_TABLE_NAME_MAP = new HashMap<>();
        URI_TO_TABLE_NAME_MAP.put(RESPONSE_QUEUE, ResponseQueueTable.TABLE_NAME);
        URI_TO_TABLE_NAME_MAP.put(SALESFORCE_CHAT, SalesforceChatTable.TABLE_NAME);
        URI_TO_TABLE_NAME_MAP.put(PROPERTY_INFO, PropertyInfoTable.TABLE_NAME);
        URI_TO_TABLE_NAME_MAP.put(PROPERTY_INFO_ALL_ROWS, PropertyInfoTable.TABLE_NAME);
        URI_TO_TABLE_NAME_MAP.put(Uri.withAppendedPath(SALESFORCE_CHAT, Paths.PATH_ALL_ROWS), SalesforceChatTable.TABLE_NAME);
        URI_TO_TABLE_NAME_MAP.put(Uri.withAppendedPath(SALESFORCE_CHAT, SalesforceChatTable.Paths.PATH_MAX_TIME_IN_MILLIS), SalesforceChatTable.TABLE_NAME);
    }

    /**
     * URI matcher used to resolve valid URIs with the {@link com.marriott.mrt.core.persistence.MarriottContentProvider}.
     */
    private static final UriMatcher URI_MATCHER;

    static {
        URI_MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

        // Add the special URI for custom table statements
        URI_MATCHER.addURI(MarriottContentProvider.AUTHORITY, CUSTOM_TABLE_STATEMENT + "/*", URI_CODE_CUSTOM_TABLE);

        // Add the URIs for all the tables that exist in the DB
        URI_MATCHER.addURI(MarriottContentProvider.AUTHORITY, ResponseQueueTable.TABLE_NAME, URI_CODE_RESPONSE_QUEUE);
        URI_MATCHER.addURI(MarriottContentProvider.AUTHORITY, SalesforceChatTable.TABLE_NAME, URI_CODE_SALESFORCE_CHAT);
        URI_MATCHER.addURI(MarriottContentProvider.AUTHORITY, SalesforceChatTable.TABLE_NAME + "/all_rows", URI_CODE_COUNT_ALL_ROWS);
        URI_MATCHER.addURI(MarriottContentProvider.AUTHORITY, SalesforceChatTable.TABLE_NAME + "/max/*", URI_MAX_VALUE);
        URI_MATCHER.addURI(MarriottContentProvider.AUTHORITY, PropertyInfoTable.TABLE_NAME, URI_CODE_PROPERTY_INFO);
        URI_MATCHER.addURI(MarriottContentProvider.AUTHORITY, PropertyInfoTable.TABLE_NAME + "/" + Paths.PATH_ALL_ROWS, URI_CODE_COUNT_ALL_ROWS);
    }

    /**
     * Convenience method to match a content URI.
     *
     * @param uri
     *         the content URI to match
     *
     * @return the URI code that was matched, or {@code -1} if the URI did not match
     */
    public static int matchUri(Uri uri) {
        return URI_MATCHER.match(uri);
    }

    /**
     * Lookup the database table name using its content URI.
     *
     * @param contentUri
     *         the content URI to lookup
     *
     * @return the database table name for the content URI, or {@code null} if the content URI can't
     * be found
     */
    public static String getDbTableNameByContentUri(Uri contentUri) {
        return URI_TO_TABLE_NAME_MAP.get(contentUri);
    }

    /**
     * Reverse lookup a content URI using a databases table name.
     *
     * @param dbTableName
     *         the database table name
     *
     * @return the content URI for the database table, or {@code null} if the table can't be found
     */
    public static Uri getContentUriByDbTableName(String dbTableName) {
        for (Map.Entry<Uri, String> entry : MarriottContentUris.URI_TO_TABLE_NAME_MAP.entrySet()) {
            String contentUriTableName = entry.getValue();
            if (contentUriTableName.equals(dbTableName)) {
                return entry.getKey();
            }
        }
        return null;
    }

}
