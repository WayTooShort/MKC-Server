package de.sopra.util;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import de.sopra.entity.messages.server.general.MessageType;

import java.io.IOException;

/**
 * Utility class for messages and their json.
 *
 * @see         MessageType
 */
public abstract class MessageParser {

    /**
     * Gets MessageType from jsonMessage.
     * <p>
     * Expects the received message in JSON-Format.
     * Returns the MessageType if one was found.
     * Returns null if none was found.
     *
     * @param  json received Message in json format
     * @return      MessageType of message or null
     * @see         MessageType
     */
    public static MessageType getMessageType(String json) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonFactory factory = new JsonFactory();
            factory.setCodec(mapper);
            JsonParser parser = factory.createParser(json);

            while (!parser.isClosed()) {

                JsonToken token = parser.nextToken();

                if (JsonToken.FIELD_NAME.equals(token)) {
                    parser.nextToken();

                    String fieldName = parser.getCurrentName();

                    if (fieldName.equals("messageType")) {
                        return parser.readValueAs(MessageType.class);
                    }
                }
            }
        } catch (IOException e) {
            return null;
        }

        return null;
    }

    /**
     * Deserialize Message.
     * <p>
     * Expects the received message in JSON-Format and its class.
     * Returns the message parsed if possible.
     * Returns null if message was invalid.
     *
     * @param  jsonMessage received message in json format
     * @param  tClass class to parse message into
     * @return      message of type tClass or null
     * @see         MessageType
     */
    public static <T> T deserialize(String jsonMessage, Class<T> tClass) {
        try {
            return new ObjectMapper()
                    .registerModule(new ParameterNamesModule(JsonCreator.Mode.PROPERTIES))
                    .readValue(jsonMessage, tClass);
        } catch (IOException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    /**
     * Serializes the provided object into a JSON string using the Jackson ObjectMapper.
     *
     * @param message the object to be serialized
     * @return the JSON string representation of the object, or null if serialization fails
     */
    public static String serialize(Object message) {
        try {
            return new ObjectMapper().writeValueAsString(message);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
