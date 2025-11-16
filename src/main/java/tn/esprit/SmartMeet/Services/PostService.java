package tn.esprit.SmartMeet.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.SmartMeet.DAO.Entities.*;
import tn.esprit.SmartMeet.DAO.Repositories.*;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostService {

    /*@Autowired
    private PostRepository postRepository;*/

    /*@Autowired
    private CommentRepository commentRepository;

    private final PostRepository postRepository;*/
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ReplayRepository replayRepository;

    @Autowired
    private UserRepository userRepository;



    @Autowired
    private FileService fileService;

    public PostService(PostRepository postRepository, UserRepository userRepository ) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;

    }

    @Autowired
    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;


    }

    // Ajouter un post
    public Post addPost(Post newPost) {
        return postRepository.save(newPost);
    }

    // Récupérer tous les posts
    /*public List<Post> getAllPosts() {
        return postRepository.findAll();
    }*/

    /*public List<Post> getAllPosts() {
        return postRepository.findAll();
    }*/

    /*public List<Post> getAllPosts() {
        List<Post> posts = postRepository.findAll();
        for (Post post : posts) {
            List<Comment> comments = commentRepository.findByPostId(post.getId());
            post.setCommentList(comments);
        }
        return posts;
    }*/

    /*
    public List<Post> getAllPosts() {
     /*List<Post> posts = postRepository.findAll();
        System.out.println("Posts trouvés dans la base de données : " + posts);
        for (Post post : posts) {
            List<Comment> comments = commentRepository.findByPostId(post.getId());
            System.out.println("Commentaires pour le post " + post.getId() + " : " + comments);
            post.setCommentList(comments);
        }
        return posts;
    }*/

    // Supprimer un post par ID
    //public void deletePost(String id) {
    // postRepository.deleteById(id);
    //}

    // Ajouter un commentaire à un post
    /*public Post addCommentToPost(String postId, Comment comment) {
        Optional<Post> optionalPost = postRepository.findById(postId);
        if (optionalPost.isPresent()) {
            Post existingPost = optionalPost.get();
            commentRepository.save(comment);
            existingPost.getCommentList().add(comment);
            return postRepository.save(existingPost);
        }
        return null;
    }*/


   /* public Post addCommentToPost(String postId, String userId, Comment comment) {
        Optional<Post> optionalPost = postRepository.findById(postId);
        Optional<User> optionalUser = userRepository.findById(userId);

        if (optionalPost.isPresent() && optionalUser.isPresent()) {
            Post existingPost = optionalPost.get();
            User user = optionalUser.get();

            if (existingPost.getComments() == null) {
                existingPost.setComments(new ArrayList<>());
            }

            // Associe le commentaire au post et à l'utilisateur
            comment.setPostId(postId);
            comment.setUser(user);
            commentRepository.save(comment);

            existingPost.getComments().add(comment);
            return postRepository.save(existingPost);
        }
        return null; // Peut être remplacé par une exception
    }*/



    // Récupérer tous les commentaires d'un post
    /*public List<Map<String, Object>> getCommentsByPostId(String postId) {
        List<Comment> comments = commentRepository.findByPostId(postId);
        List<Map<String, Object>> response = new ArrayList<>();

        for (Comment comment : comments) {
            Map<String, Object> commentData = new HashMap<>();
            commentData.put("commentId", comment.getId());
            commentData.put("text", comment.getText());
            commentData.put("postId", comment.getPostId());

            // Vérifie si l'utilisateur existe
            if (comment.getUser() != null) {
                commentData.put("userFirstName", comment.getUser().getFirstName());
                commentData.put("userLastName", comment.getUser().getLastName());
            } else {
                commentData.put("userFirstName", "Inconnu");
                commentData.put("userLastName", "Inconnu");
            }

            response.add(commentData);
        }

        return response;
    }*/



    // Récupérer tous les commentaires d'un post


    public Post updatePost(String id, Post updatedPost) {
        return postRepository.findById(id).map(post -> {
            post.setContent(updatedPost.getContent());
            return postRepository.save(post);
        }).orElseThrow(() -> new RuntimeException("Post non trouvé avec l'ID : " + id));
    }


    /*public List<Map<String, Object>> getPostsWithUserDetails() {
        List<Post> posts = postRepository.findAll();

        return posts.stream().map(post -> {
            Map<String, Object> response = new HashMap<>();
            response.put("id", post.getId());
            response.put("content", post.getContent());

            // Récupérer l'utilisateur et ne sélectionner que le prénom et le nom
            User user = post.getUser();
            if (user != null) {
                response.put("firstName", user.getFirstName());
                response.put("lastName", user.getLastName());
            } else {
                response.put("firstName", "Inconnu");
                response.put("lastName", "Inconnu");
            }

            return response;
        }).collect(Collectors.toList());
    }*/





    public Post addPostID(String userId, Post newPost) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        newPost.setUser(user); // Associer l'utilisateur au post

        return postRepository.save(newPost);
    }


    // Fonction pour calculer le temps écoulé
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

    // Fonction pour récupérer les posts avec les détails utilisateur et le temps écoulé
    /*public List<Map<String, Object>> getPostsWithUserDetails() {
        List<Post> posts = postRepository.findAll();
        return posts.stream().map(post -> {
            Map<String, Object> response = new HashMap<>();
            response.put("id", post.getId());
            response.put("content", post.getContent());
            response.put("createdAt", post.getCreatedAt());
            response.put("timeAgo", timeAgo(post.getCreatedAt()));
            response.put("feeling", post.getFeeling()); // Ajout du sentiment

            User user = post.getUser();
            if (user != null) {
                response.put("userId", user.getId());
                response.put("firstName", user.getFirstName());
                response.put("lastName", user.getLastName());
            } else {
                response.put("userId", null);
                response.put("firstName", "Inconnu");
                response.put("lastName", "Inconnu");
            }
            return response;
        }).collect(Collectors.toList());
    }*/

    public List<Map<String, Object>> getPostsWithUserDetails() {
        List<Post> posts = postRepository.findAll();
        return posts.stream().map(post -> {
            Map<String, Object> response = new HashMap<>();
            response.put("id", post.getId());
            response.put("content", post.getContent());
            response.put("createdAt", post.getCreatedAt());
            response.put("timeAgo", timeAgo(post.getCreatedAt()));
            response.put("feeling", post.getFeeling());

            User user = post.getUser();
            if (user != null) {
                response.put("userId", user.getId());
                response.put("firstName", user.getFirstName());
                response.put("lastName", user.getLastName());
            } else {
                response.put("userId", null);
                response.put("firstName", "Inconnu");
                response.put("lastName", "Inconnu");
            }

            if (post.getFiles() != null && !post.getFiles().isEmpty()) {
                List<Map<String, Object>> fileList = post.getFiles().stream().map(file -> {
                    Map<String, Object> fileMap = new HashMap<>();
                    fileMap.put("name", file.getName());
                    fileMap.put("url", file.getUrl());
                    return fileMap;
                }).collect(Collectors.toList());
                response.put("files", fileList);
            } else {
                response.put("files", Collections.emptyList());
            }

            return response;
        }).collect(Collectors.toList());
    }


    public List<Map<String, Object>> getPostsCountPerDay() {
        return postRepository.countPostsPerDay();
    }







    /*public Post editPost(String postId, String userId, String updatedContent) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post introuvable"));

        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("Vous n'avez pas l'autorisation de modifier ce post");
        }

        post.setContent(updatedContent); // Met à jour le contenu
        return postRepository.save(post); // Retourne l'objet Post mis à jour
    }*/






   /* public void deletePost(String postId, String userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post introuvable"));

        // Vérifier si l'utilisateur est bien l'auteur du post
        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("Vous n'avez pas l'autorisation de supprimer ce post");
        }

        postRepository.delete(post);
    }*/

    /*public void deletePost(String postId, String userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post introuvable"));

        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("Vous n'avez pas l'autorisation de supprimer ce post");
        }

        postRepository.delete(post);
    }*/

    public boolean deletePost(String postId, String userId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isPresent()) {
            Post post = postOpt.get();

            // 1️⃣ Récupérer tous les commentaires liés au post
            List<Comment> comments = commentRepository.findByPost(post);

            for (Comment comment : comments) {
                // 2️⃣ Supprimer les replays associés à chaque commentaire
                List<Replay> replays = replayRepository.findByComment(comment);
                replayRepository.deleteAll(replays);
            }

            // 3️⃣ Supprimer tous les commentaires du post
            commentRepository.deleteAll(comments);

            // 4️⃣ Supprimer le post
            postRepository.delete(post);

            return true;
        }
        return false;
    }




    /*public Post createPostWithFiles(String content, List<MultipartFile> files) throws IOException, IOException {
        Post post = new Post();
        post.setContent(content);

        List<File> uploadedFiles = new ArrayList<>();

        for (MultipartFile file : files) {
            File uploadedFile = fileService.uploadFile(file);
            uploadedFiles.add(uploadedFile);
        }

        post.setFiles(uploadedFiles);

        return postRepository.save(post);
    }*/

    @Autowired
    private FileRepository fileRepository;

    @Autowired
    private CloudinaryService cloudinaryService;



    public Post createPostWithFiles(String userId, String content, Feeling feeling, MultipartFile[] files) throws Exception {
        // Vérifie que le contenu n'est pas vide
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Le contenu ne peut pas être vide");
        }

        // Récupère l'utilisateur
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        // Crée un nouveau post
        Post post = new Post();
        post.setContent(content);
        post.setFeeling(feeling);
        post.setUser(user);
        post.setCreatedAt(new Date());

        List<File> uploadedFiles = new ArrayList<>();
        if (files != null && files.length > 0) {
            for (MultipartFile file : files) {
                String uploadedUrl = cloudinaryService.uploadFile(file, "posts");
                if (uploadedUrl != null) {
                    // Créer l'entité File avec l'URL originale
                    File fileEntity = new File();
                    fileEntity.setName(file.getOriginalFilename());
                    fileEntity.setUrl(uploadedUrl);
                    fileRepository.save(fileEntity);
                    uploadedFiles.add(fileEntity);
                }
            }
        }

        // Associe les fichiers au post
        post.setFiles(uploadedFiles);

        // Sauvegarde du post
        return postRepository.save(post);
    }





    public Post editPostWithFiles(String postId, String userId, String content, Feeling feeling, MultipartFile[] newFiles) throws Exception {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Le contenu ne peut pas être vide");
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post introuvable"));

        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("Vous n'avez pas l'autorisation de modifier ce post");
        }

        post.setContent(content);
        post.setFeeling(feeling);

        // Si de nouveaux fichiers sont fournis, remplacer les anciens
        if (newFiles != null && newFiles.length > 0) {
            // Supprimer les anciens fichiers de la BDD
            List<File> oldFiles = post.getFiles();
            for (File f : oldFiles) {
                fileRepository.deleteById(f.getId());
            }

            // Vider la liste dans le post
            post.getFiles().clear();

            // Ajouter les nouveaux fichiers
            List<File> uploadedFiles = new ArrayList<>();
            for (MultipartFile file : newFiles) {
                String uploadedUrl = cloudinaryService.uploadFile(file, "posts");
                if (uploadedUrl != null) {
                    File fileEntity = new File();
                    fileEntity.setName(file.getOriginalFilename());
                    fileEntity.setUrl(uploadedUrl);
                    fileRepository.save(fileEntity);
                    uploadedFiles.add(fileEntity);
                }
            }

            post.setFiles(uploadedFiles);
        }

        return postRepository.save(post);
    }

    public Post findPostById(String postId) {
        return postRepository.findById(postId).orElse(null);
    }


    public Post getPostById(String postId) {
        return postRepository.findById(postId).orElse(null);
    }


    public long getPostCount() {
        return postRepository.count();
    }
}
