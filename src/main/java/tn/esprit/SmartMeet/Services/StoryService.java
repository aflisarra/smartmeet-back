package tn.esprit.SmartMeet.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.aggregation.UnwindOperation;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.SmartMeet.DAO.Entities.Story;
import tn.esprit.SmartMeet.DAO.Entities.User;
import tn.esprit.SmartMeet.DAO.Repositories.StoryRepository;
import tn.esprit.SmartMeet.DAO.Repositories.UserRepository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class StoryService {
    @Autowired
    private StoryRepository storyRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CloudinaryService cloudinaryService;

    public Story createStory(MultipartFile file, String userId, String status, String cssClass) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        String imageUrl = cloudinaryService.uploadFile(file, "stories");

        Story story = new Story();
        story.setImageUrl(imageUrl);
        story.setStatus(status);
        story.setCssClass(cssClass);
        story.setCreatedAt(new Date());
        story.setUser(user);

        return storyRepository.save(story);
    }

    public List<Story> getAllStories() {
        return storyRepository.findAll();
    }



    @Autowired
    private MongoTemplate mongoTemplate;

    /*public List<Story> findAllWithUser() {
        LookupOperation lookup = Aggregation.lookup("users", "user", "_id", "user");
        UnwindOperation unwind = Aggregation.unwind("user");
        Aggregation aggregation = Aggregation.newAggregation(lookup, unwind);

        AggregationResults<Story> results = mongoTemplate.aggregate(
                aggregation, "story", Story.class
        );

        return results.getMappedResults();
    }*/


    public Optional<Story> getStoryById(String id) {
        return storyRepository.findById(id);
    }



    // Suppression d'une story par son id
    public void deleteStory(String id) {
        storyRepository.deleteById(id);
    }

    // Édition (mise à jour) d'une story
    public Story updateStory(String id, Story updatedStory) {
        return storyRepository.findById(id)
                .map(existingStory -> {
                    if (updatedStory.getImageUrl() != null) {
                        existingStory.setImageUrl(updatedStory.getImageUrl());
                    }
                    if (updatedStory.getStatus() != null) {
                        existingStory.setStatus(updatedStory.getStatus());
                    }
                    if (updatedStory.getClass() != null) {
                        existingStory.getCssClass(updatedStory.getClass());
                    }
                    // ... autres champs si besoin
                    return storyRepository.save(existingStory);
                })
                .orElseThrow(() -> new RuntimeException("Story non trouvée"));
    }


}
