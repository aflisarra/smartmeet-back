package tn.esprit.SmartMeet.DAO.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "replay")
public class Replay {
    @Id
    private String id;
    private String text;

    @DBRef
    @JsonIgnore // ❗ Casse la récursion infinie
    private Comment comment;


    @DBRef(lazy = false)
    private User user; // Relation avec User (celui qui répond)

    public Replay() {}

    public Replay(String text, Comment comment, User user) {
        this.text = text;
        this.comment = comment;
        this.user = user;
    }

    // Getters & Setters
    public String getId() {
        return id;
    }

    public Comment getComment() {
        return comment;
    }

    public void setComment(Comment comment) {
        this.comment = comment;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    @DBRef
    private List<ReReplay> reReplays;


    private String translatedText;

    public String getTranslatedText() { return translatedText; }
    public void setTranslatedText(String translatedText) { this.translatedText = translatedText; }

}
