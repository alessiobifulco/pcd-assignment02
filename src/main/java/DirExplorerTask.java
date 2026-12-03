import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class DirExplorerTask implements Runnable {

    private final File directory;
    private final FSStatsMonitor monitor;
    private final ExecutorService executor;

    public DirExplorerTask(File directory, FSStatsMonitor monitor, ExecutorService executor) {
        this.directory = directory;
        this.monitor = monitor;
        this.executor = executor;
    }

    @Override
    public void run() {
        if (Thread.currentThread().isInterrupted()) {
            return;
        }

        File[] entries = directory.listFiles();
        if (entries == null) {
            return;
        }

        List<Future<?>> subTasks = new ArrayList<>();

        for (File entry : entries) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }

            if (entry.isFile()) {
                monitor.addFile(entry.length());
            } else if (entry.isDirectory()) {
                DirExplorerTask subTask = new DirExplorerTask(entry, monitor, executor);
                subTasks.add(executor.submit(subTask));
            }
        }

        for (Future<?> subTask : subTasks) {
            try {
                subTask.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException e) {
                throw new RuntimeException(e.getCause());
            }
        }
    }
}