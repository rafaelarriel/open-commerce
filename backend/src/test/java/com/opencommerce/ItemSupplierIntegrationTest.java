package com.opencommerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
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
class ItemSupplierIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;
  @Autowired JdbcTemplate jdbc;

  private JsonNode postJson(String path, String json, int expected) throws Exception {
    String body =
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().is(expected))
            .andReturn()
            .getResponse()
            .getContentAsString();
    return body.isBlank() ? null : mapper.readTree(body);
  }

  private long item() throws Exception {
    return postJson("/api/v1/catalog/items", "{\"name\":\"Supplier test item\"}", 201)
        .path("id")
        .asLong();
  }

  private long partner(String roles) throws Exception {
    return postJson(
            "/partners",
            "{\"name\":\"Supplier\",\"personType\":\"LEGAL_ENTITY\",\"kinds\":" + roles + "}",
            201)
        .path("id")
        .asLong();
  }

  private String base(long item) {
    return "/api/v1/catalog/items/" + item + "/suppliers";
  }

  private JsonNode add(long item, long supplier, boolean preferred, int expected) throws Exception {
    return postJson(
        base(item),
        "{\"supplierId\":"
            + supplier
            + ",\"supplierSku\":\"  00012  \",\"purchasePrice\":0,\"preferred\":"
            + preferred
            + "}",
        expected);
  }

  private void preferred(long item, long supplier, boolean value, int expected) throws Exception {
    mvc.perform(
            patch(base(item) + "/{id}/preferred", supplier)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"preferred\":" + value + "}"))
        .andExpect(status().is(expected));
  }

  private void changeStatus(long item, long supplier, boolean value, int expected)
      throws Exception {
    mvc.perform(
            patch(base(item) + "/{id}/status", supplier)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":" + value + "}"))
        .andExpect(status().is(expected));
  }

  @Test
  void createsItemWithMultipleSuppliersAndPreservesExistingDefaults() throws Exception {
    long first = partner("[\"SUPPLIER\"]"), second = partner("[\"SUPPLIER\"]");
    String request =
        "{\"name\":\"New item with suppliers\",\"suppliers\":["
            + "{\"supplierId\":"
            + first
            + ",\"supplierSku\":\"  0004  \",\"purchasePrice\":12.50,\"preferred\":true},"
            + "{\"supplierId\":"
            + second
            + "}]}";
    JsonNode created = postJson("/api/v1/catalog/items", request, 201);
    long id = created.path("id").asLong();
    assertThat(created.path("kind").asText()).isEqualTo("PRODUCT");
    mvc.perform(get(base(id) + "/{supplierId}", first))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.supplierSku").value("0004"))
        .andExpect(jsonPath("$.purchasePrice").value(12.50))
        .andExpect(jsonPath("$.preferred").value(true));
    mvc.perform(get(base(id) + "/{supplierId}", second))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.active").value(true))
        .andExpect(jsonPath("$.preferred").value(false));
    mvc.perform(
            put("/api/v1/catalog/items/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated\"}"))
        .andExpect(status().isOk());
    mvc.perform(get(base(id)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(2));
  }

  @Test
  void failedSupplierValidationRollsBackTheWholeItem() throws Exception {
    long supplier = partner("[\"SUPPLIER\"]"), buyer = partner("[\"BUYER\"]");
    long attr =
        postJson(
                "/api/v1/catalog/attributes",
                "{\"code\":\"SUPPLIER_CREATE_TEST\",\"name\":\"Flag\",\"kind\":\"BOOLEAN\"}",
                201)
            .path("id")
            .asLong();
    Integer itemsBefore = jdbc.queryForObject("select count(*) from items", Integer.class);
    Integer relationsBefore =
        jdbc.queryForObject("select count(*) from item_suppliers", Integer.class);
    Integer attributesBefore =
        jdbc.queryForObject("select count(*) from item_attributes", Integer.class);
    String invalid =
        "{\"name\":\"Rollback item\",\"attributes\":[{\"attributeId\":"
            + attr
            + ",\"value\":false}],\"suppliers\":[{\"supplierId\":"
            + supplier
            + "},{\"supplierId\":"
            + buyer
            + "}]}";
    postJson("/api/v1/catalog/items", invalid, 400);
    assertThat(jdbc.queryForObject("select count(*) from items", Integer.class))
        .isEqualTo(itemsBefore);
    assertThat(jdbc.queryForObject("select count(*) from item_suppliers", Integer.class))
        .isEqualTo(relationsBefore);
    assertThat(jdbc.queryForObject("select count(*) from item_attributes", Integer.class))
        .isEqualTo(attributesBefore);
    postJson(
        "/api/v1/catalog/items",
        "{\"name\":\"Duplicate\",\"suppliers\":[{\"supplierId\":"
            + supplier
            + "},{\"supplierId\":"
            + supplier
            + "}]}",
        409);
    long second = partner("[\"SUPPLIER\"]");
    postJson(
        "/api/v1/catalog/items",
        "{\"name\":\"Multiple preferred\",\"suppliers\":[{\"supplierId\":"
            + supplier
            + ",\"preferred\":true},{\"supplierId\":"
            + second
            + ",\"preferred\":true}]}",
        400);
    postJson("/api/v1/catalog/items", "{\"name\":\"Null supplier\",\"suppliers\":[null]}", 400);
    postJson(
        "/api/v1/catalog/items",
        "{\"name\":\"Bad price\",\"suppliers\":[{\"supplierId\":"
            + supplier
            + ",\"purchasePrice\":-1}]}",
        400);
    assertThat(jdbc.queryForObject("select count(*) from items", Integer.class))
        .isEqualTo(itemsBefore);
  }

  @Test
  void relationshipsAndPreferenceLifecycle() throws Exception {
    long item = item(),
        first = partner("[\"SUPPLIER\",\"MANUFACTURER\"]"),
        second = partner("[\"SUPPLIER\"]");
    JsonNode initial = add(item, first, true, 201);
    assertThat(initial.path("supplierSku").asText()).isEqualTo("00012");
    add(item, second, true, 201);
    preferred(item, second, false, 200);
    mvc.perform(get(base(item) + "/{id}", second)).andExpect(jsonPath("$.preferred").value(false));
    mvc.perform(get(base(item) + "/{id}", first))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.preferred").value(false));
    add(item, first, false, 409);
    preferred(item, first, true, 200);
    changeStatus(item, first, false, 200);
    mvc.perform(get(base(item) + "/{id}", first))
        .andExpect(jsonPath("$.preferred").value(false))
        .andExpect(jsonPath("$.active").value(false));
    preferred(item, first, true, 400);
    changeStatus(item, first, true, 200);
    preferred(item, first, false, 200);
    mvc.perform(
            put(base(item) + "/{id}", first)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"supplierSku\":\"  \",\"purchasePrice\":12.34}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.supplierSku").doesNotExist())
        .andExpect(jsonPath("$.purchasePrice").value(12.34));
    mvc.perform(
            get(base(item))
                .param("active", "true")
                .param("size", "1")
                .param("sort", "supplierId,desc"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(2));
    mvc.perform(
            get("/api/v1/catalog/items")
                .param("supplierId", Long.toString(first))
                .param("search", "Supplier test item"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].id").value(item));
  }

  @Test
  void rejectsIneligibleAndKeepsHistoricalRelations() throws Exception {
    long item = item(), buyer = partner("[\"BUYER\"]"), supplier = partner("[\"SUPPLIER\"]");
    add(item, buyer, false, 400);
    add(item, Long.MAX_VALUE, false, 400);
    add(Long.MAX_VALUE, supplier, false, 404);
    postJson(base(item), "{\"supplierId\":" + supplier + ",\"purchasePrice\":-1}", 400);
    add(item, supplier, false, 201);
    mvc.perform(delete("/partners/{id}", supplier)).andExpect(status().isOk());
    preferred(item, supplier, true, 400);
    changeStatus(item, supplier, false, 200);
    changeStatus(item, supplier, true, 400);
    mvc.perform(get(base(item) + "/{id}", supplier))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.active").value(false));
  }

  @Test
  void concurrentPreferenceChangesLeaveOnlyOnePreferred() throws Exception {
    long item = item(), first = partner("[\"SUPPLIER\"]"), second = partner("[\"SUPPLIER\"]");
    add(item, first, false, 201);
    add(item, second, false, 201);
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    try {
      Callable<Integer> one =
          () -> {
            start.await();
            return mvc.perform(
                    patch(base(item) + "/{id}/preferred", first)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferred\":true}"))
                .andReturn()
                .getResponse()
                .getStatus();
          };
      Callable<Integer> two =
          () -> {
            start.await();
            return mvc.perform(
                    patch(base(item) + "/{id}/preferred", second)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferred\":true}"))
                .andReturn()
                .getResponse()
                .getStatus();
          };
      Future<Integer> a = pool.submit(one), b = pool.submit(two);
      start.countDown();
      assertThat(List.of(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(200, 200);
      assertThat(
              jdbc.queryForObject(
                  "select count(*) from item_suppliers where item_id=? and preferred=true",
                  Integer.class,
                  item))
          .isEqualTo(1);
    } finally {
      pool.shutdownNow();
    }
  }

  @Test
  void concurrentDuplicatesAndCombinedAttributeFilter() throws Exception {
    long item = item(), other = item(), supplier = partner("[\"SUPPLIER\"]");
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    try {
      Callable<Integer> request =
          () -> {
            start.await();
            return mvc.perform(
                    post(base(item))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierId\":" + supplier + "}"))
                .andReturn()
                .getResponse()
                .getStatus();
          };
      Future<Integer> first = pool.submit(request), second = pool.submit(request);
      start.countDown();
      assertThat(List.of(first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(201, 409);
    } finally {
      pool.shutdownNow();
    }
    add(other, supplier, false, 201);
    long attr =
        postJson(
                "/api/v1/catalog/attributes",
                "{\"code\":\"SUPPLIER_FILTER_TEST\",\"name\":\"Filter\",\"kind\":\"BOOLEAN\"}",
                201)
            .path("id")
            .asLong();
    mvc.perform(
            put("/api/v1/catalog/items/{itemId}/attributes/{attributeId}", item, attr)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"value\":false}"))
        .andExpect(status().isOk());
    mvc.perform(
            get("/api/v1/catalog/items")
                .param("supplierId", Long.toString(supplier))
                .param("attributeFilter", attr + ":eq:false")
                .param("size", "1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(1))
        .andExpect(jsonPath("$.content[0].id").value(item));
    changeStatus(item, supplier, false, 200);
    mvc.perform(
            get("/api/v1/catalog/items")
                .param("supplierId", Long.toString(supplier))
                .param("attributeFilter", attr + ":eq:false"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(0));
  }

  @Test
  void databaseRejectsInvalidReferencesAndInactivePreferred() throws Exception {
    long item = item(), supplier = partner("[\"SUPPLIER\"]");
    String sql =
        "insert into item_suppliers (id,item_id,supplier_id,preferred,active,created_at,updated_at) "
            + "values (nextval('item_suppliers_id_seq'),?,?,?,?,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)";
    org.assertj.core.api.Assertions.assertThatThrownBy(
            () -> jdbc.update(sql, Long.MAX_VALUE, supplier, false, true))
        .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    org.assertj.core.api.Assertions.assertThatThrownBy(
            () -> jdbc.update(sql, item, Long.MAX_VALUE, false, true))
        .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    org.assertj.core.api.Assertions.assertThatThrownBy(
            () -> jdbc.update(sql, item, supplier, true, false))
        .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
  }
}
