package backend.academy.linktracker.bot.telegramservices;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NoticeProcessor {
    private final TelegramBot bot;

    public NoticeProcessor(TelegramBot bot) {
        this.bot = bot;
    }

    public void notifyUsers(LinkUpdate update) {
        String description = update.description();
        for (int i = 0; i < update.tgChatIds().size(); i++) {
            Long chatId = update.tgChatIds().get(i);
            if (chatId != null) {
                bot.execute(new SendMessage(chatId, description));
            }
        }
    }
}
