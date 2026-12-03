import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class FSReportFutureImpl implements FSReportFuture {

    private final Future<FSReport> delegate;
    private final FSStatsMonitor monitor;
    private final ExecutorService workerExecutor;

    public FSReportFutureImpl(Future<FSReport> delegate, FSStatsMonitor monitor, ExecutorService workerExecutor) {
        this.delegate = delegate;
        this.monitor = monitor;
        this.workerExecutor = workerExecutor;
    }

    @Override
    public FSReport getCurrentReport() {
        return monitor.getReport();
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        boolean cancelled = delegate.cancel(mayInterruptIfRunning);
        if (cancelled && mayInterruptIfRunning) {
            workerExecutor.shutdownNow();
        }
        return cancelled;
    }

    @Override
    public boolean isCancelled() {
        return delegate.isCancelled();
    }

    @Override
    public boolean isDone() {
        return delegate.isDone();
    }

    @Override
    public FSReport get() throws InterruptedException, ExecutionException {
        return delegate.get();
    }

    @Override
    public FSReport get(long timeout, TimeUnit unit)
            throws InterruptedException, ExecutionException, TimeoutException {
        return delegate.get(timeout, unit);
    }
}