package tn.esprit.SmartMeet.Services;


import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.LaxRedirectStrategy;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

@Service
public class EmotionService {

    private final RestTemplate restTemplate;
    private final String emotionApiUrl = "http://c9ef-35-226-33-231.ngrok-free.app/emotion";

    public EmotionService() {
        // 👉 Config spécifique ici (httpclient **4.x**)
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(10000) // 10 secondes pour la connexion
                .setSocketTimeout(60000)  // 60 secondes pour la lecture
                .setConnectionRequestTimeout(10000)
                .build();

        CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setDefaultRequestConfig(requestConfig)
                .setRedirectStrategy(new LaxRedirectStrategy())
                .build();

        ClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();
        this.restTemplate = new RestTemplate(requestFactory);
    }

    public String detectEmotion(String text) {
        Map<String, String> request = new HashMap<>();
        request.put("text", text);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(emotionApiUrl, request, Map.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return (String) response.getBody().get("emotion");
            }
        } catch (Exception e) {
            e.printStackTrace(); // ou utilise un logger
        }
        return "UNKNOWN";
    }
}
