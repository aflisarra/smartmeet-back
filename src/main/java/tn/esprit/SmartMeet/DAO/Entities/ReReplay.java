package tn.esprit.SmartMeet.DAO.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "re_replays")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReReplay {

    @Id
    private String id;

    private String text;

    private LocalDateTime createdAt = LocalDateTime.now();

    @DBRef
    private User user;

    @DBRef
    private Replay parentReplay;
}
