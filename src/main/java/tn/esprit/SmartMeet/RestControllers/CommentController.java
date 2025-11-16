package tn.esprit.SmartMeet.RestControllers;



import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import tn.esprit.SmartMeet.DAO.Entities.Comment;
import tn.esprit.SmartMeet.DAO.Entities.Post;
import tn.esprit.SmartMeet.DAO.Entities.User;
import tn.esprit.SmartMeet.DAO.Repositories.CommentRepository;
import tn.esprit.SmartMeet.DAO.Repositories.PostRepository;
import tn.esprit.SmartMeet.DAO.Repositories.ReplayRepository;
import tn.esprit.SmartMeet.DAO.Repositories.UserRepository;
import tn.esprit.SmartMeet.Services.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
@Configuration
@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
@RequestMapping("/comments")
public class CommentController {
    @Autowired
    private CommentService commentService;

    private final BadWordsService badWordsService;



    @Autowired
    private ReplayService replayService;
    @Autowired
    private PostService postService;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final ReplayRepository replayRepository;

    // Récupérer tous les commentaires
    @GetMapping("/all")
    public List<Comment> getAllComments() {
        return commentService.getAllComments();
    }

    //@Bean
    //public RestTemplate restTemplate() {
        //return new RestTemplate();
    //}

    //@Autowired
    //private RestTemplate restTemplate;



    @PostMapping("/comment")
    public ResponseEntity<Comment> addComment(@RequestBody Comment comment) {
        Comment savedComment = commentService.addComment(comment);
        return ResponseEntity.ok(savedComment);
    }

    @PostMapping("/createComment/{postId}/{userId}")
    public ResponseEntity<Post> addComment(
            @PathVariable String postId,
            @PathVariable String userId,
            @RequestParam String text) {  // Uniquement le texte en paramètre

        try {
            System.out.println("🔹 Création commentaire - Post: " + postId + ", User: " + userId);
            System.out.println("🔹 Texte du commentaire: " + text);

            // Validation basique
            if (text == null || text.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(null);
            }

            // Vérification des mots violents
            boolean isOffensive = badWordsService.containsBadWord(text, "fr");  // Si texte en français
            if (isOffensive) {
                // Affichage de l'avertissement que le texte contient un mot offensant, mais ne bloque pas l'ajout
                System.out.println("⚠️ Mot offensant détecté dans le commentaire : " + text);
            }

            // Récupération des entités
            Post post = postRepository.findById(postId)
                    .orElseThrow(() -> new RuntimeException("Post introuvable"));
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            // Création et sauvegarde du commentaire
            Comment comment = new Comment();
            comment.setText(text);
            comment.setUser(user);
            comment.setPost(post);
            comment.setPostId(postId);
            comment.setCreatedAt(new Date());

            Comment savedComment = commentRepository.save(comment);

            // Mise à jour du post
            if (post.getComments() == null) {
                post.setComments(new ArrayList<>());
            }
            post.getComments().add(savedComment);

            Post updatedPost = postRepository.save(post);

            System.out.println("✅ Commentaire ajouté avec succès: " + savedComment.getText());

            return ResponseEntity.status(HttpStatus.CREATED).body(updatedPost);

        } catch (RuntimeException e) {
            System.err.println("Erreur de ressource: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            System.err.println("Erreur serveur: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private  RestTemplate restTemplate;  // injection correcte via final

    @Autowired
    private final EmotionService emotionService;


    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @GetMapping("/byPost/{postId}")
    public ResponseEntity<List<Map<String, Object>>> getCommentsByPostId(
            @PathVariable String postId
    ) {
        if (postId == null || postId.isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }

        List<Comment> comments = commentService.getCommentsByPostId(postId);
        comments = filterRecentComments(comments);

        if (comments.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        Post post = postService.getPostById(postId);
        String postContent = (post != null) ? post.getContent() : "";

        List<Map<String, Object>> response = comments.stream().map(comment -> {
            Map<String, Object> commentData = new HashMap<>();
            commentData.put("id", comment.getId());
            commentData.put("text", comment.getText());

            Date createdAtComment = comment.getCreatedAt();
            String timeAgo = commentService.timeAgo(createdAtComment);
            commentData.put("createdAt", createdAtComment);
            commentData.put("timeAgo", timeAgo);

            User user = comment.getUser();
            if (user != null) {
                commentData.put("userFirstName", user.getFirstName());
                commentData.put("userLastName", user.getLastName());
                commentData.put("userId", comment.getUserId());
            } else {
                commentData.put("userFirstName", "Inconnu");
                commentData.put("userLastName", "Inconnu");
                commentData.put("userId", "");
            }

            boolean containsBadWordsFr = badWordsService.containsBadWord(comment.getText(), "fr");
            boolean containsBadWordsEn = badWordsService.containsBadWord(comment.getText(), "en");

            commentData.put("containsBadWordsFr", containsBadWordsFr);
            commentData.put("containsBadWordsEn", containsBadWordsEn);

            String emotion = emotionService.detectEmotion(comment.getText());
            commentData.put("emotion", emotion);

            return commentData;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }










    //private RestTemplate restTemplate; // Injecter RestTemplate ici



    // Échapper les guillemets pour JSON
    private String escapeJson(String text) {
        return text.replace("\"", "\\\"");
    }


    // Méthode pour filtrer les commentaires nouveaux et récents
    public List<Comment> filterRecentComments(List<Comment> comments) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneDayAgo = now.minusDays(1); // commentaires des dernières 24h

        return comments.stream()
                .filter(comment -> {
                    Date createdAt = comment.getCreatedAt();
                    if (createdAt == null) return false;
                    LocalDateTime createdAtLocal = createdAt.toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();
                    return createdAtLocal.isAfter(oneDayAgo);
                })
                .collect(Collectors.toList());
    }


    // 🧨 Supprimer un commentaire
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable String id) {
        try {
            commentService.deleteComment(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }


    @PutMapping("/edit/{commentId}/{userId}")
    public ResponseEntity<Comment> editComment(
            @PathVariable String commentId,
            @PathVariable String userId,
            @RequestBody String text) { // Pas de DTO, directement String text
        try {
            Comment comment = commentService.editComment(commentId, userId, text); // Utilisation directe de 'text'
            return ResponseEntity.ok(comment);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(null);
        }
    }



    @GetMapping("/generate/{postId}")
    public ResponseEntity<List<String>> generateComments(@PathVariable String postId) {
        try {
            Post post = postService.findPostById(postId);  // Récupérer le post par son ID
            if (post == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonList("Post non trouvé"));
            }

            // Générer des commentaires basés sur le contenu du post
            String generatedComments = commentService.genererCommentaire(post.getContent());

            // Extraire les commentaires depuis la réponse
            List<String> commentsList = Arrays.stream(generatedComments.split("\n"))
                    .filter(line -> !line.trim().isEmpty())  // Enlever les lignes vides
                    .collect(Collectors.toList());

            return ResponseEntity.ok(commentsList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonList("Erreur : " + e.getMessage()));
        }
    }

    @GetMapping("/countComment")
    public long getReactionCount(@RequestParam String postId) {
        return commentService.getCommentCountForPost(postId);
    }



    @Value("${gemini.api.key}")
    private String apiKey; // Clé injectée depuis application.properties

    private final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-pro-002:generateContent?key=";

    @PostMapping("/translateComment/{id}")
    public String translateComment(@PathVariable String id) {
        try {
            Comment comment = commentRepository.findById(id).orElse(null);
            if (comment == null) {
                return "Commentaire introuvable pour l'ID : " + id;
            }

            String originalText = comment.getText();

            // RestTemplate avec timeout
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(30000); // 30 sec
            factory.setReadTimeout(30000);    // 30 sec
            RestTemplate restTemplate = new RestTemplate(factory);

            String apiUrl = API_URL + apiKey;  // concatène la clé API

            // Construire le JSON demandé par Gemini
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Gemini attend {"contents":[{"parts":[{"text":"your input text"}]}]}
            Map<String, Object> textMap = Map.of("text", originalText);
            Map<String, Object> partMap = Map.of("parts", List.of(textMap));
            Map<String, Object> contentMap = Map.of("contents", List.of(partMap));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(contentMap, headers);

            ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && responseBody.containsKey("candidates")) {
                    List<Map<String, Object>> candidates = (List<Map<String, Object>>) responseBody.get("candidates");
                    if (!candidates.isEmpty()) {
                        Map<String, Object> firstCandidate = candidates.get(0);
                        Map<String, Object> content = (Map<String, Object>) firstCandidate.get("content");
                        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                        if (!parts.isEmpty()) {
                            String translatedText = (String) parts.get(0).get("text");

                            // Mise à jour du commentaire
                            comment.setText(translatedText);
                            commentRepository.save(comment);

                            return "Commentaire traduit avec succès : " + translatedText;
                        }
                    }
                }
                return "Aucune traduction retournée par Gemini.";
            } else {
                return "Erreur de traduction (HTTP) : " + response.getStatusCode();
            }

        } catch (Exception e) {
            return "Erreur inattendue : " + e.getMessage();
        }
    }



    private String extractTranslationFromResponse(String json) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);
        return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
    }

}
