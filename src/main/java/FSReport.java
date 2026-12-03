import java.util.List;

public class FSReport {
    private final long totalFiles;
    private final List<Long> sizeDistribution;

    public FSReport(final long totalFiles, final List<Long> sizeDistribution) {
        this.totalFiles = totalFiles;
        this.sizeDistribution = sizeDistribution;
    }

    public final long getTotalFiles() {
        return this.totalFiles;
    }

    public final List<Long> getSizeDistribution() {
        return this.sizeDistribution;
    }
}