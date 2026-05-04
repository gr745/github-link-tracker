package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.services.ChatIdService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tg-chat")
public class ChatIdController {

    private final ChatIdService service;

    @PostMapping("/{id}")
    public ResponseEntity<Void> postChat(@PathVariable("id") @NotNull Long id) {
        service.addChat(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChat(@PathVariable("id") @NotNull Long id) {
        service.deleteChat(id);
        return ResponseEntity.ok().build();
    }
}
