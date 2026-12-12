package com.marriott.mrt.core.network.cache;

import android.os.StatFs;
import android.util.Log;

import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.core.logging.TLogger;

import java.io.File;

/**
 * @author Steven Byle
 */
public class DiskCacheUtils {

    // Logging Tag
    private static final String TAG = DiskCacheUtils.class.getSimpleName();

    public static final DiskCacheConfig DISK_CACHE_CONFIG_MARRIOTT_NETWORK = new DiskCacheConfig(
            "marriott-network-disk-cache",
            10l * 1024 * 1024, // 10 MB
            30l * 1024 * 1024); // 30 MB

    public static synchronized boolean deleteDir(File dir) {
        // Recursively wipe all the files in this directory
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    boolean success = deleteDir(new File(dir, child));
                    if (!success) {
                        return false;
                    }
                }
            }
        }

        // The directory is now empty so delete it
        return dir != null ? dir.delete() : false;
    }

    public static synchronized long calculateDiskCacheSize(File dir, long minSizeBytes, long maxSizeBytes) {
        long preferredSizeBytes = minSizeBytes;

        try {
            StatFs statFs = new StatFs(dir.getAbsolutePath());
            long available = statFs.getAvailableBytes();
            // Use no more than 8% of the total available space
            preferredSizeBytes = (available * 8) / 100;
        } catch (IllegalArgumentException e) {
            TLogger.e(TAG, "calculateDiskCacheSize: exception trying to calculate available disk space ", e);
        }

        // Use the preferred size if it's smaller than the max, otherwise use the max
        long minOfPreferredAndMax = Math.min(preferredSizeBytes, maxSizeBytes);

        // Use the preferred or max if they are greater than the minimum, otherwise use the minimum
        long cacheSizeBytes = Math.max(minSizeBytes, minOfPreferredAndMax);

        return cacheSizeBytes;
    }
}
