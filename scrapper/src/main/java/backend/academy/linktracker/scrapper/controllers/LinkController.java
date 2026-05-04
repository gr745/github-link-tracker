package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.services.GlobalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
public class LinkController {

    private final GlobalService service;

    public LinkController(GlobalService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ListLinksResponse> getAllLinksByTag(
            @RequestHeader("Tg-Chat-Id") @NotNull Long chatId,
            @RequestParam(value = "Tag", required = false) String tag,
            @RequestParam(value = "offset", required = false, defaultValue = "0") int offset,
            @RequestParam(value = "limit", required = false, defaultValue = "10") int limit) {

        if (offset < 0) {
            offset = 0;
        }
        if (limit <= 0 || limit > 100) {
            limit = 10;
        }

        ListLinksResponse list = service.getLinksPaginated(chatId, tag, offset, limit);
        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<LinkResponse> addLink(
            @RequestHeader("Tg-Chat-Id") @NotNull Long chatId, @RequestBody @NotNull @NotNull AddLinkRequest request) {
        LinkResponse response = service.addLink(chatId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    public ResponseEntity<LinkResponse> deleteLink(
            @RequestHeader("Tg-Chat-Id") @NotNull Long chatId, @RequestBody @NotNull @Valid RemoveLinkRequest request) {
        LinkResponse response = service.deleteLink(chatId, request);
        return ResponseEntity.ok(response);
    }
}
