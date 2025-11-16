package tn.esprit.SmartMeet.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.SmartMeet.DAO.Entities.Post;
import tn.esprit.SmartMeet.DAO.Entities.Reaction;
import tn.esprit.SmartMeet.DAO.Entities.ReactionType;
import tn.esprit.SmartMeet.DAO.Entities.User;
import tn.esprit.SmartMeet.DAO.Repositories.ReactionRepository;

import java.util.Optional;

@Service
public class ReactionService {

    @Autowired
    private ReactionRepository reactionRepository;

    public Reaction reactToPost(User user, Post post, ReactionType reactionType) {
        Optional<Reaction> existingReaction = reactionRepository.findByUserAndPost(user, post);

        if (existingReaction.isPresent()) {
            Reaction reaction = existingReaction.get();
            reaction.setReactionType(reactionType); // Mise à jour si déjà réagi
            return reactionRepository.save(reaction);
        } else {
            Reaction newReaction = new Reaction(user, post, reactionType);
            return reactionRepository.save(newReaction);
        }
    }

    public void removeReaction(User user, Post post) {
        Optional<Reaction> existingReaction = reactionRepository.findByUserAndPost(user, post);
        existingReaction.ifPresent(reactionRepository::delete);
    }

    // Nouvelle méthode pour compter les réactions d'un post
    public long getReactionCountForPost(String postId) {
        return reactionRepository.countByPostId(postId);

    }
}

