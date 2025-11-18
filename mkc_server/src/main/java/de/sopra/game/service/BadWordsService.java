package de.sopra.game.service;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public abstract class BadWordsService {

    final static Logger logger = LoggerFactory.getLogger(BadWordsService.class);

    public static boolean isSafeForWork(String message, String badWordsUrl) {

        try {
            URL url = new URL(badWordsUrl); // https://bw-1.bad-words.de/check
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "*/*");
            connection.setDoOutput(true);

            // create json message
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("text", message);
            String jsonInputString = jsonObject.toString();

            logger.trace(jsonInputString);

            // send message to bw server
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // read response
            int status = connection.getResponseCode();

            if(status != 200) {
                logger.debug("Error with Bad Words Server: Status code not 200");
                return false;
            }

            JSONObject response = new JSONObject(new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
            logger.trace(response.toString());
            boolean containsProfanity = response.getBoolean("contains_profanity");

            if(containsProfanity) {
                logger.debug("Message contains profanity.");
                return false;
            }

            logger.trace("No profanity found in Message-");
            return true;

        } catch (Exception e) {
            logger.info("Error with Bad Words Server: {}", e.getMessage());
            return false;
        }
    }
}
