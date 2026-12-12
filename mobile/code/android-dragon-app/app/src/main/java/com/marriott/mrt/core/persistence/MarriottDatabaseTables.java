package com.marriott.mrt.core.persistence;

import android.provider.BaseColumns;

/**
 * List of all of the database table and column names needed to interact with the app database.
 *
 * @author Steven Byle
 */
public class MarriottDatabaseTables {

    /**
     * List of all table names in the database
     */
    public static final String[] DB_TABLE_NAMES = {
            ResponseQueueTable.TABLE_NAME,
            SalesforceChatTable.TABLE_NAME,
            PropertyInfoTable.TABLE_NAME
    };

    /**
     * Database column names for response queue table
     */
    public static class ResponseQueueTable {
        // Database table name
        public static final String TABLE_NAME = "table_response_queue";

        public static final String COL_ID = BaseColumns._ID;
        public static final String COL_SENDER_TAG = "sender_tag";
        public static final String COL_REQUEST_TAG = "request_tag";
        public static final String COL_RESPONSE_TAG = "response_tag";
        public static final String COL_TIME_OF_REQUEST = "time_of_request";
        public static final String COL_RESPONSE_OBJECT_FULL_CLASS_NAME = "response_object_full_class_name";
        public static final String COL_RESPONSE_OBJECT_JSON = "response_object_json";

    }

    /**
     * Database column names for the salesforce chat table
     */
    public static class SalesforceChatTable {
        // Database table name
        public static final String TABLE_NAME = "table_salesforce_chat";

        public static final String COL_ID = BaseColumns._ID;
        public static final String COL_CASE_ID = "case_id";
        public static final String COL_FEED_ID = "feed_id";
        public static final String COL_MESSAGE_ID = "message_id";
        public static final String COL_MESSAGE_TEXT = "message_text";
        public static final String COL_SENDER_ID = "sender_id";
        public static final String COL_SENDER_NAME = "sender_name";
        public static final String COL_SENDER_TYPE = "sender_type";
        public static final String COL_SEND_STATUS = "send_status";
        public static final String COL_TIME_IN_MS = "time_in_ms";
        public static final String COL_RECEIVE_TIMESTAMP = "device_time_stamp";
        public static final String COL_CONFIRMATION_ID = "confirmation_id";

        public static class Paths {
            public static final String PATH_ALL_ROWS = "all_rows";
            public static final String PATH_MAX_TIME_IN_MILLIS = "max/" + COL_TIME_IN_MS;
        }

    }

    public interface UniversalColumnNames {
        String COLUMN_TOTAL_COUNT = BaseColumns._COUNT;
        String COLUMN_MAX_VAL = "max_value";
    }

    /**
     * Database column names for the PropertyInfo table
     *
     * @author Anantha Nallur (anall27 1)
     */
    public static class PropertyInfoTable {
        // Database table name
        public static final String TABLE_NAME = "table_property_info";
        public static final String INDEX_NAME = "index_property_info";

        public static final String COL_ID = BaseColumns._ID;
        public static final String COL_MARSHA_CODE = "marsha_code";
        public static final String COL_CITY = "city";
        public static final String COL_TIME_ZONE = "time_zone";
        public static final String COL_OPEN_DATE = "open_date";
        public static final String COL_LATITUDE = "latitude";
        public static final String COL_LONGITUDE = "longitude";
        public static final String COL_CATEGORY = "category";
        public static final String COL_LOCAL_NAMES = "local_names";
        public static final String COL_BRAND = "brand";
        public static final String COL_IMAGE_COLOR = "image_color";
        public static final String COL_IMAGE_FP_X = "image_fp_x";
        public static final String COL_IMAGE_FP_Y = "image_fp_y";
        public static final String COL_REGION = "region";
        public static final String COL_COUNTRY_CODE = "country_code";
        public static final String COL_NAME = "name";
        public static final String COL_PHONES = "phones";
        public static final String COL_IMAGE_URL = "image_url";
        public static final String COL_IMAGE_SIZE_WIDTH = "image_size_width";
        public static final String COL_IMAGE_SIZE_HEIGHT = "image_size_height";
        public static final String COL_AMENITIES_FLAGS = "amenities_flags";


        public static class Paths {
            public static final String PATH_ALL_ROWS = "all_rows";
        }

    }


}