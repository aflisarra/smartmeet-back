package tn.esprit.SmartMeet.RestControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.SmartMeet.DAO.Entities.Post;
import tn.esprit.SmartMeet.DAO.Entities.Reaction;
import tn.esprit.SmartMeet.DAO.Entities.ReactionType;
import tn.esprit.SmartMeet.DAO.Entities.User;
import tn.esprit.SmartMeet.DAO.Repositories.PostRepository;
import tn.esprit.SmartMeet.DAO.Repositories.ReactionRepository;
import tn.esprit.SmartMeet.DAO.Repositories.UserRepository;
import tn.esprit.SmartMeet.Services.ReactionService;

@RestController
@RequestMapping("/api/reactions")
public class ReactionController {

    @Autowired
    private ReactionRepository reactionRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReactionService reactionService;

    @PostMapping("/react")
    public ResponseEntity<?> addReaction(
            @RequestParam String userId,
            @RequestParam String postId,
            @RequestParam ReactionType reactionType // CHANGEMENT ICI
    ) {
        try {
            // Vérifier si le post existe
            Post post = postRepository.findById(postId)
                    .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));

            // Vérifier si l'utilisateur existe
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

            // Ici, plus besoin de valider manuellement le type, Spring le fait tout seul
            Reaction reaction = new Reaction();
            reaction.setPost(post);
            reaction.setUser(user);
            reaction.setReactionType(reactionType);
            reactionRepository.save(reaction);

            return ResponseEntity.ok("Reaction added successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error adding reaction: " + e.getMessage());
        }
    }

    @DeleteMapping("/remove")
    public void removeReaction(
            @RequestParam String userId,
            @RequestParam String postId) {

        User user = new User();
        user.setId(userId);
        Post post = new Post();
        post.setId(postId);

        reactionService.removeReaction(user, post);
    }

    @GetMapping("/count")
    public long getReactionCount(@RequestParam String postId) {
        return reactionService.getReactionCountForPost(postId);

    }
}