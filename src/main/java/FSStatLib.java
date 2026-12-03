import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class FSStatLib {

    public FSReportFuture getFSReport(File directory, long maxFS, int nb) {
        FSStatsMonitor monitor = new FSStatsMonitor(maxFS, nb);
        CompletableFuture<FSReport> reportFuture = new CompletableFuture<>();
        ExecutorService workerExecutor = Executors.newVirtualThreadPerTaskExecutor();

        Thread.ofVirtual().start(() -> {
            try (workerExecutor) {
                DirExplorerTask rootTask = new DirExplorerTask(directory, monitor, workerExecutor);
                Future<?> rootFuture = workerExecutor.submit(rootTask);
                rootFuture.get();
                reportFuture.complete(monitor.getReport());
            } catch (Exception e) {
                reportFuture.completeExceptionally(e);
            }
        });

        return new FSReportFutureImpl(reportFuture, monitor, workerExecutor);
    }
}