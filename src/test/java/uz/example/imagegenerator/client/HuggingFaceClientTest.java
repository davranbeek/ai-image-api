package uz.example.imagegenerator.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HuggingFaceClientTest {

  private final ObjectMapper mapper = new ObjectMapper();
  private final HuggingFaceClient client = new HuggingFaceClient("key", "model", mapper);

  @Test
  void bodyIsValidJsonForTrickyPrompt() throws Exception {
    String prompt = "a \"cat\" \\ on\nnew line";
    JsonNode json = mapper.readTree(client.buildBody(prompt, "16:9"));

    assertEquals(prompt, json.get("inputs").asText());
    assertEquals(1344, json.at("/parameters/width").asInt());
    assertEquals(768, json.at("/parameters/height").asInt());
  }
}
