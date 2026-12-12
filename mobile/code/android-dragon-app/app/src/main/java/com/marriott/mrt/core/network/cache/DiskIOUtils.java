package com.marriott.mrt.core.network.cache;

import com.marriott.mrt.core.logging.TLogger;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Created by jmcbride on 9/2/16.
 */
public class DiskIOUtils {

    private static final int DEFAULT_BUFFER_SIZE = 1024 * 4;
    public static final int EOF = -1;

    static long copy(final InputStream input, final OutputStream output, final int bufferSize)
            throws IOException {
        return copyLarge(input, output, new byte[bufferSize]);
    }

    static long copyLarge(final InputStream input, final OutputStream output, final byte[] buffer)
            throws IOException {
        long count = 0;
        int n;
        while (EOF != (n = input.read(buffer))) {
            output.write(buffer, 0, n);
            count += n;
        }
        return count;
    }

    public static void close(Closeable closeable, String tag) {
        if (closeable != null) {
            try {
                closeable.close();
            }
            catch (IOException e) {
                TLogger.e(tag, "Ignore this exception as we need not have anything else to close");
            }
        }
    }
}
