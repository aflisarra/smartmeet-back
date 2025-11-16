package tn.esprit.SmartMeet.DAO.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.SmartMeet.DAO.Entities.Comment;
import tn.esprit.SmartMeet.DAO.Entities.Replay;

import java.util.List;

@Repository
public interface ReplayRepository extends MongoRepository<Replay, String> {
    List<Replay> findByCommentId(String commentId); // Trouver les réponses d’un commentaire
    List<Replay> findByComment_Id(String commentId);

    List<Replay> findByComment(Comment comment);
}
