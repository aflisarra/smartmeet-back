package tn.esprit.SmartMeet.Services;

import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import tn.esprit.SmartMeet.DAO.Entities.Comment;
import tn.esprit.SmartMeet.DAO.Entities.Post;
import tn.esprit.SmartMeet.DAO.Entities.Replay;
import tn.esprit.SmartMeet.DAO.Entities.User;
import tn.esprit.SmartMeet.DAO.Repositories.CommentRepository;
import tn.esprit.SmartMeet.DAO.Repositories.PostRepository;
import tn.esprit.SmartMeet.DAO.Repositories.ReplayRepository;
import tn.esprit.SmartMeet.DAO.Repositories.UserRepository;
import tn.esprit.SmartMeet.RestControllers.CommentController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final ReplayRepository replayRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final MongoTemplate mongoTemplate;

    // Ajouter un commentaire
    public Comment addComment(Comment comment) {
        return commentRepository.save(comment);
    }

    // Récupérer tous les commentaires
    public List<Comment> getAllComments() {
        return commentRepository.findAll();
    }

    // Supprimer un commentaire par ID
    /*public void deleteComment(String id) {
        commentRepository.deleteById(id);
    }*/




    // Méthode pour récupérer les commentaires d'un post donné
    public List<Comment> getCommentsByPostId(String postId) {
        if (postId == null || postId.isEmpty()) {
            return List.of();
        }
        return commentRepository.findByPostId(postId);  // plus de pagination
    }


    public Post addCommentToPost(String postId, String userId, Comment comment) {
        Optional<Post> optionalPost = postRepository.findById(postId);
        Optional<User> optionalUser = userRepository.findById(userId);

        if (optionalPost.isPresent() && optionalUser.isPresent()) {
            Post existingPost = optionalPost.get();
            User user = optionalUser.get();

            // Initialisation de la liste de commentaires si elle est vide
            if (existingPost.getComments() == null) {
                existingPost.setComments(new ArrayList<>());
            }

            // Associer le commentaire au post et à l'utilisateur
            comment.setPostId(postId);
            comment.setUser(user);  // Associe l'utilisateur au commentaire

            // Assigner l'ID utilisateur (si nécessaire dans ton cas)
            comment.setUserId(user.getId()); // Assigner l'userId explicitement

            // Ajouter la date de création au commentaire
            comment.setCreatedAt(new Date()); // Date actuelle

            // Sauvegarder le commentaire et l'ajouter à la liste des commentaires du post


            commentRepository.save(comment);

            // Ajouter le commentaire à la liste des commentaires du post
            existingPost.getComments().add(comment);

            // Sauvegarder le post mis à jour
            Post updatedPost = postRepository.save(existingPost);

            // Retourner le Post avec le commentaire ajouté
            return updatedPost;
        }

        // Retourner null si le post ou l'utilisateur n'est pas trouvé
        return null;
    }


    public Comment editComment(String commentId, String userId, String updatedText) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Commentaire introuvable"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("Vous n'avez pas l'autorisation de modifier ce commentaire");
        }

        comment.setText(updatedText); // Mise à jour du texte
        return commentRepository.save(comment); // Enregistrement du commentaire mis à jour
    }


    // 🗑 Supprimer un commentaire//
    public void deleteComment(String id) {
        if (!commentRepository.existsById(id)) {
            throw new RuntimeException("Comment not found");
        }
        commentRepository.deleteById(id);
    }

    // 🔍 Obtenir tous les commentaires d’un post
    public List<Comment> getCommentsByPost(String postId) {
        return commentRepository.findByPostId(postId);
    }


    public String timeAgo(Date createdAt) {
        if (createdAt == null) return "Date inconnue";

        Instant now = Instant.now();
        Instant postTime = createdAt.toInstant();
        Duration duration = Duration.between(postTime, now);

        long seconds = duration.getSeconds();
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (seconds < 60) return "À l'instant";
        if (minutes < 60) return "Il y a " + minutes + " min";
        if (hours < 24) return "Il y a " + hours + " h";
        return "Il y a " + days + " j";
    }


    ///////////////////////////////////////////////////////////////////////////////////////////


    public Comment addReplayToComment(String commentId, Replay replay) {
        System.out.println("Adding replay to comment with ID: " + commentId);
        Optional<Comment> commentOptional = commentRepository.findById(commentId);

        if (commentOptional.isPresent()) {
            Comment comment = commentOptional.get();
            replay.setComment(comment);
            Replay savedReplay = replayRepository.save(replay);
            comment.getReplays().add(savedReplay);
            System.out.println("Saving updated comment: " + comment);
            return commentRepository.save(comment);
        } else {
            System.out.println("Comment not found with ID: " + commentId);
        }
        return null; // Si le Comment n'existe pas
    }


    public List<Replay> getReplaysByCommentId(String commentId) {
        List<Replay> list = replayRepository.findByCommentId(commentId);
        System.out.println("Nombre de replays récupérés : " + list.size());
        return list;
    }

    /////////////////////////////////////////////////////////////////////////////////

    @Value("${openrouter.api.key}")
    private String apiKey;  // Ta clé OpenRouter, stockée dans application.properties

    // Cette méthode génère des commentaires (par exemple avec l'API OpenRouter)
    public String genererCommentaire(String contenuPost) throws IOException {
        String prompt = "Voici un post : \"" + contenuPost + "\". Propose un ou deux commentaires automatiques (comme 'je suis intéressée', 'félicitations', 'très touchant', etc.)";

        String jsonInput = """
            {
              "model": "openai/gpt-3.5-turbo",
              "messages": [
                {
                  "role": "user",
                  "content": "%s"
                }
              ]
            }
            """.formatted(prompt.replace("\"", "\\\"")); // échappe les guillemets dans le prompt

        URL url = new URL("https://openrouter.ai/api/v1/chat/completions"); // 🔥 endpoint OpenRouter
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer " + apiKey);
        connection.setRequestProperty("HTTP-Referer", "https://ton-site-ou-nom-de-projet.com"); // obligatoire avec OpenRouter
        connection.setDoOutput(true);

        // Envoyer la requête
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = jsonInput.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        int responseCode = connection.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            // Lire la réponse si succès
            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line.trim());
                }
            }
            return response.toString(); // Retourne la réponse brute de l'API OpenRouter

        } else {
            // Lire la réponse d'erreur si échec
            StringBuilder errorResponse = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    errorResponse.append(line.trim());
                }
            }
            return "Erreur API OpenRouter (" + responseCode + ") : " + errorResponse.toString();
        }
    }

    // Nouvelle méthode pour compter les réactions d'un post
    public long getCommentCountForPost(String postId) {
        return commentRepository.countByPostId(postId);
    }

}

