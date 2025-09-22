# PROJECT 1 SISMD

## Cover

**Class identification**: M1D

**Group members**:

- Pedro Nuno Santiago Alves: 1201416;
- Pedro Miguel Santos Coelho: 1240485;

## Introduction

The goal of this project is to implement and analyze different approaches to process large volumes of data efficiently on multicore systems. The project focuses on finding the frequency of words in English texts by processing a large Wikipedia data dump. The performance of each implementation will be measured and analyzed to understand how different concurrency models affect execution time and resource utilization. The conclusions will compare all implementations developed and their results.

The file used for these tests was from 2024, and right now, the current link for enwiki files doesn't provide it, but since our presentation is 2 days after the submission, this wetransfer link contains the file with 1 GB used.

https://we.tl/t-zFCUpLbEtM

## Objectives

The project requires the implementation of different approaches:

**1. Sequential Solution**: A baseline implementation that processes the data sequentially without any concurrency. This one is already implemented in the code to serve as a baseline.

**2. Multithreaded Solution (Without Thread Pools)**: An explicit multithreaded implementation where threads are manually managed, focusing on work distribution and synchronization.

**3. Multithreaded Solution (With Thread Pools)**: An implementation utilizing thread pools to manage threads efficiently, reducing the overhead of thread creation and destruction.

**4. Fork/Join Framework Solution**: A solution leveraging the Fork/Join framework to recursively split tasks and join results, suitable for divide-and-conquer algorithms.

**5. CompletableFutures-Based Solution**: An asynchronous implementation using CompletableFuture to manage tasks and their dependencies without explicit thread management.

**6. Garbage Collector Tuning**: Configure and tune Java garbage collectors to optimize memory management and improve application performance.

And therefore, we have 5 implementations and 6 reviews to make:

- Pedro Alves (1201416): 2, 4;
- Pedro Coelho (1240485): 3, 5;
- Group : 1, 6;

Since we are a group of 2 with 5 implementations to make, the first person to finish their part is to develop the 6th implementation, and the other one has to review the already given implementation (1).

## Questions to the teacher

- **Q1**: How many different examples should be used to show results?

- **A1**: tamanhos diferentes do mesmo -> mostrar imagens diferenciadoras

- **Q2**: How many threads should the multithread with no thread pools be launching?

- **A2**: hardcoded, however we like

## Implementation Approaches

After cleaning up questioning, it was defined 3 maxPages values have to be set for tests:

1. 10000

2. 20000

3. 30000

Subsequent amounts would crash the program and therefore these values already show significant differences.

Also, there should be tests with about a file with around 1 GB;

1. It has around 27000 pages

2. The sequential processing for 30000 pages takes around 55 seconds, which is considered a significant amount of time.

3. At this scale, the differences between the solutions become more significant.

So that each review has to be around these 2 files and these values of maximumPages. 

It was also implemented a Garbage Collector monitoring for Java, which includes the use of some VM options:

1. -XX:+DisableExplicitGC : Disables explicit calls to Garbage Collector (e.g., System.gc()), but automatic GC is still active.

2. -XX:+UseG1GC : Aims to balance low pause times with high throughput.

3. -XX:+UseParallelGC : Utilizes multiple threads for garbage collection but does not run concurrently with the application.

4. -XX:+UseSerialGC : Uses a single thread and is optimized for applications with a small memory footprint.

All these options have to be tested for each of the Page's amounts.

### Sequential Solution

This approach processes pages sequentially, where each page is read and its words are counted one by one. For each word, the program checks its length and counts the occurrences, excluding shorter words unless they are "a" or "I."

The program runs through the pages, incrementing the count for each word and using a HashMap to store the results. It also tracks memory usage during the process, logging it at regular intervals.

The word counts are then sorted in descending order, and the top three most frequent words are displayed.

This solution is simple and straightforward, processing one page at a time without parallelism, which makes it less efficient compared to the parallelized version.

### Multithreaded Solution (Without Thread Pools)

This approach creates threads explicitly in order to follow the producer-consumer pattern. It also gives us control over the concurrency to give complexity in its coordination and the management of the resources.

The count for these threads is defined manually (THREAD_COUNT) and it may vary depending on as to how much the user wants to define.


![MultiThread](Imagens/MultiNoPools/Development/multinopools.PNG)

The Thread count was defined to 10 because the program became slower by increasing or decreasing that amount.

The rest of this solution goes as the sequential's. It just starts many threads at the same time.

### Multithreaded Solution (With Thread Pools)

This approach uses a fixed thread pool in order to manage the concurrency more efficiently. Instead of creating and destroying threads for each task, a limited number of threads are created once and then reused to execute multiple tasks.

The count for these threads is defined manually (THREAD_COUNT) and it may vary depending on how much the user wants to define.

Thread reuse helps to minimize the overhead of thread creation and destruction, making the execution more scalable and stable, especially when dealing with a large number of tasks.

![multiwithpool.png](Imagens/MultiWithPools/Development/multiwithpool.png)

The thread count was defined to 10 because the program became slower by increasing or decreasing that amount.

The rest of this solution goes as the sequential's. It just distributes the tasks across a fixed number of worker threads instead of starting one thread per task.

### Fork/Join Framework Solution

ForkJoinPool is a very efficient task splitter handler and also manages automatically the pool of threads. It is designed for tasks that can be broken down into smaller, independent subtasks, like these pages; it is also suitable for divide-and-conquer algorithms.

There are 5 values to be set at the beginning of this solution:

- **maxPages**: the maximum number of pages from the file. It is a variable across all solutions and tests.

- **fileName**: the file name set at application.properties

- **CHUNK_SIZE**: the size of each chunk to be divided and conquered

- **Threshold**: value to compare with start and end for dataprocessing. it is based on the chunk_size's values

- **PARALLELISM**: value of the pc's available processors to start the forkjoinpool;

ForkJoinPool is a manager of ForkJoinTask's and it must be control by the system's available processors. It provides an efficient parallelism, has a good scalability and threads are always productive.

This class uses 2 methods:

- **fork()**: schedule of a subtask (asynchronously)

- **join()**: waits for its result


![ForkJoin](Imagens/ForkJoin/Development/forkjoin.PNG)

1. verifies if the passed time is  within the threshold;
2. if it's not, it proceeds to get the counts;
3. if it's, it still created new tasks. One to be ran (right) and another one to start running (left), recursively calling itself.

This is the whole process to happen. It always created more and more threads as suitable as they can be created and starts to count in many partitions.

Therefore, it becomes a tree always growing to the left side and running on the right.

### CompletableFutures-Based Solution

The CompletableFuture approach provides an asynchronous and efficient way to divide work across multiple threads using a fixed thread pool. It is ideal for parallel processing where tasks can be independently executed and later combined into a final result, just like counting words across different pages.

At the beginning of this solution, there are 4 main configuration values:

- **maxPages**: the maximum number of pages to load from the file. It is consistent across all tests and solutions.

- **fileName**: the input file name, which is read from application.properties.

- **THREAD_COUNT**: the number of threads to be used in the fixed thread pool.

- **processedPages**: an AtomicInteger to safely track the total number of pages processed across threads.

![img.png](Imagens/CompletableFuture/Developtment/Config.png)

The CompletableFuture API provides a non-blocking way to perform operations asynchronously, making it ideal for scenarios that require multiple parallel computations and then a combination of all results.

This class uses two important mechanisms:

- **supplyAsync()**: submits a computation to the Executor and returns a CompletableFuture that will hold the result.

![1.png](Imagens/CompletableFuture/Developtment/1.png)


- **thenApply()**: allows to transform the result of a CompletableFuture once the asynchronous computation completes.

![2.png](Imagens/CompletableFuture/Developtment/2.png)

- In addition, by using a fixed thread pool as the Executor, submitted tasks are internally managed through a blocking queue, which ensures that if all threads are busy, new tasks are temporarily queued and safely executed once a thread becomes available.  This queuing mechanism is crucial to maintain efficient and controlled parallelism.

![img.png](Imagens/CompletableFuture/Developtment/img.png)
### Garbage Collector Tuning

There are 3 types of garbage collector used in this project: parallel, serial and g1. Their summaries are already explained before.

Each of the implementations will be run without any of them and also for each of the types of garbage collector and values of maxpages

Even when it is disabled, Java still makes Garbage Collector's being run on the JVM machine, therefore it is never really disabled.

There are 2 methods used:

![log memory usage](Imagens/GarbageCollector/logmemoryusage.PNG)

This method logs every 2 seconds information on the hip being used

![log memory usage](Imagens/GarbageCollector/logs-usage.PNG)

This is one of the examples of it showing in the log files created.

These log files also don't clear up, so we have persistent logs that always get updated.

![log memory usage](Imagens/GarbageCollector/mem-usage-u.PNG)

And this is one of the examples of its usage in the code.

![log memory usage](Imagens/GarbageCollector/logfinalmemory.PNG)

This other method gives a final statement on the memory and garbage collection statistics. It also prints, which is shown by any run of the programs.

![log memory usage](Imagens/GarbageCollector/logs-final.PNG)

This is one example from the logs, but as in the method shows, it also prints in the console on any run (System.out.println).

![log memory usage](Imagens/GarbageCollector/mem-final-u.PNG)

This last example is just showing how it is used: right when the program is finishing.

At last, the logs are shown at the base of our repository, assuring that each pc can see its logs and doesn't have to share them by git:

![log memory usage](Imagens/GarbageCollector/all-logs.PNG)

## Concurrency and Synchronization

In order to achieve correct concurrency and synchronization, there are several classes used in various solutions

- **ConcurrentHashMap<String,Integer>**: in order to save the top 3 words with most occurences, there has to be a Map to save the pair word-count. This class is intended to be a better HashMap for concurrent access and modification by multiple threads. Even though it comes with an efficiency cost, it has to be the chosen map

- **ThreadLocal<Map<String, Integer>>**: it makes each thread have its own map, isolating each thread and especifically useful for caching.

## Execution Time && Resource utilization

This topic evaluates the execution time for each of the implementations as well as the resource utilization.

It will also include the scalability analysis in terms of execution time, varying values of the maximum pages especially.

Each section of maximum pages will have 4 different types of garbage collector tuning.

DISCLAIMER: some of the values for CPU usage appear as negative values. Those inconsistencies on the used tool (VisualVM) were ignored and values considered for least/most cpu usage correspond to the area occupied in the graph.

### 10000 pages

#### Disabled GC

- **Sequential Solution**

![Sequential disable 10000](Imagens/Sequencial/10000/Disable/disable-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools disable 10000](Imagens/MultiNoPools/10000/Disable/disable-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools disable 10000](Imagens/MultiWithPools/10000/Disable/disable-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin disable 10000](Imagens/ForkJoin/10000/Disable/disable-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture disable 10000](Imagens/CompletableFuture/10000/Disable/disable-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin/MultiWithPools/MultiNoPools (7 seconds)

**Slowest runtime**: Sequential (19 seconds)

**Least cpu usage**: Sequential (most of the time around 10 %)

**Most cpu usage**: MultiNoPools (most of the time between 70-90%)

**Least heap usage**: Sequential (around 540 MB)

**Most heap usage**: ForkJoin (around 2 GB)

**Final statement**: In this case, all of the options seem fine for the needed purpose: runtime or cpu/heap usage, but the multi with pools is as fast and doesnt need as much space as the forkjoin, therefore being the best

#### G1 GC

- **Sequential Solution**

![Sequential g1gc 10000](Imagens/Sequencial/10000/G1/g1gc-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools g1gc 10000](Imagens/MultiNoPools/10000/G1/g1gc-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools g1gc 10000](Imagens/MultiWithPools/10000/G1/g1gc-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin g1gc 10000](Imagens/ForkJoin/10000/G1/g1gc-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture g1gc 10000](Imagens/CompletableFuture/10000/G1/g1gc-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin (6 seconds)

**Slowest runtime**: Sequential (17 seconds)

**Least cpu usage**: Sequential (around 15% most of the time)

**Most cpu usage**: ForkJoin (more than 90% most of the time)

**Least heap usage**: Sequential (around 275 MB)

**Most heap usage**: ForkJoin (around 2 GB)

**Final statement**: In this case, its a deal between Sequential and ForkJoin between cpu/heap usage and runtime, while using this GC

#### Parallel GC

- **Sequential Solution**

![Sequential parallel 10000](Imagens/Sequencial/10000/Parallel/parallel-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools parallel 10000](Imagens/MultiNoPools/10000/Parallel/parallel-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools parallel 10000](Imagens/MultiWithPools/10000/Parallel/parallel-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin parallel 10000](Imagens/ForkJoin/10000/Parallel/parallel-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture parallel 10000](Imagens/CompletableFuture/10000/Parallel/parallel-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: MultiNoPools (6 seconds)

**Slowest runtime**: Sequential (19 seconds)

**Least cpu usage**: Sequential (around 10% most of the time)

**Most cpu usage**: CompletableFuture/MultiNoPools/MultiPools (they have a high area of cpu usage)

**Least heap usage**: Sequential (around 600 MB)

**Most heap usage**: MultiNoPools/ForkJoin (around 2 GB)

**Final statement**: This shows that multi no pools is the best for this case in terms of runtime, but sequential is still the best in heap/cpu usage

#### Serial GC

- **Sequential Solution**

![Sequencial serial 10000](Imagens/Sequencial/10000/Serial/serial-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools serial 10000](Imagens/MultiNoPools/10000/Serial/serial-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools serial 10000](Imagens/MultiWithPools/10000/Serial/serial-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin serial 10000](Imagens/ForkJoin/10000/Serial/serial-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture serial 10000](Imagens/CompletableFuture/10000/Serial/serial-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: CompletableFuture (6 seconds)

**Slowest runtime**: Sequential (18 seconds)

**Least cpu usage**: Sequential (around 10% most of the time)

**Most cpu usage**: CompletableFuture/MultiNoPools/MultiWithPools (all of them occupy most of the time more than 90%)

**Least heap usage**: Sequential (around 500 MB)

**Most heap usage**: CompletableFuture (around 1,85 GB)

**Final statement**: The completable future is the best in runtime and the sequential remains the best in heap/cpu usage.

#### 10000 pages' conclusion

This is just a base to show there is a difference between the given algorithm and the newly developed algorithms.

The difference in times is only around 1 second for all of them, and it may be due to something being ran on the pc outside of the thread that makes these values change.

There are no serious conclusions which can determine the best implementation with 10000 words.

### 20000 pages

#### Disabled GC

- **Sequential Solution**

![Sequential disable 20000](Imagens/Sequencial/20000/Disable/disable-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools disable 20000](Imagens/MultiNoPools/20000/Disable/disable-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools disable 20000](Imagens/MultiWithPools/20000/Disable/disable-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin disable 20000](Imagens/ForkJoin/20000/Disable/disable-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture disable 20000](Imagens/CompletableFuture/20000/Disable/disable-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin (11 seconds)

**Slowest runtime**: Sequential (39 seconds)

**Least cpu usage**: Sequential (around 10 % most of the time)

**Most cpu usage**: ForkJoin (around 90% most of the time)

**Least heap usage**: Sequential (around 575 MB)

**Most heap usage**: CompletableFuture (around 2,9 GB)

**Final statement**: This is yet again another battle between runtime and usages for forkjoin or sequential.

#### G1 GC

- **Sequential Solution**

![Sequential g1gc 20000](Imagens/Sequencial/20000/G1/g1gc-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools g1gc 20000](Imagens/MultiNoPools/20000/G1/g1gc-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools g1gc 20000](Imagens/MultiWithPools/20000/G1/g1gc-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin g1gc 20000](Imagens/ForkJoin/20000/G1/g1gc-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture g1gc 20000](Imagens/CompletableFuture/20000/G1/g1gc-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin/CompletableFuture (13 seconds)

**Slowest runtime**: Sequential (35 seconds)

**Least cpu usage**: Sequential (around 10% most of the time)

**Most cpu usage**: ForkJoin (most of the time above 80%)

**Least heap usage**: Sequential (around 500 MB)

**Most heap usage**: ForkJoin (around 2,9 GB)

**Final statement**: In this case, although their values are around the same, CompletableFuture was a bit better in terms of heap and cpu usage therefore it might be a better option in terms of runtime compared to ForkJoin. Sequential remains to be the best in cpu/heap usage.

#### Parallel GC

- **Sequential Solution**

![Sequencial parallel 20000](Imagens/Sequencial/20000/Parallel/parallel-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools parallel 20000](Imagens/MultiNoPools/20000/Parallel/parallel-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools parallel 20000](Imagens/MultiWithPools/20000/Parallel/parallel-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin parallel 20000](Imagens/ForkJoin/20000/Parallel/parallel-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture parallel 20000](Imagens/CompletableFuture/20000/Parallel/parallel-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin (11 seconds)

**Slowest runtime**: Sequential (37 seconds)

**Least cpu usage**: Sequential (Around 10% most of the time)

**Most cpu usage**: CompletableFuture/MultiNoPools (big areas from 20 to more than 90%)

**Least heap usage**: Sequential (around 700 MB)

**Most heap usage**: MultiNoPool (around 3 GB)

**Final statement**: In this case, forkjoin seems to be the best in terms of runtime, and sequential remains on the spot for best usage of cpu and heap

#### Serial GC

- **Sequential Solution**

![Sequencial serial 20000](Imagens/Sequencial/20000/Serial/serial-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools serial 20000](Imagens/MultiNoPools/20000/Serial/serial-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools serial 20000](Imagens/MultiWithPools/20000/Serial/serial-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin serial 20000](Imagens/ForkJoin/20000/Serial/serial-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture serial 20000](Imagens/CompletableFuture/20000/Serial/serial-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin (13 seconds)

**Slowest runtime**: Sequential (38 seconds)

**Least cpu usage**: Sequential (around 10% most of the time)

**Most cpu usage**: ForkJoin (around 90% most of the time)

**Least heap usage**: Sequential (around 650 MB)

**Most heap usage**: MultiWithPools (around 2,85 GB)

**Final statement**: The sequential remains the best in heap/cpu usage, and Forkjoin the best in runtime.


#### 20000 pages' conclusion

These tests already show that Fork Join is the fastest in most, but there is still one case where the Completable Future's runtime is the same as ForkJoin's.

The sequential remains the best in resource management, since it uses so little of them.

### 30000 pages

#### Disabled GC

- **Sequential Solution**

![Sequential disable 30000](Imagens/Sequencial/30000/Disable/disable-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools disable 30000](Imagens/MultiNoPools/30000/Disable/disable-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools disable 30000](Imagens/MultiWithPools/30000/Disable/disable-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin disable 30000](Imagens/ForkJoin/30000/Disable/disable-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture disable 30000](Imagens/CompletableFuture/30000/Disable/disable-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin (19 seconds)

**Slowest runtime**: Sequential (52 seconds)

**Less cpu usage**: CompletableFuture (up to 90%, but has a much less area)

**Most cpu usage**: ForkJoin (up to 90%, but with bigger area of occupation)

**Less heap usage**: Sequential (around 600 MB)

**Most heap usage**: MultiWithPools (around 3.4 GB)

**Final statement**: The results came as expected. Depending on whether the runtime or the cpu/heap usage has the most value, the ForkJoin or the CompletableFuture seem to be the best options, respectively. ForkJoin has a comparable amount of heap and cpu usage to the other methods not mentioned.

#### G1 GC

- **Sequential Solution**

![Sequential g1gc 30000](Imagens/Sequencial/30000/G1/g1gc-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools g1gc 30000](Imagens/MultiNoPools/30000/G1/g1gc-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools g1gc 30000](Imagens/MultiWithPools/30000/G1/g1gc-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin g1gc 30000](Imagens/ForkJoin/30000/G1/g1gc-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture g1gc 30000](Imagens/CompletableFuture/30000/G1/g1gc-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin (20 seconds)

**Slowest runtime**: Sequential (54 seconds)

**Less cpu usage**: MultiNoPools/MultiPools (have approximately the same area)

**Most cpu usage**: ForkJoin (up to 90%)

**Less heap usage**: Sequential (around 650 MB)

**Most heap usage**: MultiWithPools (around 3.35 GB)

**Final statement**: Same statement applies from before, some values change especially on runtime due to the use of garbage collector

#### Parallel GC

- **Sequential Solution**

![Sequencial parallel 30000](Imagens/Sequencial/30000/Parallel/parallel-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools parallel 30000](Imagens/MultiNoPools/30000/Parallel/parallel-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools parallel 30000](Imagens/MultiWithPools/30000/Parallel/parallel-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin parallel 30000](Imagens/ForkJoin/30000/Parallel/parallel-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture parallel 30000](Imagens/CompletableFuture/30000/Parallel/parallel-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin (21 seconds)

**Slowest runtime**: Sequential (55 seconds)

**Less cpu usage**: Sequential (area is much less than the others)

**Most cpu usage**: MultiWithPools (area is bigger than other measurements)

**Less heap usage**: Sequential (around 1.5 GB)

**Most heap usage**: MultiNoPools (around 3.3 GB)

**Final statement**: The cpu usage value became more similar between them but ForkJoin still beats other algorithms in terms of cpu and runtime. This type of GC made it even slower

#### Serial GC

- **Sequential Solution**

![Sequencial serial 30000](Imagens/Sequencial/30000/Serial/serial-visualvm.PNG)

- **Multithreaded Solution (Without Thread Pools)**

![MultiNoPools serial 30000](Imagens/MultiNoPools/30000/Serial/serial-visualvm.PNG)

- **Multithreaded Solution (With Thread Pools)**

![MultiWithPools serial 30000](Imagens/MultiWithPools/30000/Serial/serial-visualvm.PNG)

- **Fork/Join Framework Solution**

![ForkJoin serial 30000](Imagens/ForkJoin/30000/Serial/serial-visualvm.PNG)

- **CompletableFuture-Based Solution**

![CompletableFuture serial 30000](Imagens/CompletableFuture/30000/Serial/serial-visualvm.PNG)

- **Conclusions**

**Fastest runtime**: ForkJoin (21 seconds)

**Slowest runtime**: Sequential (55 seconds)

**Less cpu usage**: Sequential (area is much less than the others)

**Most cpu usage**: MultiWithPools (area is bigger than other measurements)

**Less heap usage**: Sequential (around 650 MB)

**Most heap usage**: MultiNoPools (around 3,45 GB)

**Final statement**: The same from the last function applies here

#### 30000 pages' conclusion

The difference between Garbage Collectors changes every algorithm's runtime, cpu and heap usage, but most of the garbage collector's make them run by a difference of 1-3 seconds slower depending on the method.

This is a significant change of perspective because ForkJoin shows to be the best in runtime even if it is for 2 seconds, it is always better than the other ones in those terms.

The expense of the sequential's low cpu and heap usage relates to the time it takes, 2 and a half times more seconds.

## Final Conclusions

### Why not more than 30000 pages?

When running it with a 100 GB file, the programs crashed after choosing 35-40 thousand max pages.

Because of this limitation, we stuck with the initial setup: around 27,000 words and a 25 GB file, making each test easier and more manageable.

### Efficiency Gains

Even at the 10000 pages limit, there were noticeable differences:

- the sequential implementation has a bigger than 50% difference in runtime, while it is also less cpu/heap exhaustive. This makes sense because only one thread is running at all times, which limits the usage of the pc's resources

- the rest of the implementations have similar or equal runtimes and therefore can't be compared correctly in these values.

When increasing the maximum value to 20000, the differences in runtime and resource usage change a bit:

- the sequential thread still remained with similar differences;

- the multiple threads' implementations start to drive apart in terms of runtime, being 2-3 seconds slower than the remaining implementations, while the resource utilization remained equally big.

- the remaining threads (CompletableFutures and Fork/Join) are too close in terms of runtime and resource utilization, but they are faster than all of them mostly

The values gotten from these amounts was not enough to prove there is one better implementation than the other. Even though fork join is faster than completable future, they difference by 1 second runtime.

Therefore, a new value to maxPages was attributed, 30000:

- the sequential thread still remained with similar differences;

- the multiple threads' implementations drive even more apart from the other threads (4-5 seconds) and still have similar resource utilization.

- the CompletableFutures starts to have significant lower value (2-3 seconds) than Fork/Join, and still have similar resource utilization. These values are significant becaus they round 10% of the runtime.

Despite the earlier limitation regarding page size, and the impossibility of having a bigger value for the maximum of pages, the data extracted from the tests revealed the following trends:

- the sequential implementation is the best in terms of resource utilization, but the slowest in runtime (by a lot).

- the Fork/Join implementation is the best in runtime (differing at least 10% of the time it takes).

- all the implementations except for the sequential has around the same resource exhaustion.

### Scalability

Scalability was assessed by increasing the maxPages' value across three test scenarios(10000, 20000, 30000):

- across all scales, the sequential implementation remained consistent in its characteristics: the slowest in runtime, but with minimal CPU and heap usage. However, as data volume increased, its inefficiency in execution time became more pronounced.

- multithreaded implementations initially performed close to Fork/Join and CompletableFutures but started falling behind at larger scales. By 30,000 pages, they were consistently 4–5 seconds slower, suggesting less effective scaling under increased load.

- Fork/Join and CompletableFutures handled the scaling more gracefully. Up to 20,000 pages, their performance was nearly identical. At 30,000 pages, CompletableFutures outperformed Fork/Join by 2–3 seconds — a significant difference given the scale — without any increase in resource demands.

These observations suggest that Fork/Join and CompletableFutures scale better with increasing workloads, while the manual-threaded approaches degrade in performance. The sequential implementation, while resource-light, fails to scale at all in terms of runtime.

### Overhead Analysis

Analyze the impact of thread management and synchronization on performance.

- **Sequential Solution**
  - Only the main thread is active throughout the execution, resulting in minimal overhead from thread management.
  - We can see that all the Threads ended up finishing at the same time of 46020 ms
  - The rest of the active threads are related to the JVM Garbage Collector.

![sequencial.png](Imagens/Overhead/sequencial.png)


- **Multi Thread with no Pool**
  - A large number of short-lived threads are created for each task, causing high overhead due to thread lifecycle management.
  - Most threads have different execution times, which is expected given that not every page has the same complexity. Once a thread finishes its task, it is immediately terminated and cannot be reused.

![multinopool.png](Imagens/Overhead/multinopool.png)


- **Multi Thread with Pool**
  - A fixed number of threads are reused efficiently for each task, significantly reducing overhead compared to the non-pool version.
  - In this approach, even though the threads have a different running time, we can see that they remain active until every task is completed. This behavior is a result of thread reusability in this approach. The orange sections observed for each pool thread indicate that the thread has finished its current task and is waiting (in an idle state) for new work or for the pool to shut down.

![multiwithpool.png](Imagens/Overhead/multiwithpool.png)
 
- **ForkJoin**
  - The ForkJoinPool manages threads efficiently but can still introduce overhead when there is task-stealing or imbalance between subtasks.
  - The threads have an identical run time, except for 2 threads that show a small period where they were in an idle/waiting state.
  - This could have happened because one thread was ready before tasks were fully available (at the beginning) and another had to wait briefly during execution due to temporary task imbalance.

![forkjoin.png](Imagens/Overhead/forkjoin.png)

- **CompletableFuture**
  - Uses the common ForkJoinPool by default; overhead appears when too many fine-grained asynchronous tasks are scheduled, leading to queuing and extra management cost.
  - The threads have the same run time, as they are created at the same time and only removed when all the tasks are done. We can see that at the all, all tasks are blocked until the last one finishes its tasks.

![completablefuture.png](Imagens/Overhead/completablefuture.png)

### Bottlenecks

This topic has the identification of any limitations or areas where performance does not improve as expected.

- **Sequential**
    - Bottleneck: Everything runs on a single thread, meaning only one CPU core does all the work.
    - Consequence: No matter how many cores the machine has, the program won't run faster unless the actual logic is improved.
    - Observation: The execution time grows linearly with the size of the data, and CPU usage stays low (only one core is fully used).

- **Multithreaded Without Pool**
    - Bottleneck: Too many threads are created manually without control.
    - Consequence: Creating a thread for every task wastes a lot of memory and time because the system spends resources just managing threads instead of doing real work.
    - Observation: When the number of threads gets too high (especially for small tasks), the program actually gets slower instead of faster.

- **Multithreaded With Pool (ExecutorService)**
    - Bottleneck: Limited number of threads and possible waiting in the task queue.
    - Consequence: If the thread pool is too small, tasks get stuck waiting. If it's too big, threads fight over CPU time and performance drops.
    - Observation: There is a "sweet spot" for the number of threads where the performance is the best. Adding more threads after that only makes things worse.

- **CompletableFuture**
    - Bottleneck: Overhead from chaining a lot of asynchronous tasks and sharing the common ForkJoinPool.
    - Consequence: Every async operation adds a bit of coordination overhead. If there are too many, the system's pool gets overloaded and tasks have to wait.
    - Observation: CompletableFuture works best when the number of tasks fits the number of available cores. If the tasks are too small or too many, the overhead will be more noticeable.

- **ForkJoinPool**
    - Bottleneck: Tasks not being split evenly and overhead from trying to balance work between threads.
    - Consequence: If some tasks are heavy and others are light, some threads stay busy longer while others finish early and wait, which wastes potential performance.
    - Observation: It's crucial to split work carefully. Too many small tasks create management overhead, too few big tasks lead to poor parallelism.
