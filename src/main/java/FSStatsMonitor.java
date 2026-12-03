import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class FSStatsMonitor {
    private final long maxFS;
    private final int nb;
    private final Lock lock;
    private long totalFiles;
    private final List<Long> bands;

    public FSStatsMonitor(final long maxFS, final int nb) {
        this.maxFS = maxFS;
        this.nb = nb;
        this.lock = new ReentrantLock();
        this.bands = new ArrayList<>(Collections.nCopies(nb + 1, 0L));
    }

    public final void addFile(final long fileSize) {
        int bandIndex;

        if (fileSize > maxFS) {
            bandIndex = nb;
        } else {
            final double bandWidth = (double) maxFS / nb;
            bandIndex = (int) (fileSize / bandWidth);
            if (bandIndex >= nb) {
                bandIndex = nb - 1;
            }
        }

        lock.lock();
        try {
            totalFiles++;
            bands.set(bandIndex, bands.get(bandIndex) + 1);
        } finally {
            lock.unlock();
        }
    }

    public final FSReport getReport() {
        lock.lock();
        try {
            return new FSReport(totalFiles, new ArrayList<>(bands));
        } finally {
            lock.unlock();
        }
    }
}