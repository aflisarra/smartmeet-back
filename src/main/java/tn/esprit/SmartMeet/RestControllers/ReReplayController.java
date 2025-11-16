package tn.esprit.SmartMeet.RestControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.SmartMeet.DAO.Entities.ReReplay;
import tn.esprit.SmartMeet.Services.ReReplayService;

import java.util.List;

@RestController
@RequestMapping("/re-replay")
@CrossOrigin(origins = "4200")
public class ReReplayController {

    @Autowired
    private ReReplayService reReplayService;

    @PostMapping("/add/{userId}/{replayId}")
    public ResponseEntity<ReReplay> addReReplay(
            @PathVariable String userId,
            @PathVariable String replayId,
            @RequestParam String text) {

        ReReplay reReplay = reReplayService.addReReplay(userId, replayId, text);
        return ResponseEntity.ok(reReplay);
    }

    @GetMapping("/byReplay/{replayId}")
    public List<ReReplay> getByReplay(@PathVariable String replayId) {
        return reReplayService.getByReplayId(replayId);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable String id) {
        reReplayService.deleteReReplay(id);
        return ResponseEntity.ok("Deleted successfully");
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ReReplay> updateReReplay(
            @PathVariable String id,
            @RequestParam String text) {

        ReReplay updated = reReplayService.updateReReplay(id, text);
        return ResponseEntity.ok(updated);
    }

}
