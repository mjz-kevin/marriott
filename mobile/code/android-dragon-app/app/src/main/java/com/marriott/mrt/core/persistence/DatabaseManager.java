package com.marriott.mrt.core.persistence;

import android.net.Uri;

import java.util.List;

/**
 * Created by pchau561 on 6/8/17.
 */

public interface DatabaseManager {

    Uri save(DatabaseTableRow databaseTableRow);

    void save(DatabaseTableRow[] databaseTableRows);

    long getCount();

    boolean isDbEmpty();

    int update(DatabaseTableRow databaseTableRow, String selection, String[] selectionArgs);

    List<? extends DatabaseTableRow> get(String[] projection, String whereClause, String[] args);

    List<? extends DatabaseTableRow> get(String[] projection, String whereClause, String[] args, String sortOrder);

    void clear();

    void delete(String whereClause, String[] args);
}
