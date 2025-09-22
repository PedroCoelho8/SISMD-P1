import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class WordsCountMultiWithPool {

    static final int maxPages = 30000;
    static final String fileName = Config.get("input.file");
    static final int THREAD_COUNT = 10;
    static final String className = WordsCountMultiWithPool.class.getName();
    static final AtomicInteger processedPages = new AtomicInteger(0);

    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();

        Iterable<Page> pages = new Pages(maxPages, fileName);
        Iterator<Page> iterator = pages.iterator();
        List<Future<Map<String, Integer>>> futures = new ArrayList<>();
        ExecutorService pool = Executors.newFixedThreadPool(THREAD_COUNT);

        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(pool.submit(new WordCounterTask(iterator)));
        }

        Map<String, Integer> finalCounts = new HashMap<>();
        for (Future<Map<String, Integer>> future : futures) {
            Map<String, Integer> partialCounts = future.get();
            mergeCounts(finalCounts, partialCounts);
        }

        pool.shutdown();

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

        long end = System.currentTimeMillis();
        System.out.println("Processed pages: " + processedPages.get());
        System.out.println("Elapsed time: " + (end - start) + "ms");

        GarbageCollector.logFinalMemoryAndGcStats(finalCounts.size(), className);

    }

    private static void mergeCounts(Map<String, Integer> global, Map<String, Integer> local) {
        for (Map.Entry<String, Integer> entry : local.entrySet()) {
            global.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
    }

    static class WordCounterTask implements Callable<Map<String, Integer>> {
        private final Iterator<Page> iterator;
        private static final Object lock = new Object(); // shared lock for synchronized access

        WordCounterTask(Iterator<Page> iterator) {
            this.iterator = iterator;
        }

        @Override
        public Map<String, Integer> call() {
            Map<String, Integer> counts = new HashMap<>();

            while (true) {
                Page page;

                // Safely get the next page
                synchronized (lock) {
                    if (!iterator.hasNext()) break;
                    page = iterator.next();
                }
                if(page!=null) {
                    for (String word : new Words(page.getText())) {
                        if (word.length() > 1 || word.equals("a") || word.equals("I")) {
                            counts.merge(word, 1, Integer::sum);
                        }
                    }
                }
                int totalProcessed = processedPages.incrementAndGet();
                try {
                    GarbageCollector.logMemoryUsage(totalProcessed, counts.size(), className);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            return counts;
        }
    }
}
