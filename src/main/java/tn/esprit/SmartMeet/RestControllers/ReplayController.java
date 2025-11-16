package tn.esprit.SmartMeet.RestControllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestOperations;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.SmartMeet.DAO.Entities.Replay;
import tn.esprit.SmartMeet.DAO.Repositories.ReplayRepository;
import tn.esprit.SmartMeet.Services.ReplayService;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/replay")
@CrossOrigin(origins = "*")
public class ReplayController {

    @Autowired
    private ReplayService replayService;

@Autowired
private ReplayRepository replayRepository;


    // CREATE
    @PostMapping("/add/{userId}/{commentId}")
    public ResponseEntity<Replay> addReplay(
            @PathVariable String userId,
            @PathVariable String commentId,
            @RequestParam("text") String text) {

        try {
            Replay replay = replayService.addReplay(commentId, userId, text);
            return ResponseEntity.ok(replay);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }




    // READ - Get all
    /*@GetMapping("/alll")
    public List<Replay> getAllReplaysd() {
        return replayService.getAllReplays();
    }*/

    /*@GetMapping("/byComment")
    public List<Map<String, Object>> getReplaysByUserAndComment(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String commentId
    ) {
        return replayService.getReplaysByUserAndComment(userId, commentId);
    }*/

    @GetMapping("/filter")
    public ResponseEntity<?> getReplaysByCommentIdd(@RequestParam String commentId) {
        try {
            // Validation supplémentaire
            if(commentId == null || commentId.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Comment ID est requis");
            }

            List<Map<String, Object>> replays = replayService.getReplaysByCommentIdd(commentId);

            // Gestion du cas vide
            if(replays.isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }

            return ResponseEntity.ok(replays);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération : " + e.getMessage());
        }
    }


    // READ - Get by ID
    @GetMapping("/{id}")
    public Replay getReplayById(@PathVariable String id) {
        return replayService.getReplayById(id);
    }

    // UPDATE
    @PutMapping("update/{id}")
    public ResponseEntity<Replay> updateReplay(
            @PathVariable String id,
            @RequestBody String newText) {
        try {
            Replay updatedReplay = replayService.updateReplayOnlyText(id, newText);
            return ResponseEntity.ok(updatedReplay);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        }
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<Map<String, String>> deleteReplay(@PathVariable String id) {
        try {
            replayService.deleteReplayOnlyId(id);
            return ResponseEntity.ok(Map.of("message", "Replay deleted successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        }
    }

    @Value("${gemini.api.key}")
    private String apiKey;

    private final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-pro-002:generateContent?key=";

    @PostMapping("/translateReplay/{replayId}")
    public ResponseEntity<String> translateReplay(@PathVariable String replayId) throws Exception {
        Optional<Replay> replayOptional = replayRepository.findById(replayId);
        if (!replayOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Replay not found");
        }

        Replay replay = replayOptional.get();
        String textToTranslate = replay.getText();  // Ici on prend le champ text

        String body = "{ \"contents\": [{ \"parts\": [{ \"text\": \"Traduis ce texte en anglais s'il est en français, ou en français s'il est en anglais : "
                + textToTranslate + "\" }] }] }";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

        // 🧠 Appel à l'API Gemini
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.postForEntity(API_URL + apiKey, requestEntity, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur Gemini");
        }

        String translatedText = extractTranslationFromResponse(response.getBody());

        replay.setTranslatedText(translatedText);  // Champ traduit dans Replay
        replayRepository.save(replay);

        return ResponseEntity.ok(translatedText);
    }

    private String extractTranslationFromResponse(String json) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);
        return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
    }


}
