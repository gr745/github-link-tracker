package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.BotState;
import backend.academy.linktracker.bot.repo.CurrentLinkStorage;
import backend.academy.linktracker.bot.repo.StateMachine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StateMachineService {

    private final StateMachine stateStorage;
    private final CurrentLinkStorage linkStorage;

    public void setState(Long chatId, BotState state) {
        stateStorage.setState(chatId, state);
    }

    public BotState getState(Long id) {
        return stateStorage.getState(id);
    }

    public String getLink(Long id) {
        return linkStorage.getCurrentLink(id);
    }

    public void cancelCurrentData(Long id) {
        linkStorage.remove(id);
    }

    public void start(Long id) {
        stateStorage.start(id);
    }

    public void loadLink(Long id, String link) {
        linkStorage.saveOrUpdateCurrentLink(id, link);
        stateStorage.loadTags(id);
    }

    public void delete(Long id) {
        stateStorage.delete(id);
        linkStorage.remove(id);
    }
}
