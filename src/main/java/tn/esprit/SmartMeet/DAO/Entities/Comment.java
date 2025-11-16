package tn.esprit.SmartMeet.DAO.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Document(collection = "comment")
public class Comment {
    @Id
    private String id ;
    @NotNull
    @Size(min = 5, max = 1000)
    private String text;


    private String postId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Date createdAt; // Ajout de la date de création

    @Transient
    private String timeAgoComment;


    @DBRef
    @JsonIgnore
    private Post post;

    @DBRef
    private List<Replay> replays;



    @DBRef
    @JsonIgnore
    private User user;



    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public Post getPost(){
        return post;
    }
    public void setPost(Post post){
        this.post = post;
    }


    public String getUserId() {
        return user != null ? user.getId() : null;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    /*public Comment(String id, String text, String postId) {
        this.id = id;
        this.text = text;
        this.postId = postId;
    }*/

    /*public Comment() {}*/

    public Comment(String text, Post post, User user) {
        this.text = text;
        this.post = post;
        this.user = user;
        this.createdAt = new Date();
    }


    private String userId;


    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Comment() {
        this.createdAt = new Date(); // Assigner la date actuelle automatiquement

    }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }


    // Getters & Setters
    public List<Replay> getReplays() {
        return replays;
    }

    public void setReplays(List<Replay> replays) {
        this.replays = replays;
    }


    private String translatedText;

    public String getTranslatedText() { return translatedText; }
    public void setTranslatedText(String translatedText) { this.translatedText = translatedText; }


}
