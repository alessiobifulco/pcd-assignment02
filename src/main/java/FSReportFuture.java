import java.util.concurrent.Future;

public interface FSReportFuture extends Future<FSReport> {
    FSReport getCurrentReport();
}
