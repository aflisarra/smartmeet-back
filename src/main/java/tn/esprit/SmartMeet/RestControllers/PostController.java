package tn.esprit.SmartMeet.RestControllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.SmartMeet.DAO.Entities.Comment;
import tn.esprit.SmartMeet.DAO.Entities.Feeling;
import tn.esprit.SmartMeet.DAO.Entities.Post;
import tn.esprit.SmartMeet.DAO.Entities.User;
import tn.esprit.SmartMeet.DAO.Repositories.PostRepository;
import tn.esprit.SmartMeet.DAO.Repositories.UserRepository;
import tn.esprit.SmartMeet.Services.CommentService;
import tn.esprit.SmartMeet.Services.PostService;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostRepository postRepository;
    @Autowired
    private PostService postService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    public PostController(PostService postService) {
        this.postService = postService;
    }



    // Ajouter un post
    @PostMapping("/add")
    public ResponseEntity<Post> addPost(@RequestBody Post post) {
        try {
            Post savedPost = postRepository.save(post);
            return new ResponseEntity<>(savedPost, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }



    // Récupérer tous les posts
    /*@GetMapping("/all")
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }*/

    /*@GetMapping("/all")
    public ResponseEntity<List<Post>> getAllPosts() {
        List<Post> posts = postService.getAllPosts();
        System.out.println("Posts récupérés : " + posts);
        return ResponseEntity.ok(posts);
    }*/

   /* @GetMapping("/all")
    public ResponseEntity<List<Post>> getAllPosts() {
        List<Post> posts = postService.getAllPosts();
        System.out.println("📌 Nombre de posts trouvés : " + posts.size());
        for (Post post : posts) {
            System.out.println("➡️ Post : " + post.getId() + " | " + post.getContent());
        }
        return ResponseEntity.ok(posts);
    }


    // Supprimer un post par ID
    @DeleteMapping("/delete/{id}")
    public void deletePost(@PathVariable String id) {
        postService.deletePost(id);
    }

    // Ajouter un commentaire à un post
    /*@PostMapping("/{postId}/comment")
    public Post addCommentToPost(@PathVariable String postId, @RequestBody Comment comment) {
        return postService.addCommentToPost(postId, comment);
    }*/

    /*@PostMapping("/{postId}/comments/{userId}")
    public ResponseEntity<Post> addCommentToPost(
            @PathVariable String postId,
            @PathVariable String userId,
            @RequestBody Comment comment) {

        Post updatedPost = postService.addCommentToPost(postId, userId, comment);

        if (updatedPost != null) {
            return ResponseEntity.ok(updatedPost);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }*/


    // Récupérer tous les commentaires d'un post
    /*@GetMapping("/{postId}/comments")
    public List<Map<String, Object>> getCommentsByPostId(@PathVariable String postId) {
        return postService.getCommentsByPostId(postId);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Post> updatePost(@PathVariable String id, @RequestBody Post updatedPost) {
        try {
            return ResponseEntity.ok(postService.updatePost(id, updatedPost));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }*/

    @GetMapping("/withUserDetails")
    public ResponseEntity<List<Map<String, Object>>> getPostsWithUserDetails() {
        return ResponseEntity.ok(postService.getPostsWithUserDetails());
    }

    /*@GetMapping("/post/{postId}/comments")
    public ResponseEntity<List<Comment>> getCommentsByPostId(@PathVariable String postId) {
        List<Comment> comments = commentService.getCommentsByPostId(postId);

        if (!comments.isEmpty()) {
            return ResponseEntity.ok(comments);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }*/


    // Endpoint pour créer un post
    // Endpoint pour créer un post
    @PostMapping("/createPost/{userId}")
    public ResponseEntity<Post> createPost(@PathVariable String userId, @RequestBody Post post) {
        try {
            System.out.println("🔹 Contenu reçu : " + post.getContent());
            System.out.println("🔹 ID utilisateur reçu : " + userId);

            if (post.getContent() == null || post.getContent().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(null);
            }

            // Vérifier si l'utilisateur existe
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            // Associer l'utilisateur au post
            post.setUser(user);
            post.setCreatedAt(new Date());

            // Enregistrer le post
            Post createdPost = postRepository.save(post);
            System.out.println("🔹 Post enregistré avec contenu : " + createdPost.getContent());

            return ResponseEntity.status(HttpStatus.CREATED).body(createdPost);
        } catch (RuntimeException e) {
            System.out.println("⚠️ Utilisateur introuvable !");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            System.out.println("⚠️ Erreur interne : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }


    /*@PutMapping("/edit/{postId}/{userId}")
    public ResponseEntity<Post> editPost(
            @PathVariable String postId,
            @PathVariable String userId,
            @RequestBody String updatedContent) {
        try {
            Post post = postService.editPost(postId, userId, updatedContent);
            return ResponseEntity.ok(post); // Retourne l'objet Post complet
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(null);
        }
    }*/

    @PutMapping(value = "/editPost/{postId}/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Post> editPostWithFilesController(
            @PathVariable String postId,
            @PathVariable String userId,
            @RequestParam("content") String content,
            @RequestParam(value = "feeling", required = false) Feeling feeling,
            @RequestPart(value = "files", required = false) MultipartFile[] files) {
        try {
            Post updatedPost = postService.editPostWithFiles(postId, userId, content, feeling, files);
            return ResponseEntity.ok(updatedPost);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }


    // 🔹 Supprimer un post
    /*@DeleteMapping("/delete/{postId}/{userId}")
    public ResponseEntity<String> deletePost(
            @PathVariable String postId,
            @PathVariable String userId) {
        try {
            postService.deletePost(postId, userId);
            return ResponseEntity.ok("Post supprimé avec succès !");
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body("Vous n'avez pas l'autorisation de supprimer ce post");
        }
    }*/

    /*@DeleteMapping("/delete/{postId}/{userId}")
    public ResponseEntity<String> deletePost(
            @PathVariable String postId,
            @PathVariable String userId) {
        try {
            postService.deletePost(postId, userId);
            return ResponseEntity.ok("Post supprimé avec succès !");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }*/
    @DeleteMapping("/delete/{postId}/{userId}")
    public ResponseEntity<String> deletePost(
            @PathVariable String postId,
            @PathVariable String userId) {
        boolean deleted = postService.deletePost(postId, userId);

        if (deleted) {
            return ResponseEntity.ok("Post, commentaires et réponses supprimés avec succès !");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Post introuvable ou vous n'avez pas l'autorisation.");
        }
    }




    /*@Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private FileService fileService;

    @Autowired
    private FileRepository fileRepository;

    @PostMapping(value = "/createPosts/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Post> createPostWithFiles(
            @PathVariable String userId,
            @RequestParam("content") String content,
            @RequestParam(value = "feeling", required = false) Feeling feeling,
            @RequestPart(value = "files", required = false) MultipartFile[] files) {
        try {
            System.out.println("🔹 Contenu reçu : " + content);
            System.out.println("🔹 ID utilisateur reçu : " + userId);

            // Vérifie que le contenu n'est pas vide
            if (content == null || content.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(null);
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

            // Upload des fichiers (s'ils existent)
            List<File> uploadedFiles = new ArrayList<>();
            if (files != null && files.length > 0) {
                for (MultipartFile file : files) {
                    String uploadedUrl = cloudinaryService.uploadFile(file, "posts");
                    if (uploadedUrl != null) {
                        File fileEntity = new File();
                        fileEntity.setName(file.getOriginalFilename());
                        fileEntity.setUrl(uploadedUrl);
                        fileRepository.save(fileEntity);
                        uploadedFiles.add(fileEntity);
                    }
                }
            }

            post.setFiles(uploadedFiles);

            // Sauvegarde du post
            Post createdPost = postRepository.save(post);
            System.out.println("✅ Post créé avec succès : " + createdPost.getContent());

            return ResponseEntity.status(HttpStatus.CREATED).body(createdPost);

        } catch (RuntimeException e) {
            System.out.println("⚠️ Utilisateur introuvable !");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            System.out.println("⚠️ Erreur interne : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }*/



    @PostMapping(value = "/createPosts/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Post> createPostWithFilesController(
            @PathVariable String userId,
            @RequestParam("content") String content,
            @RequestParam(value = "feeling", required = false) Feeling feeling,
            @RequestPart(value = "files", required = false) MultipartFile[] files) {
        try {
            Post post = postService.createPostWithFiles(userId, content, feeling, files);
            return ResponseEntity.status(HttpStatus.CREATED).body(post);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @Value("${gemini.api.key}")
    private String apiKey;

    private final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-pro-002:generateContent?key=";


    @PostMapping("/translatePost/{postId}")
    public ResponseEntity<String> translatePost(@PathVariable String postId) throws Exception {
        Optional<Post> postOptional = postRepository.findById(postId);
        if (!postOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Post not found");
        }

        Post post = postOptional.get();
        String textToTranslate = post.getContent();

        // 🔥 Corps de la requête Gemini
        String body = "{ \"contents\": [{ \"parts\": [{ \"text\": \"Traduis ce texte en anglais s'il est en français, ou en français s'il est en anglais : " + textToTranslate + "\" }] }] }";

        // 🔐 En-têtes HTTP
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

        // 🧠 Appel à l'API Gemini
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.postForEntity(API_URL + apiKey, requestEntity, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur Gemini");
        }

        // 🎯 Extraire le texte traduit
        String translatedText = extractTranslationFromResponse(response.getBody());

        // 💾 Sauvegarder dans MongoDB
        post.setTranslatedContent(translatedText);
        postRepository.save(post);

        return ResponseEntity.ok(translatedText);
    }
    private String extractTranslationFromResponse(String json) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);
        return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
    }


    @GetMapping("/count")
    public ResponseEntity<Long> getPostCount() {
        long count = postService.getPostCount();
        return ResponseEntity.ok(count);
    }



    // Point d'API pour récupérer les posts comptés par jour
    @GetMapping("/posts/count-per-day")
    public List<Map<String, Object>> getPostsCountPerDay() {
        return postService.getPostsCountPerDay();
    }















}


