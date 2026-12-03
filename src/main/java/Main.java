import java.io.File;
import java.util.Scanner;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int choice = scanner.nextInt(); // 1 = complete version, 2 = stop version

        File targetDir = new File(""); // insert a path
        long maxFS = 1000;
        int nb = 4;
        long delta = 2;

        FSStatLib lib = new FSStatLib();
        FSReportFuture future = lib.getFSReport(targetDir, maxFS, nb);

        try {
            int iterations = 0;
            while (!future.isDone()) {
                FSReport current = future.getCurrentReport();
                System.out.println("[In progress #" + iterations + "] Files found: " + current.getTotalFiles()
                        + " | Distribution: " + current.getSizeDistribution());

                if (choice == 2 && iterations == 1) {
                    System.out.println(">>> Sending STOP command (cancel)...");
                    future.cancel(true);
                }

                iterations++;
                Thread.sleep(delta);
            }

            FSReport finalReport = future.get();
            System.out.println("[Completed] Total files: " + finalReport.getTotalFiles()
                    + " | Final distribution: " + finalReport.getSizeDistribution());

        } catch (CancellationException e) {
            FSReport partial = future.getCurrentReport();
            System.out.println("[Cancelled] Scan stopped! Partial count: "
                    + partial.getTotalFiles() + " | Distribution: " + partial.getSizeDistribution());
        } catch (ExecutionException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            System.err.println("Execution interrupted due to an error: " + e);
        }
    }
}