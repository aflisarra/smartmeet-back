package tn.esprit.SmartMeet.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.SmartMeet.DAO.Entities.ReReplay;
import tn.esprit.SmartMeet.DAO.Entities.Replay;
import tn.esprit.SmartMeet.DAO.Entities.User;
import tn.esprit.SmartMeet.DAO.Repositories.ReReplayRepository;
import tn.esprit.SmartMeet.DAO.Repositories.ReplayRepository;
import tn.esprit.SmartMeet.DAO.Repositories.UserRepository;
import org.bson.types.ObjectId;

import java.util.List;

@Service
public class ReReplayService {

    @Autowired
    private ReReplayRepository reReplayRepository;

    @Autowired
    private ReplayRepository replayRepository;

    @Autowired
    private UserRepository userRepository;

    public ReReplay addReReplay(String userId, String replayId, String text) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Replay replay = replayRepository.findById(replayId)
                .orElseThrow(() -> new RuntimeException("Replay not found"));

        ReReplay reReplay = new ReReplay();
        reReplay.setText(text);
        reReplay.setUser(user);
        reReplay.setParentReplay(replay);

        return reReplayRepository.save(reReplay);
    }

    public ReReplay updateReReplay(String id, String newText) {
        ReReplay existing = reReplayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ReReplay not found"));

        existing.setText(newText);
        return reReplayRepository.save(existing);
    }


    public List<ReReplay> getByReplayId(String replayId) {
        Replay replay = replayRepository.findById(replayId)
                .orElseThrow(() -> new RuntimeException("Replay not found"));
        return reReplayRepository.findByParentReplay(replay);
    }

    public void deleteReReplay(String id) {
        reReplayRepository.deleteById(id);
    }
}
