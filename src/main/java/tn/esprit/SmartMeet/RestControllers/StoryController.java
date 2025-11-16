package tn.esprit.SmartMeet.RestControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.SmartMeet.DAO.Entities.Story;
import tn.esprit.SmartMeet.Services.StoryService;

import java.util.List;

@RestController
@RequestMapping("/api/stories")
@CrossOrigin(origins = "*")
public class StoryController {
    @Autowired
    private StoryService storyService;

    @GetMapping("/See")
    public ResponseEntity<List<Story>> getAllStories() {
        return ResponseEntity.ok(storyService.getAllStories());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Story> addStory(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") String userId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "class", required = false) String cssClass
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(storyService.createStory(file, userId, status, cssClass));
    }

   @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStory(@PathVariable String id) {
        try {
            storyService.deleteStory(id);
            return ResponseEntity.ok("Story supprimée");
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }



}
