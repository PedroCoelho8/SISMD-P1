import java.util.HashMap;
import java.lang.management.ManagementFactory;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.MemoryMXBean;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class GarbageCollector {
    private static final MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
    private static long lastGcLogTime = 0;
    private static final long GC_LOG_INTERVAL_MS = 2000; // Log every 2 seconds

    public static void logMemoryUsage(int pagesProcessed, int wordCount, String className) throws Exception {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastGcLogTime > GC_LOG_INTERVAL_MS) {
            MemoryUsage heapUsage = memoryMXBean.getHeapMemoryUsage();
            MemoryUsage nonHeapUsage = memoryMXBean.getNonHeapMemoryUsage();

            String message = String.format(Locale.US,
                    "Pages: %d | Heap: %s/%s (%.1f%%) | Non-Heap: %s | Dictionary: %,d words",
                    pagesProcessed,
                    formatSize(heapUsage.getUsed()),
                    formatSize(heapUsage.getMax()),
                    (double) heapUsage.getUsed() / heapUsage.getMax() * 100,
                    formatSize(nonHeapUsage.getUsed()),
                    wordCount);

            logMessage(message, className);
            lastGcLogTime = currentTime;
        }
    }

    public static void logFinalMemoryAndGcStats(int wordCount, String className) throws Exception {
        MemoryUsage heapUsage = memoryMXBean.getHeapMemoryUsage();
        MemoryUsage nonHeapUsage = memoryMXBean.getNonHeapMemoryUsage();

        StringBuilder sb = new StringBuilder();
        sb.append("\n=== Memory Statistics ===\n");
        sb.append(String.format("Final Heap Usage: %s/%s (%.1f%%)\n",
                formatSize(heapUsage.getUsed()),
                formatSize(heapUsage.getMax()),
                (double) heapUsage.getUsed() / heapUsage.getMax() * 100));
        sb.append("Non-Heap Usage: ").append(formatSize(nonHeapUsage.getUsed())).append("\n");
        sb.append("Word Dictionary Size: ").append(String.format(Locale.US, "%,d", wordCount)).append(" entries\n");

        sb.append("\n=== Garbage Collection Statistics ===\n");
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            sb.append(gcBean.getName()).append(":\n");
            sb.append("  - Collection Count: ").append(gcBean.getCollectionCount()).append("\n");
            sb.append("  - Collection Time: ").append(gcBean.getCollectionTime()).append("ms\n");
        }

        logMessage(sb.toString(), className+"_metrics");
        System.out.println(sb);
    }

    private static void logMessage(String message, String className) throws Exception {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        try (PrintWriter writer = new PrintWriter(new FileWriter(className+".log", true))) {
            writer.println("[" + timestamp + "] " + message);
        }
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp-1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
}