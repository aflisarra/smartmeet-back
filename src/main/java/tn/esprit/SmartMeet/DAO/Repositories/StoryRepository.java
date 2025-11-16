package tn.esprit.SmartMeet.DAO.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import tn.esprit.SmartMeet.DAO.Entities.Story;

import java.util.List;

public interface StoryRepository extends MongoRepository<Story, String> { }


