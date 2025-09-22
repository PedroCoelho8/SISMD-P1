import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class WordsCountCompletableFuture {
    static final int maxPages = 30000;
    static final String fileName = Config.get("input.file");
    static final int THREAD_COUNT = 10;  // Número de threads
    static final String className = WordsCountCompletableFuture.class.getName();
    static AtomicInteger processedPages = new AtomicInteger(0);

    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();

        // Use the Pages iterable directly
        Iterable<Page> pages = new Pages(maxPages, fileName);

        // Create queue and fill it from the iterable
        BlockingQueue<Page> pageQueue = new LinkedBlockingQueue<>();
        int totalPages = 0;
        for (Page page : pages) {
            if (page == null) break;
            pageQueue.add(page);
            totalPages++;
        }

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);

        List<CompletableFuture<Map<String, Integer>>> futures = new ArrayList<>();

        for (int i = 0; i < THREAD_COUNT; i++) {
            CompletableFuture<Map<String, Integer>> future = CompletableFuture.supplyAsync(() -> {
                Map<String, Integer> counts = new HashMap<>();

                try {
                    Page page;
                    while ((page = pageQueue.poll()) != null) {
                        Iterable<String> words = new Words(page.getText());
                        for (String word : words) {
                            if (word.length() > 1 || word.equals("a") || word.equals("I")) {
                                counts.merge(word, 1, Integer::sum);
                            }
                        }
                        processedPages.incrementAndGet();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return counts;
            }, executor);

            futures.add(future);
        }

        CompletableFuture<Void> allDone = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));

        CompletableFuture<Map<String, Integer>> finalResult = allDone.thenApply(v -> {
            Map<String, Integer> merged = new HashMap<>();
            for (CompletableFuture<Map<String, Integer>> future : futures) {
                try {
                    Map<String, Integer> result = future.join(); // Usar join() para melhor prática
                    mergeCounts(merged, result);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            return merged;
        });

        Map<String, Integer> finalCounts = finalResult.get();

        LinkedHashMap<String, Integer> sorted = finalCounts.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey, Map.Entry::getValue,
                        (e1, e2) -> e1, LinkedHashMap::new));

        sorted.forEach((word, count) ->
                System.out.println("Word: '" + word + "' with total " + count + " occurrences!"));

        long end = System.currentTimeMillis();
        System.out.println("Processed pages: " + totalPages);
        System.out.println("Elapsed time: " + (end - start) + "ms");

        GarbageCollector.logFinalMemoryAndGcStats(finalCounts.size(), className);
        executor.shutdown();
    }

    private static void mergeCounts(Map<String, Integer> global, Map<String, Integer> local) {
        for (Map.Entry<String, Integer> entry : local.entrySet()) {
            global.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
    }
}