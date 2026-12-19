package com.opencommerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CustomAttributeIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;
  @Autowired JdbcTemplate jdbc;

  private JsonNode create(String path, String json) throws Exception {
    return mapper.readTree(
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString());
  }

  private long attribute(String code, String kind) throws Exception {
    return create(
            "/api/v1/catalog/attributes",
            "{\"code\":\"" + code + "\",\"name\":\"Name\",\"kind\":\"" + kind + "\"}")
        .path("id")
        .asLong();
  }

  private long item(String name) throws Exception {
    return create("/api/v1/catalog/items", "{\"name\":\"" + name + "\"}").path("id").asLong();
  }

  private String assignment(long item, long attribute) {
    return "/api/v1/catalog/items/" + item + "/attributes/" + attribute;
  }

  private void putValue(long item, long attr, String json, int expected) throws Exception {
    mvc.perform(
            put(assignment(item, attr))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"value\":" + json + "}"))
        .andExpect(status().is(expected));
  }

  @Test
  void storesAllScalarTypesAndRejectsIncompatibleValues() throws Exception {
    long item = item("Scalar item");
    String[] kinds = {"TEXT", "INTEGER", "DECIMAL", "BOOLEAN", "DATE", "DATETIME"};
    String[] vals = {
      "\"Cotton\"", "0", "0.250", "false", "\"2026-01-01\"", "\"2026-01-01T12:30:00\""
    };
    for (int i = 0; i < kinds.length; i++) {
      long id = attribute("SCALAR_" + kinds[i], kinds[i]);
      putValue(item, id, vals[i], 200);
    }
    long integer = attribute("INTEGER_INVALID", "INTEGER");
    putValue(item, integer, "1.5", 400);
    putValue(item, integer, "\"1\"", 400);
    putValue(item, integer, "null", 400);
    JsonNode detail =
        mapper.readTree(
            mvc.perform(get("/api/v1/catalog/items/{id}", item))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    assertThat(detail.path("attributes").size()).isEqualTo(6);
  }

  @Test
  void managesSelectionsAndOwnership() throws Exception {
    long item = item("Selection item"),
        select = attribute("SELECT_TEST", "SELECT"),
        other = attribute("SELECT_OTHER", "SELECT"),
        multi = attribute("MULTI_TEST", "MULTI_SELECT");
    long option =
        create(
                "/api/v1/catalog/attributes/" + select + "/options",
                "{\"label\":\"One\",\"value\":\"ONE\",\"position\":1}")
            .path("id")
            .asLong();
    long wrong =
        create(
                "/api/v1/catalog/attributes/" + other + "/options",
                "{\"label\":\"Other\",\"value\":\"X\",\"position\":1}")
            .path("id")
            .asLong();
    long m =
        create(
                "/api/v1/catalog/attributes/" + multi + "/options",
                "{\"label\":\"Multi\",\"value\":\"M\",\"position\":1}")
            .path("id")
            .asLong();
    putValue(item, select, Long.toString(option), 200);
    putValue(item, select, Long.toString(wrong), 400);
    putValue(item, multi, "[" + m + "]", 200);
    putValue(item, multi, "[" + m + "," + m + "]", 400);
    putValue(item, multi, "[]", 400);
    mvc.perform(delete(assignment(item, select))).andExpect(status().isNoContent());
  }

  @Test
  void createsAtomicallyAndFiltersBeforePagination() throws Exception {
    long attr = attribute("FILTER_INT", "INTEGER");
    JsonNode created =
        create(
            "/api/v1/catalog/items",
            "{\"name\":\"Filter item\",\"attributes\":[{\"attributeId\":"
                + attr
                + ",\"value\":12}]}");
    mvc.perform(
            get("/api/v1/catalog/items")
                .param("attributeFilter", attr + ":gte:10")
                .param("search", "Filter item")
                .param("size", "1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(1))
        .andExpect(jsonPath("$.content[0].id").value(created.path("id").asLong()));
    mvc.perform(
            post("/api/v1/catalog/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"name\":\"Must roll back\",\"attributes\":[{\"attributeId\":"
                        + attr
                        + ",\"value\":\"wrong\"}]}"))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/v1/catalog/items").param("search", "Must roll back"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(0));
  }

  @Test
  void preservesInactiveValuesAndPreventsKindChanges() throws Exception {
    long id = attribute("LIFECYCLE", "SELECT"), item = item("Lifecycle item");
    String base = "/api/v1/catalog/attributes/" + id;
    long option =
        create(base + "/options", "{\"label\":\"One\",\"value\":\"one\",\"position\":2}")
            .path("id")
            .asLong();
    putValue(item, id, Long.toString(option), 200);
    mvc.perform(
            patch(base + "/options/{id}/status", option)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false}"))
        .andExpect(status().isOk());
    putValue(item, id, Long.toString(option), 200);
    long second = item("Second lifecycle item");
    putValue(second, id, Long.toString(option), 400);
    mvc.perform(
            patch(base + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false}"))
        .andExpect(status().isOk());
    putValue(second, id, Long.toString(option), 400);
    mvc.perform(get(assignment(item, id).substring(0, assignment(item, id).lastIndexOf('/'))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].value").value(option));
    mvc.perform(
            put(base)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"LIFECYCLE\",\"name\":\"Name\",\"kind\":\"TEXT\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void filtersCombinedValuesAndPreservesDecimalPrecision() throws Exception {
    long decimal = attribute("FILTER_DECIMAL", "DECIMAL"),
        flag = attribute("FILTER_FLAG", "BOOLEAN");
    long item = item("Combined filter item");
    putValue(item, decimal, "1234567890123.123456", 200);
    putValue(item, flag, "false", 200);
    JsonNode result =
        mapper.readTree(
            mvc.perform(get("/api/v1/catalog/items/{id}/attributes", item))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    assertThat(result.get(0).path("value").decimalValue())
        .isEqualByComparingTo("1234567890123.123456");
    mvc.perform(
            get("/api/v1/catalog/items")
                .param("attributeFilter", decimal + ":gte:1234567890123.123456", flag + ":eq:false")
                .param("search", "Combined filter"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(1));
    mvc.perform(get("/api/v1/catalog/items").param("attributeFilter", flag + ":gt:true"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void validatesDefinitionAndOptionConstraints() throws Exception {
    long scalar = attribute("UNIQUE_CODE", "TEXT");
    mvc.perform(
            post("/api/v1/catalog/attributes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\" unique_code \",\"name\":\"Duplicate\",\"kind\":\"TEXT\"}"))
        .andExpect(status().isConflict());
    mvc.perform(
            post("/api/v1/catalog/attributes/{id}/options", scalar)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"label\":\"No\",\"value\":\"no\",\"position\":0}"))
        .andExpect(status().isBadRequest());
    long a = attribute("OWNERSHIP_A", "SELECT"),
        b = attribute("OWNERSHIP_B", "SELECT"),
        item = item("Ownership");
    long wrong =
        create(
                "/api/v1/catalog/attributes/" + b + "/options",
                "{\"label\":\"Other\",\"value\":\"x\",\"position\":0}")
            .path("id")
            .asLong();
    long correct =
        create(
                "/api/v1/catalog/attributes/" + a + "/options",
                "{\"label\":\"Correct\",\"value\":\"y\",\"position\":0}")
            .path("id")
            .asLong();
    putValue(item, a, Long.toString(correct), 200);
    Long assignmentId =
        jdbc.queryForObject(
            "select id from item_attributes where item_id=? and attribute_id=?",
            Long.class,
            item,
            a);
    org.assertj.core.api.Assertions.assertThatThrownBy(
            () ->
                jdbc.update(
                    "insert into item_attribute_options(id,item_attribute_id,attribute_option_id,attribute_id)"
                        + " values (nextval('item_attribute_options_id_seq'),?,?,?)",
                    assignmentId,
                    wrong,
                    a))
        .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
  }

  @Test
  void serializesConcurrentReplacementOfSameAssignment() throws Exception {
    long attr = attribute("CONCURRENT_ATTR", "INTEGER"), item = item("Concurrent assignment");
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    try {
      Callable<Integer> task =
          () -> {
            start.await();
            return mvc.perform(
                    put(assignment(item, attr))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":7}"))
                .andReturn()
                .getResponse()
                .getStatus();
          };
      Future<Integer> one = pool.submit(task), two = pool.submit(task);
      start.countDown();
      assertThat(java.util.List.of(one.get(20, TimeUnit.SECONDS), two.get(20, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(200, 200);
      assertThat(
              jdbc.queryForObject(
                  "select count(*) from item_attributes where item_id=? and attribute_id=?",
                  Integer.class,
                  item,
                  attr))
          .isEqualTo(1);
    } finally {
      pool.shutdownNow();
    }
  }
}
