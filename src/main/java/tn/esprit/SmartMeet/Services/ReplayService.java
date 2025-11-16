package tn.esprit.SmartMeet.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.SmartMeet.DAO.Entities.Comment;
import tn.esprit.SmartMeet.DAO.Entities.Replay;
import tn.esprit.SmartMeet.DAO.Entities.User;
import tn.esprit.SmartMeet.DAO.Repositories.CommentRepository;
import tn.esprit.SmartMeet.DAO.Repositories.ReplayRepository;
import tn.esprit.SmartMeet.DAO.Repositories.UserRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReplayService {

    @Autowired
    private ReplayRepository replayRepository;

    public List<Replay> getReplaysByCommentId(String commentId) {
        return replayRepository.findByCommentId(commentId);
    }



    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    // CREATE
    public Replay addReplay(String commentId, String userId, String text) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Replay replay = new Replay();
        replay.setText(text);
        replay.setComment(comment);
        replay.setUser(user);

        Replay savedReplay = replayRepository.save(replay);

        // 💡 Ajouter le replay dans la liste du commentaire
        if (comment.getReplays() == null) {
            comment.setReplays(new ArrayList<>());
        }
        comment.getReplays().add(savedReplay);

        commentRepository.save(comment); // Sauvegarder la mise à jour du commentaire

        return savedReplay;
    }




    // READ - Get all
    public List<Replay> getAllReplays() {
        return replayRepository.findAll();
    }


    public List<Map<String, Object>> getReplaysByCommentIdd(String commentId) {
        // Vérification de sécurité
        if(commentId == null || commentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment ID ne peut pas être vide");
        }

        return replayRepository.findByComment_Id(commentId)
                .stream()
                .map(this::convertToMap)
                .collect(Collectors.toList());
    }

    private Map<String, Object> convertToMap(Replay replay) {
        Map<String, Object> map = new LinkedHashMap<>(); // LinkedHashMap pour conserver l'ordre

        // Données de base
        map.put("id", replay.getId());
        map.put("text", replay.getText());


        // Gestion du commentaire
        if(replay.getComment() != null) {
            map.put("commentId", replay.getComment().getId());
        } else {
            map.put("commentId", null); // Sécurité si relation nullable
        }

        // Gestion de l'utilisateur
        User user = replay.getUser();
        if(user != null) {
            map.put("userId", user.getId());
            map.put("firstName", user.getFirstName());
            map.put("lastName", user.getLastName());
        } else {
            map.put("userId", null);
            map.put("firstName", "Inconnu");
            map.put("lastName", "Inconnu");
        }

        return map;
    }





    // READ - Get by ID
    public Replay getReplayById(String id) {
        return replayRepository.findById(id).orElse(null);
    }

    // UPDATE
    public Replay updateReplayOnlyText(String replayId, String newText) {
        Replay replay = replayRepository.findById(replayId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Replay non trouvé"));

        replay.setText(newText);
        return replayRepository.save(replay);
    }

    // DELETE
    public void deleteReplayOnlyId(String replayId) {
        Replay replay = replayRepository.findById(replayId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Replay not found"));

        replayRepository.delete(replay);
    }

}
