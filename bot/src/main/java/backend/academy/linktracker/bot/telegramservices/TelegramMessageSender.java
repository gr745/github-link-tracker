package backend.academy.linktracker.bot.telegramservices;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TelegramMessageSender {
    private final TelegramBot bot;
    private final ScheduledExecutorService scheduler;

    public TelegramMessageSender(TelegramBot bot) {
        this.bot = bot;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public void sendMessage(Long chatId, String text) {
        try {
            bot.execute(new SendMessage(chatId, text));
            log.debug("Сообщение отправлено в чат {}", chatId);
        } catch (Exception e) {

            log.error("Ошибка при отправке сообщения в чат {}", chatId, e);
        }
    }

    public void sendMessagesWithDelay(Long chatId, List<String> messages, long delayMs) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        log.debug("Начата отправка {} сообщений в чат {} с задержкой {} мс", messages.size(), chatId, delayMs);

        for (int i = 0; i < messages.size(); i++) {
            final String message = messages.get(i);
            final long delay = i * delayMs;

            int finalI = i;
            scheduler.schedule(
                    () -> {
                        try {
                            bot.execute(new SendMessage(chatId, message));
                            log.debug("Отправлено сообщение {}/{} в чат {}", finalI + 1, messages.size(), chatId);
                        } catch (Exception e) {

                            log.error(
                                    "Ошибка при отправке сообщения {}/{} в чат {}",
                                    finalI + 1,
                                    messages.size(),
                                    chatId,
                                    e);
                        }
                    },
                    delay,
                    TimeUnit.MILLISECONDS);
        }
    }
}
