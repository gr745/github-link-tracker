package backend.academy.linktracker.bot.telegramservices;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelegramUpdateService implements UpdatesListener {

    private final TelegramBot bot;
    private final MessageProcessor processor;

    @PostConstruct
    public void listen() {
        bot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            processor.process(update);
        }
        return CONFIRMED_UPDATES_ALL;
    }
}
