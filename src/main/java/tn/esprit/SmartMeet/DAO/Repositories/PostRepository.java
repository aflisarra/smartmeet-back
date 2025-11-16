package tn.esprit.SmartMeet.DAO.Repositories;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;


import org.springframework.data.mongodb.repository.Query;
import tn.esprit.SmartMeet.DAO.Entities.Post;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PostRepository extends MongoRepository<Post, String> {
    public List<Post> findByUserId(String id);
    Optional<Post> findById(String postId);


    @Aggregation(pipeline = {
            "{ $project: { date: { $dateToString: { format: '%Y-%m-%d', date: '$createdAt' } } } }",
            "{ $group: { _id: '$date', count: { $sum: 1 } } }",
            "{ $sort: { _id: 1 } }"
    })
    List<Map<String, Object>> countPostsPerDay();
}

