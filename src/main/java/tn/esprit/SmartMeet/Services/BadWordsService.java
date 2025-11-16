package tn.esprit.SmartMeet.Services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

@Service
public class BadWordsService {

    private final Set<String> badWordsFr = new HashSet<>();
    private final Set<String> badWordsEn = new HashSet<>();

    public BadWordsService() {
        loadBadWords();
    }

    private void loadBadWords() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("badwords.json");

            if (inputStream != null) {
                JsonNode rootNode = mapper.readTree(inputStream);
                for (JsonNode word : rootNode.path("badWords").path("fr")) {
                    badWordsFr.add(word.asText().toLowerCase());
                }
                for (JsonNode word : rootNode.path("badWords").path("en")) {
                    badWordsEn.add(word.asText().toLowerCase());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean containsBadWord(String comment, String lang) {
        String[] words = comment.toLowerCase().split("\\s+");

        Set<String> wordsToCheck = lang.equalsIgnoreCase("fr") ? badWordsFr : badWordsEn;
        for (String word : words) {
            if (wordsToCheck.contains(word)) {
                return true; // 🔥 mot offensant détecté
            }
        }
        return false;
    }
}
