package tn.esprit.SmartMeet.DAO.Repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.SmartMeet.DAO.Entities.ReReplay;
import tn.esprit.SmartMeet.DAO.Entities.Replay;

import java.util.List;

public interface ReReplayRepository extends MongoRepository<ReReplay, String> {
    List<ReReplay> findByParentReplay_Id(ObjectId parentReplayId);

    List<ReReplay> findByParentReplay(Replay replay);

}