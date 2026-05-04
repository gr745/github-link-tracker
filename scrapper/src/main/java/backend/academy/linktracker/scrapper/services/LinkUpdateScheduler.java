package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.repo.Repository;
import backend.academy.linktracker.scrapper.repo.general_entities.Link;
import backend.academy.linktracker.scrapper.repo.general_entities.Subscription;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LinkUpdateScheduler {
    private final Repository repository;
    private final SubProcessor worker;
    private final SchedulerProperties properties;
    private final FailHandler failHandler;
    private final MessageSender sender;
    private ExecutorService executorService;

    @PostConstruct
    public void init() {
        this.executorService = Executors.newFixedThreadPool(properties.getParallelThreads());
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }

    @Scheduled(fixedDelayString = "#{schedulerProperties.interval}")
    public void runUpdateCycle() {

        List<Link> linkBatch = repository.getLinkBatch(properties.getBatchSize());
        if (linkBatch.isEmpty()) return;

        List<Subscription> subBatch = repository.getSubscriptionsBatch(linkBatch);

        Map<Long, Link> linkMap = linkBatch.stream().collect(Collectors.toMap(Link::id, Function.identity()));

        Map<Link, List<Subscription>> subsByLink =
                subBatch.stream().collect(Collectors.groupingBy(sub -> linkMap.get(sub.getLinkId())));

        List<CompletableFuture<Void>> futures = linkBatch.stream()
                .map(link -> {
                    List<Subscription> subs = subsByLink.getOrDefault(link, Collections.emptyList());
                    return CompletableFuture.runAsync(() -> worker.processChunk(link, subs), executorService);
                })
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        sender.sendFailReport(failHandler.getAndClear());
    }
}
