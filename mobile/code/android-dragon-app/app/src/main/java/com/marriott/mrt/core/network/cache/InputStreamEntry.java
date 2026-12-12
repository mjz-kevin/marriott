package com.marriott.mrt.core.network.cache;

import com.jakewharton.disklrucache.DiskLruCache;

import java.io.InputStream;
import java.io.Serializable;
import java.util.Map;

/**
 * Created by amykich on 6/21/17.
 */

class InputStreamEntry {

    static final int VALUE_IDX = 0;

    private final DiskLruCache.Snapshot snapshot;
    private final Map<String, Serializable> metadata;

    InputStreamEntry(DiskLruCache.Snapshot snapshot, Map<String, Serializable> metadata) {
        this.metadata = metadata;
        this.snapshot = snapshot;
    }

    public InputStream getInputStream() {
        return snapshot.getInputStream(VALUE_IDX);
    }

    public Map<String, Serializable> getMetadata() {
        return metadata;
    }

    public void close() {
        snapshot.close();

    }
}
