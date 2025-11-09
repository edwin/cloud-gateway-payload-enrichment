package com.edw.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * <pre>
 *  com.edw.service.JsonTransformationService
 * </pre>
 *
 * @author Muhammad Edwin < edwin at redhat dot com >
 * 09 Nov 2025 21:26
 *
 * Service for transforming JSON payloads
 */
@Service
public class JsonTransformationService {

    /**
     * Transforms the JSON payload by replacing the "firstname" field with "Xxx"
     *
     * @param jsonString the original JSON string
     * @return the transformed JSON string
     */
    public String transformFirstName(String jsonString) {
        try {
            JsonElement jsonElement = JsonParser.parseString(jsonString);
            
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                
                if (jsonObject.has("firstname")) {
                    jsonObject.addProperty("firstname", "Xxx");
                }
                
                return jsonObject.toString();
            }
            
            return jsonString;
        } catch (Exception e) {
            // return original JSON string if an exception occurs
            return jsonString;
        }
    }
    
    /**
     * Transforms the request body by replacing the "firstname" field with "Xxx"
     *
     * @param body the original request body as a byte array
     * @return a Mono containing the transformed body as a byte array
     */
    public Mono<byte[]> transformRequestBody(byte[] body) {
        if (body == null || body.length == 0) {
            return Mono.just(new byte[0]);
        }
        
        String jsonString = new String(body);
        String transformedJson = transformFirstName(jsonString);
        
        return Mono.just(transformedJson.getBytes());
    }
}