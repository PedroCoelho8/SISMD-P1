import java.util.HashMap;
import java.util.Map;

public class BenchmarkRunner {
    private static final int RUNS = 5;

    public static void main(String[] args) {
            runBenchmark("WordCount",() -> {
                try {
                    WordCount.main(new String[0]);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            runBenchmark("WordsCountMultiNoPool",() -> {
                try {
                    WordsCountMultiNoPool.main(new String[0]);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            runBenchmark("WordsCountMultiWithPool",() -> {
                try {
                    WordsCountMultiWithPool.main(new String[0]);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            runBenchmark("WordsCountCompletableFuture",() -> {
                try {
                    WordsCountCompletableFuture.main(new String[0]);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            runBenchmark("WordsCountForkJoin", () -> WordsCountForkJoinPool.main(new String[0]));
    }


    private static void runBenchmark(String name, Runnable task) {
        System.out.println("Running: " + name);

        long[] times = new long[RUNS];

        for (int i = 0; i < RUNS; i++) {
            Map<String, Integer> finalCounts = new HashMap<>();

            System.gc(); // Pede GC para limpar memória
            long start = System.currentTimeMillis();
            try {
                task.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();

            times[i] = end - start;
            System.out.println("Run " + (i + 1) + ": " + times[i] + " ms");
        }

        // Ignora a primeira execução (warm-up)
        long sum = 0;
        for (int i = 1; i < RUNS; i++) {
            sum += times[i];
        }
        double average = sum / (double) (RUNS - 1);

        System.out.println(name + " average time (excluding warm-up): " + average + " ms");
        System.out.println("-----------------------------------");
    }
}
