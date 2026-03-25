package com.fantasy.league.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fantasy.league.FantasyLeagueApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(classes = FantasyLeagueApplication.class)
@AutoConfigureMockMvc
class BackendControllerIntegrationTest {

  private final AtomicLong userIdSeed = new AtomicLong(1_000_000);

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Test
  void shouldRegisterLoginAndFetchPlayersAndSquad() throws Exception {
    // Arrange
    String username = "user_" + System.currentTimeMillis();
    String password = "password123";

    // Register
    JsonNode registerResponse =
        performPostJson(
            "/api/v1/register",
            "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
    long userId = registerResponse.get("data").asLong();
    // Exercise login (happy path)
    mockMvc
        .perform(
            post("/api/v1/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").isNumber());

    // Fetch players (seeded on startup)
    JsonNode playersRoot = performGet("/api/v1/players");
    Long batterId = null;
    Long wkId = null;
    Long allRounderId = null;
    Long bowlerId = null;

    for (JsonNode p : playersRoot.get("data")) {
      if (!p.has("id") || !p.has("role")) {
        continue;
      }

      long id = p.get("id").asLong();
      String role = p.get("role").asText();

      if ("BATSMAN".equals(role) && batterId == null) batterId = id;
      if ("WICKET_KEEPER".equals(role) && wkId == null) wkId = id;
      if ("ALL_ROUNDER".equals(role) && allRounderId == null) allRounderId = id;
      if ("BOWLER".equals(role) && bowlerId == null) bowlerId = id;

      if (batterId != null && wkId != null && allRounderId != null && bowlerId != null) {
        break;
      }
    }

    if (batterId == null || wkId == null || allRounderId == null || bowlerId == null) {
      throw new IllegalStateException("Could not find players for all required roles");
    }

    List<Long> playerIds = List.of(batterId, wkId, allRounderId, bowlerId);
    long captainId = batterId;
    long userIdToUse = userId;

    // Save squad (happy path)
    String squadBody =
        "{\"userId\":"
            + userIdToUse
            + ",\"playerIds\":["
            + playerIds.get(0)
            + ","
            + playerIds.get(1)
            + ","
            + playerIds.get(2)
            + ","
            + playerIds.get(3)
            + "],\"captainId\":"
            + captainId
            + "}";
    mockMvc
        .perform(post("/api/v1/squad").contentType(MediaType.APPLICATION_JSON).content(squadBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").isNumber());

    // Retrieve squad
    mockMvc
        .perform(get("/api/v1/squad/" + userIdToUse))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.userId").value((int) userIdToUse))
        .andExpect(jsonPath("$.data.players").isArray());
  }

  @Test
  void registration_shouldReturnConflict_whenDuplicateUsername() throws Exception {
    String username = "dup_" + System.currentTimeMillis();
    String password = "password123";

    performPostJson(
        "/api/v1/register",
        "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
    mockMvc
        .perform(
            post("/api/v1/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value(409))
        .andExpect(jsonPath("$.message", containsString("Username already taken")));
  }

  @Test
  void login_shouldReturnUnauthorized_whenPasswordWrong() throws Exception {
    String username = "login_" + System.currentTimeMillis();
    String password = "password123";

    long userId =
        performPostJson(
                "/api/v1/register",
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
            .get("data")
            .asLong();

    mockMvc
        .perform(
            post("/api/v1/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"wrong\"}"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value(401))
        .andExpect(jsonPath("$.message", containsString("Invalid username or password")));
  }

  @Test
  void squadSave_shouldReturnBadRequest_whenValidationFails() throws Exception {
    // 2 players only -> invalid (<3)
    long userId = userIdSeed.getAndIncrement();
    long[] playerIds = new long[] {1L, 2L};

    String squadBody =
        "{\"userId\":"
            + userId
            + ",\"playerIds\":["
            + playerIds[0]
            + ","
            + playerIds[1]
            + "],\"captainId\":"
            + playerIds[0]
            + "}";

    mockMvc
        .perform(post("/api/v1/squad").contentType(MediaType.APPLICATION_JSON).content(squadBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value(400))
        .andExpect(jsonPath("$.message", containsString("at least 4 players")));
  }

  @Test
  void squadDelete_shouldRemoveSquad() throws Exception {
    // Arrange
    String username = "del_" + System.currentTimeMillis();
    String password = "password123";

    long userId =
        performPostJson(
                "/api/v1/register",
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
            .get("data")
            .asLong();

    JsonNode playersRoot = performGet("/api/v1/players");
    Long batterId = null;
    Long wkId = null;
    Long allRounderId = null;
    Long bowlerId = null;

    for (JsonNode p : playersRoot.get("data")) {
      if (!p.has("id") || !p.has("role")) continue;

      long id = p.get("id").asLong();
      String role = p.get("role").asText();

      if ("BATSMAN".equals(role) && batterId == null) batterId = id;
      if ("WICKET_KEEPER".equals(role) && wkId == null) wkId = id;
      if ("ALL_ROUNDER".equals(role) && allRounderId == null) allRounderId = id;
      if ("BOWLER".equals(role) && bowlerId == null) bowlerId = id;

      if (batterId != null && wkId != null && allRounderId != null && bowlerId != null) {
        break;
      }
    }

    if (batterId == null || wkId == null || allRounderId == null || bowlerId == null) {
      throw new IllegalStateException("Could not find players for all required roles");
    }

    long captainId = batterId;
    String squadBody =
        "{\"userId\":"
            + userId
            + ",\"playerIds\":["
            + batterId
            + ","
            + wkId
            + ","
            + allRounderId
            + ","
            + bowlerId
            + "],\"captainId\":"
            + captainId
            + "}";

    // Act + Assert: save
    mockMvc
        .perform(post("/api/v1/squad").contentType(MediaType.APPLICATION_JSON).content(squadBody))
        .andExpect(status().isOk());

    // Act + Assert: delete
    mockMvc
        .perform(delete("/api/v1/squad/" + userId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").value(true));

    // Act + Assert: subsequent get -> 404
    mockMvc
        .perform(get("/api/v1/squad/" + userId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(404));
  }

  @Test
  void getSquad_shouldReturnNotFound_whenSquadMissing() throws Exception {
    long userId = -999_999L;
    mockMvc
        .perform(get("/api/v1/squad/" + userId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(404))
        .andExpect(jsonPath("$.message", containsString("Squad not found")));
  }

  private JsonNode performGet(String url) throws Exception {
    MvcResult result = mockMvc.perform(get(url)).andReturn();
    return objectMapper.readTree(result.getResponse().getContentAsString());
  }

  private JsonNode performPostJson(String url, String json) throws Exception {
    MvcResult result =
        mockMvc
            .perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
            .andReturn();
    return objectMapper.readTree(result.getResponse().getContentAsString());
  }
}
