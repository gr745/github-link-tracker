package backend.academy.linktracker.scrapper.services;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.scheduler")
public class SchedulerProperties {
    private int batchSize = 250;

    private int parallelThreads = 4;

    private int interval = 60_000;
}
