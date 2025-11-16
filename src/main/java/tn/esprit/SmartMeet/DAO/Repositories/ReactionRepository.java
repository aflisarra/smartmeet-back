package tn.esprit.SmartMeet.DAO.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import tn.esprit.SmartMeet.DAO.Entities.Post;
import tn.esprit.SmartMeet.DAO.Entities.Reaction;
import tn.esprit.SmartMeet.DAO.Entities.User;

import java.util.Optional;

public interface ReactionRepository extends MongoRepository<Reaction, String> {
    Optional<Reaction> findByUserAndPost(User user, Post post);

    long countByPostId(String postId);
    /*Optional<Reaction> findByUserAndPost(User user, Post post);
    Long countByPostId(String postId);
    // Compter les réactions liées à un Post donné
    @Query("{'post.$id': ?0}")
    long countReactionsByPostId(String postId);*/


}
