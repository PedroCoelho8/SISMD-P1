import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import com.sun.management.OperatingSystemMXBean;

public class WordsCountMultiNoPool {
    static final int maxPages = 30000;
    static final String fileName = Config.get("input.file");
    static final int THREAD_COUNT = 10; // Thread count above 10 doesn't get much better (some millisseconds)
    static final String className = WordsCountMultiNoPool.class.getName();
    static final AtomicInteger processedPages = new AtomicInteger(0);

    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();

        Iterable<Page> pages = new Pages(maxPages, fileName);

        int totalPages = 0;
        for (Page page : pages) {
            if (page == null) break;
            totalPages++;
        }

        pages = new Pages(maxPages, fileName);

        List<WordCounterThread> threads = new ArrayList<>();
        Iterator<Page> pageIterator = pages.iterator();

        for (int i = 0; i < THREAD_COUNT; i++) {
            WordCounterThread thread = new WordCounterThread(pageIterator, totalPages, THREAD_COUNT, i);
            threads.add(thread);
            thread.start();
        }


        for (WordCounterThread thread : threads) {
            thread.join();
        }

        Map<String, Integer> finalCounts = new HashMap<>();
        for (WordCounterThread thread : threads) {
            mergeCounts(finalCounts, thread.getCounts());
        }

        LinkedHashMap<String, Integer> sorted = finalCounts.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey, Map.Entry::getValue,
                        (e1, e2) -> e1, LinkedHashMap::new));

        sorted.forEach((word, count) ->
                System.out.println("Word: '" + word + "' with total " + count + " occurrences!")
        );

        long endTime = System.currentTimeMillis();
        double durationMs = (endTime - start) ;

        System.out.println("Processed pages: " + totalPages);
        System.out.println("Elapsed time: " + durationMs + "ms");

        GarbageCollector.logFinalMemoryAndGcStats(finalCounts.size(), className);
    }

    private static void mergeCounts(Map<String, Integer> global, Map<String, Integer> local) {
        for (Map.Entry<String, Integer> entry : local.entrySet()) {
            global.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
    }

    static class WordCounterThread extends Thread {
        private final Iterator<Page> pageIterator;
        private final int threadId;
        private final int threadCount;
        private final int totalPages;
        private final Map<String, Integer> counts = new HashMap<>();

        WordCounterThread(Iterator<Page> pageIterator, int totalPages, int threadCount, int threadId) {
            this.pageIterator = pageIterator;
            this.totalPages = totalPages;
            this.threadCount = threadCount;
            this.threadId = threadId;
        }

        @Override
        public void run() {
            int pageIndex = 0;

            // Use synchronized blocks when accessing the shared iterator
            while (true) {
                Page page;
                synchronized (pageIterator) {
                    if (!pageIterator.hasNext()) {
                        break;
                    }
                    page = pageIterator.next();
                    pageIndex++;
                }

                if (page == null) break;

                // Process the page
                Iterable<String> words = new Words(page.getText());
                for (String word : words) {
                    if (word.length() > 1 || word.equals("a") || word.equals("I")) {
                        counts.merge(word, 1, Integer::sum);
                    }
                }

                int totalProcessed = processedPages.incrementAndGet();
                try {
                    GarbageCollector.logMemoryUsage(totalProcessed, counts.size(), className);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        public Map<String, Integer> getCounts() {
            return counts;
        }
    }
}