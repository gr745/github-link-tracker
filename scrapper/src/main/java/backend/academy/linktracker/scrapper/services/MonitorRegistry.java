package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.api.stack.BaseEvent;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class MonitorRegistry {
    private final Map<UrlType, UpdateMonitor<? extends BaseEvent>> monitors;

    public MonitorRegistry(List<UpdateMonitor<? extends BaseEvent>> monitorList) {
        this.monitors = monitorList.stream().collect(Collectors.toMap(UpdateMonitor::getType, m -> m));
    }

    public UpdateMonitor<? extends BaseEvent> get(UrlType type) {
        return monitors.get(type);
    }
}
