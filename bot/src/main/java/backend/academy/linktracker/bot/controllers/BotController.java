package backend.academy.linktracker.bot.controllers;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.telegramservices.NoticeProcessor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BotController {
    private final NoticeProcessor noticeProcessor;

    public BotController(NoticeProcessor noticeProcessor) {
        this.noticeProcessor = noticeProcessor;
    }

    @PostMapping("/updates")
    public ResponseEntity<Void> postUpdate(@Valid @RequestBody LinkUpdate update) {
        noticeProcessor.notifyUsers(update);
        return ResponseEntity.ok().build();
    }
}
