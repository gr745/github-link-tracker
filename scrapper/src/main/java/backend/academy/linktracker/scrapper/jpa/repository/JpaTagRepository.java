package backend.academy.linktracker.scrapper.jpa.repository;

import backend.academy.linktracker.scrapper.jpa.entities.TagEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class JpaTagRepository {
    @PersistenceContext
    private EntityManager entityManager;

    public List<TagEntity> getOrCreateTags(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return List.of();
        }

        List<TagEntity> existingTags = entityManager
                .createQuery("SELECT t FROM TagEntity t WHERE t.name IN :names", TagEntity.class)
                .setParameter("names", tagNames)
                .getResultList();

        Set<String> existingNames =
                existingTags.stream().map(TagEntity::getName).collect(Collectors.toSet());

        List<TagEntity> newTags = tagNames.stream()
                .filter(name -> !existingNames.contains(name))
                .map(name -> {
                    TagEntity newTag = new TagEntity();
                    newTag.setName(name);
                    entityManager.persist(newTag);
                    return newTag;
                })
                .toList();

        List<TagEntity> allTags = new ArrayList<>(existingTags);
        allTags.addAll(newTags);

        return allTags;
    }
}
