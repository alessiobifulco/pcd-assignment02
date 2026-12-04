import java.io.File;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingUtilities;

public class FSStatController {

    private final FSStatLib lib;
    private FSStatGUI view;
    private volatile FSReportFuture currentFuture;

    public FSStatController(FSStatLib lib) {
        this.lib = lib;
    }

    public void setView(FSStatGUI view) {
        this.view = view;
    }

    public void startAnalysis(File directory, long maxFS, int nb) {
        if (!directory.exists() || !directory.isDirectory()) {
            view.appendLog("Invalid directory path.");
            return;
        }

        view.setRunning(true);
        view.clearLog();
        view.appendLog("Started scanning: " + directory.getAbsolutePath());

        FSReportFuture future = lib.getFSReport(directory, maxFS, nb);
        this.currentFuture = future;

        Thread.ofVirtual().start(() -> {
            try {
                while (!future.isDone()) {
                    FSReport current = future.getCurrentReport();
                    SwingUtilities.invokeLater(() -> view.appendLog(
                            "[In progress] Files: " + current.getTotalFiles()
                                    + " | Distribution: " + current.getSizeDistribution()));
                    Thread.sleep(50);
                }

                FSReport finalReport = future.get();
                SwingUtilities.invokeLater(() -> {
                    view.appendLog("[Completed] Total files: " + finalReport.getTotalFiles()
                            + " | Final distribution: " + finalReport.getSizeDistribution());
                    view.setRunning(false);
                });
            } catch (CancellationException e) {
                FSReport partial = future.getCurrentReport();
                SwingUtilities.invokeLater(() -> {
                    view.appendLog("[Stopped] Scan cancelled. Partial files: " + partial.getTotalFiles()
                            + " | Distribution: " + partial.getSizeDistribution());
                    view.setRunning(false);
                });
            } catch (ExecutionException | InterruptedException e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
                SwingUtilities.invokeLater(() -> {
                    view.appendLog("[Error] " + e.getMessage());
                    view.setRunning(false);
                });
            }
        });
    }

    public void stopAnalysis() {
        FSReportFuture future = this.currentFuture;
        if (future != null && !future.isDone()) {
            future.cancel(true);
        }
    }
}