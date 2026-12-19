package com.opencommerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencommerce.contact.ContactApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PartnerContactIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;
  @Autowired JdbcTemplate jdbc;
  @Autowired TransactionTemplate transactions;
  @Autowired ContactApi contacts;

  private JsonNode create(String contact) throws Exception {
    String json =
        "{\"name\":\"ABC Industries\",\"personType\":\"LEGAL_ENTITY\",\"kinds\":[\"SUPPLIER\",\"MANUFACTURER\"]"
            + contact
            + "}";
    return mapper.readTree(
        mvc.perform(post("/partners").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString());
  }

  @Test
  void createsAndPersistsDistinctContactsAndEnums() throws Exception {
    JsonNode noContact = create("");
    assertThat(noContact.path("contact").isNull()).isTrue();
    JsonNode email = create(",\"contact\":{\"email\":\" a@example.com \"}");
    JsonNode phone = create(",\"contact\":{\"phone\":\" +00123 \"}");
    JsonNode both = create(",\"contact\":{\"email\":\"a@example.com\",\"phone\":\"+00123\"}");
    assertThat(email.path("contact").path("email").asText()).isEqualTo("a@example.com");
    assertThat(phone.path("contact").path("phone").asText()).isEqualTo("+00123");
    assertThat(both.path("contact").path("id").asLong())
        .isNotEqualTo(email.path("contact").path("id").asLong());
    Long id = both.path("id").asLong();
    assertThat(
            jdbc.queryForObject("select person_type from partners where id = ?", String.class, id))
        .isEqualTo("LEGAL_ENTITY");
    assertThat(
            jdbc.queryForList(
                "select kind from partner_kinds where partner_id = ?", String.class, id))
        .containsExactlyInAnyOrder("SUPPLIER", "MANUFACTURER");
    mvc.perform(get("/partners/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.contact.email").value("a@example.com"));
  }

  @Test
  void replacesRemovesAndPreservesContactOnDeactivation() throws Exception {
    JsonNode partner = create(",\"contact\":{\"email\":\"old@example.com\"}");
    long id = partner.path("id").asLong();
    long contactId = partner.path("contact").path("id").asLong();
    String update =
        "{\"name\":\"New\",\"personType\":\"INDIVIDUAL\",\"kinds\":[\"BUYER\"],\"contact\":{\"phone\":\"001\"}}";
    mvc.perform(put("/partners/{id}", id).contentType(MediaType.APPLICATION_JSON).content(update))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.contact.id").value(contactId))
        .andExpect(jsonPath("$.contact.phone").value("001"));
    mvc.perform(delete("/partners/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.active").value(false))
        .andExpect(jsonPath("$.contact.id").value(contactId));
    String clear = "{\"name\":\"New\",\"personType\":\"INDIVIDUAL\",\"kinds\":[\"BUYER\"]}";
    mvc.perform(put("/partners/{id}", id).contentType(MediaType.APPLICATION_JSON).content(clear))
        .andExpect(status().isOk());
    assertThat(
            jdbc.queryForObject(
                "select count(*) from contacts where id = ?", Integer.class, contactId))
        .isZero();
  }

  @Test
  void rejectsInvalidEmailAndAvoidsBlankContact() throws Exception {
    String invalid =
        "{\"name\":\"X\",\"personType\":\"INDIVIDUAL\",\"kinds\":[\"BUYER\"],"
            + "\"contact\":{\"email\":\"invalid-email\"}}";
    mvc.perform(post("/partners").contentType(MediaType.APPLICATION_JSON).content(invalid))
        .andExpect(status().isBadRequest());
    assertThat(create(",\"contact\":{\"email\":\"   \",\"phone\":\" \"}").path("contact").isNull())
        .isTrue();
  }

  @Test
  void rollsBackContactAndEnforcesForeignKeyAndExclusiveOwnership() throws Exception {
    int before = jdbc.queryForObject("select count(*) from contacts", Integer.class);
    assertThatThrownBy(
            () ->
                transactions.executeWithoutResult(
                    status -> {
                      contacts.save(null, new ContactApi.Input("rollback@example.com", null));
                      throw new IllegalStateException("fail");
                    }))
        .isInstanceOf(IllegalStateException.class);
    assertThat(jdbc.queryForObject("select count(*) from contacts", Integer.class))
        .isEqualTo(before);
    JsonNode one = create(",\"contact\":{\"phone\":\"123\"}");
    JsonNode two = create("");
    long contactId = one.path("contact").path("id").asLong();
    long partnerId = two.path("id").asLong();
    assertThatThrownBy(
            () ->
                jdbc.update(
                    "update partners set contact_id = ? where id = ?", contactId, partnerId))
        .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    assertThatThrownBy(
            () ->
                jdbc.update(
                    "update partners set contact_id = ? where id = ?", Long.MAX_VALUE, partnerId))
        .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
  }
}
