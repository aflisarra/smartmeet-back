package tn.esprit.SmartMeet.DAO.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Document(collection = "post")
public class Post {
    @Id
    private String id;

    private String content;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Date createdAt; // Ajout de la date de création

    @JsonProperty(required = false)
    private Feeling feeling;

    @DBRef
    private List<File> files; // Liste des fichiers liés au post

    //private ReactionType type;


    public Post(String content, User user) {
        this.content = content;
        this.user = user;
        this.createdAt = new Date();
        this.comments = new ArrayList<>();
    }


    // Référence à l'utilisateur qui a créé le post
    @DBRef
    @JsonIgnore
    private User user;


    @DBRef(lazy = true) // Chargement différé pour éviter la surcharge
    private List<Comment> comments = new ArrayList<>();

    public String getUserId() {
        return user != null ? user.getId() : null;
    }

    public void setUser(User user) {
        this.user = user;
    }
    // Référence à l'utilisateur qui a créé le post
    // private String userId;


    public Post() {
        this.createdAt = new Date(); // Assigner la date actuelle automatiquement

    }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }



    public List<Comment> getComments() {
        return comments;
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public User getUser() {
        return user;
    }

    public Feeling getFeeling() {
        return feeling;
    }

    public void setFeeling(Feeling feeling) {
        this.feeling = feeling;
    }

    public List<File> getFiles() {
        return files;
    }

    public void setFiles(List<File> files) {
        this.files = files;
    }



    /*public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }*/

    /*public void setUserName(String s) {

    }*/

    /*private String userName;*/

    // Getter et Setter pour le champ userName
    /*public String getUserName() {
        return userName;
    }*/




    // public String getUserId() { return userId; }
    // public void setUserId(String userId) { this.userId = userId; }


    private String translatedContent;

    public String getTranslatedContent() { return translatedContent; }
    public void setTranslatedContent(String translatedContent) { this.translatedContent = translatedContent; }
}
