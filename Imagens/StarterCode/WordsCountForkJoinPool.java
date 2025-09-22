import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class WordsCountForkJoinPool {

    static final int maxPages = 30000;
    static final String fileName = Config.get("input.file");
    static final String className = WordsCountForkJoinPool.class.getName();
    static final int CHUNK_SIZE = 400;
    static final int THRESHOLD = Math.max(50, CHUNK_SIZE / (Runtime.getRuntime().availableProcessors() * 2));

    static final int PARALLELISM = Runtime.getRuntime().availableProcessors();

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        try {
            ForkJoinPool pool = new ForkJoinPool(PARALLELISM);
            ConcurrentHashMap<String, Integer> globalCounts = new ConcurrentHashMap<>(100000, 0.75f, PARALLELISM);
            AtomicInteger processedPages = new AtomicInteger(0);

            List<List<Page>> allChunks = new ArrayList<>();

            Iterator<Page> pageIterator = new Pages(maxPages, fileName).iterator();
            List<Page> chunk = new ArrayList<>(CHUNK_SIZE);

            System.out.println("Loading pages...");
            int pageCounter = 0;
            while (pageIterator.hasNext() && pageCounter < maxPages) {
                Page page = pageIterator.next();
                if (page == null) break;

                chunk.add(page);
                pageCounter++;

                if (chunk.size() >= CHUNK_SIZE) {
                    allChunks.add(new ArrayList<>(chunk));
                    chunk.clear();
                }
            }

            if (!chunk.isEmpty()) {
                allChunks.add(new ArrayList<>(chunk));
            }

            if (!chunk.isEmpty()) {
                allChunks.add(new ArrayList<>(chunk));
            }
            System.out.println("Loaded " + allChunks.size() + " chunks");

            CountedCompleter<?> task = new CountedCompleter<Void>(null) {
                @Override
                public void compute() {
                    setPendingCount(allChunks.size());

                    for (List<Page> currentChunk : allChunks) {
                        new CountedCompleter<Void>(this) {
                            @Override
                            public void compute() {
                                WordCountTask task = new WordCountTask(currentChunk, 0, currentChunk.size(), globalCounts);
                                pool.invoke(task);

                                processedPages.addAndGet(currentChunk.size());

                                int pages = processedPages.intValue();

                                try {
                                    GarbageCollector.logMemoryUsage(pages, globalCounts.size(), className);
                                } catch (Exception e) {
                                    throw new RuntimeException(e);
                                }
                                tryComplete();
                            }
                        }.fork();
                    }
                    tryComplete();
                }

                @Override
                public void onCompletion(CountedCompleter<?> caller) {
                    globalCounts.entrySet().stream()
                            .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                            .limit(3)
                            .forEach(e -> System.out.println("Word: '" + e.getKey() + "' with total " + e.getValue() + " occurrences!"));

                    long end = System.currentTimeMillis();
                    System.out.println("Processed pages: " + processedPages.get());
                    System.out.println("Elapsed time: " + (end - start) + "ms");

                    try {
                        GarbageCollector.logFinalMemoryAndGcStats(globalCounts.size(), className);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            };

            pool.invoke(task);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static class WordCountTask extends RecursiveTask<Void> {
        private final List<Page> pages;
        private final int start, end;
        private final ConcurrentHashMap<String, Integer> globalCounts;

        private static final ThreadLocal<Map<String, Integer>> localCountsCache =
                ThreadLocal.withInitial(HashMap::new);

        WordCountTask(List<Page> pages, int start, int end, ConcurrentHashMap<String, Integer> globalCounts) {
            this.pages = pages;
            this.start = start;
            this.end = end;
            this.globalCounts = globalCounts;
        }

        @Override
        protected Void compute() {
            if (end - start <= THRESHOLD) {
                processSequentially();
                return null;
            } else {
                int mid = (start + end) / 2;
                WordCountTask left = new WordCountTask(pages, start, mid, globalCounts);
                WordCountTask right = new WordCountTask(pages, mid, end, globalCounts);
                right.fork();
                left.compute();
                right.join();
                return null;
            }
        }

        private void processSequentially() {
            Map<String, Integer> localCounts = localCountsCache.get();
            localCounts.clear();

            for (int i = start; i < end; i++) {
                Iterable<String> words = new Words(pages.get(i).getText());
                for (String word : words) {
                    if (word.length() > 1 || word.equals("a") || word.equals("I")) {
                        localCounts.merge(word, 1, Integer::sum);
                    }
                }
            }

            if (!localCounts.isEmpty()) {
                for (Map.Entry<String, Integer> entry : localCounts.entrySet()) {
                    String word = entry.getKey();
                    Integer count = entry.getValue();

                    globalCounts.compute(word, (k, v) -> v == null ? count : v + count);
                }
            }
        }
    }
}