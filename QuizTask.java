import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.util.*;

public class QuizTask 
{
    public static void main(String[] args) throws Exception 
    {
        
        String regNo = "RA2311003020068"; 
        String url = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
        
        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper map = new ObjectMapper();
        
        Set<String> seenEvents = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        System.out.println("Starting API Polling...");

        for (int i = 0; i < 10; i++) //API call 10 times
            {
            System.out.println("Fetching poll " + i + "...");
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url + "/quiz/messages?regNo=" + regNo + "&poll=" + i)).build();
            String res = client.send(req, HttpResponse.BodyHandlers.ofString()).body();
            
            JsonNode events = map.readTree(res).get("events");
            
            if (events != null) 
                {
                for (JsonNode e : events)
                     {
                    String participant = e.get("participant").asText();
                    String uniqueId = e.get("roundId").asText() + "-" + participant; //Unique identifiers for each participant
                    
                    if (seenEvents.add(uniqueId)) // Only add if participant is unique
                        { 
                        int currentScore = scores.getOrDefault(participant, 0);
                        scores.put(participant, currentScore + e.get("score").asInt());
                    }
                }
            }
            if (i < 9) 
                Thread.sleep(5000); //Sleep for 5 seconds
        }

        List<Map<String, Object>> board = new ArrayList<>();
        for (String p : scores.keySet()) 
            {
            Map<String, Object> entry = new HashMap<>();
            entry.put("participant", p);
            entry.put("totalScore", scores.get(p));
            board.add(entry);
        }
        
        board.sort((a, b) -> (int) b.get("totalScore") - (int) a.get("totalScore")); //Sorting scores 

        Map<String, Object> payload = new HashMap<>();
        payload.put("regNo", regNo);
        payload.put("leaderboard", board);

        String jsonPayload = map.writeValueAsString(payload);
        System.out.println("\nFinal Leaderboard: " + jsonPayload);

        HttpRequest submit = HttpRequest.newBuilder() //Validation 
                .uri(URI.create(url + "/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> submitResponse = client.send(submit, HttpResponse.BodyHandlers.ofString());
        System.out.println("\nSubmission Result: " + submitResponse.body());
    }
}