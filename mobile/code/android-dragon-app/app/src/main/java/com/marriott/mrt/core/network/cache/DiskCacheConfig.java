package com.marriott.mrt.core.network.cache;

/**
 * @author Steven Byle
 */
public class DiskCacheConfig {

    private String name;
    private long maxSizeBytes;
    private long minSizeBytes;

    public DiskCacheConfig(String name, long minSizeBytes, long maxSizeBytes) {
        this.name = name;
        this.minSizeBytes = minSizeBytes;
        this.maxSizeBytes = maxSizeBytes;
    }

    public String getName() {
        return name;
    }

    public long getMaxSizeBytes() {
        return maxSizeBytes;
    }

    public long getMinSizeBytes() {
        return minSizeBytes;
    }

}
