package tn.esprit.SmartMeet.DAO.Repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.SmartMeet.DAO.Entities.Comment;
import tn.esprit.SmartMeet.DAO.Entities.Post;

import java.util.List;

public interface CommentRepository  extends MongoRepository<Comment, String> {
    List<Comment> findByPostId(String id);

    List<Comment> findByPost(Post post);

    Long countByPostId(String postId);

    List<Comment> findByPostId(String postId, Pageable pageable);
}

