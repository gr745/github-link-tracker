package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.repo.Repository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatIdService {
    private final Repository repository;

    public void addChat(Long id) {
        repository.registerChat(id);
    }

    public void deleteChat(Long id) {
        repository.deleteChat(id);
    }
}
