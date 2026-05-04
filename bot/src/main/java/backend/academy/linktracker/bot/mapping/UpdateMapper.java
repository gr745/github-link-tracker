package backend.academy.linktracker.bot.mapping;

import backend.academy.linktracker.bot.dto.IncomingMessage;
import com.pengrad.telegrambot.model.Update;
import org.springframework.stereotype.Component;

@Component
public class UpdateMapper {
    public IncomingMessage from(Update update) {
        var message = update.message();
        return new IncomingMessage(message.chat().id(), message.text());
    }
}
