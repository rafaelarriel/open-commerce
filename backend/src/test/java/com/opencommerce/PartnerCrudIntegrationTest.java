package com.opencommerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PartnerCrudIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;

  private ObjectNode validRequest(String name) {
    ObjectNode request = mapper.createObjectNode();
    request.put("name", name);
    request.put("personType", "LEGAL_ENTITY");
    request.putArray("kinds").add("SUPPLIER");
    return request;
  }

  private JsonNode create(ObjectNode request) throws Exception {
    return mapper.readTree(
        mvc.perform(
                post("/partners")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsBytes(request)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString());
  }

  @Test
  void listsCreatedPartnersIncludingActiveAndInactive() throws Exception {
    JsonNode first = create(validRequest("First list partner"));
    JsonNode second = create(validRequest("Second list partner"));
    mvc.perform(delete("/partners/{id}", second.path("id").asLong())).andExpect(status().isOk());

    JsonNode result =
        mapper.readTree(
            mvc.perform(get("/partners"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    assertThat(result.isArray()).isTrue();
    assertThat(result.findValuesAsText("name"))
        .contains("First list partner", "Second list partner");
    JsonNode inactive = null;
    for (JsonNode item : result)
      if (item.path("id").asLong() == second.path("id").asLong()) inactive = item;
    assertThat(inactive).isNotNull();
    assertThat(inactive.path("active").asBoolean()).isFalse();
    assertThat(first.path("id").asLong()).isNotEqualTo(second.path("id").asLong());
  }

  @Test
  void returnsNotFoundForMissingPartnerOnReadUpdateAndDeactivation() throws Exception {
    long missingId = Long.MAX_VALUE;
    mvc.perform(get("/partners/{id}", missingId)).andExpect(status().isNotFound());
    mvc.perform(
            put("/partners/{id}", missingId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(validRequest("Missing"))))
        .andExpect(status().isNotFound());
    mvc.perform(delete("/partners/{id}", missingId)).andExpect(status().isNotFound());
  }

  @Test
  void rejectsMissingOrInvalidRequiredFieldsOnCreateAndUpdate() throws Exception {
    long id = create(validRequest("Unchanged")).path("id").asLong();
    ObjectNode missingName = validRequest("Valid");
    missingName.remove("name");
    ObjectNode blankName = validRequest("   ");
    ObjectNode missingType = validRequest("Valid");
    missingType.remove("personType");
    ObjectNode invalidType = validRequest("Valid");
    invalidType.put("personType", "UNKNOWN");
    ObjectNode missingKinds = validRequest("Valid");
    missingKinds.remove("kinds");
    ObjectNode emptyKinds = validRequest("Valid");
    emptyKinds.putArray("kinds");
    ObjectNode invalidKind = validRequest("Valid");
    invalidKind.putArray("kinds").add("UNKNOWN");
    ObjectNode nullKind = validRequest("Valid");
    nullKind.putArray("kinds").addNull();

    for (ObjectNode invalid :
        new ObjectNode[] {
          missingName,
          blankName,
          missingType,
          invalidType,
          missingKinds,
          emptyKinds,
          invalidKind,
          nullKind
        }) {
      byte[] body = mapper.writeValueAsBytes(invalid);
      mvc.perform(post("/partners").contentType(MediaType.APPLICATION_JSON).content(body))
          .andExpect(status().isBadRequest());
      mvc.perform(put("/partners/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
          .andExpect(status().isBadRequest());
    }
    mvc.perform(get("/partners/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Unchanged"));
  }

  @Test
  void persistsUpdatedFieldsAndPreservesIdentifiersAndCreationTime() throws Exception {
    ObjectNode initial = validRequest("Original");
    initial.putObject("contact").put("email", "old@example.com");
    JsonNode created = create(initial);
    long id = created.path("id").asLong();
    long contactId = created.path("contact").path("id").asLong();

    ObjectNode update = validRequest("  Updated name  ");
    update.put("tradeName", "  Trading name  ");
    update.put("document", "  00123  ");
    update.put("personType", "INDIVIDUAL");
    update.putArray("kinds").add("BUYER").add("MANUFACTURER");
    update.putObject("contact").put("phone", "  +00123  ");
    JsonNode response =
        mapper.readTree(
            mvc.perform(
                    put("/partners/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsBytes(update)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    JsonNode stored =
        mapper.readTree(
            mvc.perform(get("/partners/{id}", id))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());

    for (JsonNode partner : new JsonNode[] {response, stored}) {
      assertThat(partner.path("id").asLong()).isEqualTo(id);
      assertThat(partner.path("code").asLong()).isEqualTo(created.path("code").asLong());
      assertThat(partner.path("createdAt").asText()).isEqualTo(created.path("createdAt").asText());
      assertThat(partner.path("name").asText()).isEqualTo("Updated name");
      assertThat(partner.path("tradeName").asText()).isEqualTo("Trading name");
      assertThat(partner.path("document").asText()).isEqualTo("00123");
      assertThat(partner.path("personType").asText()).isEqualTo("INDIVIDUAL");
      assertThat(partner.path("kinds"))
          .extracting(JsonNode::asText)
          .containsExactlyInAnyOrder("BUYER", "MANUFACTURER");
      assertThat(partner.path("active").asBoolean()).isTrue();
      assertThat(partner.path("contact").path("id").asLong()).isEqualTo(contactId);
      assertThat(partner.path("contact").path("email").isNull()).isTrue();
      assertThat(partner.path("contact").path("phone").asText()).isEqualTo("+00123");
    }
  }
}
