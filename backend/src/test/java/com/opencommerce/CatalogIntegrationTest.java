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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;
  private static final String ITEMS = "/api/v1/catalog/items";
  private static final String UNITS = "/api/v1/catalog/units-of-measure";

  private JsonNode postJson(String url, String json, int status) throws Exception {
    var result =
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().is(status))
            .andReturn();
    return mapper.readTree(result.getResponse().getContentAsString());
  }

  @Test
  void minimalItemDefaultsAndSearch() throws Exception {
    JsonNode item = postJson(ITEMS, "{\"name\":\" Guitar \"}", 201);
    assertThat(item.path("name").asText()).isEqualTo("Guitar");
    assertThat(item.path("kind").asText()).isEqualTo("PRODUCT");
    assertThat(item.path("active").asBoolean()).isTrue();
    assertThat(item.path("code").asLong()).isPositive();
    mvc.perform(get(UNITS + "/{id}", item.path("unitOfMeasureId").asLong()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("UN"));
    mvc.perform(
            get(ITEMS)
                .param("search", "guit")
                .param("kind", "PRODUCT")
                .param("active", "true")
                .param("size", "1")
                .param("sort", "name,desc"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].name").value("Guitar"));
    mvc.perform(get(ITEMS).param("size", "0")).andExpect(status().isBadRequest());
    mvc.perform(get(ITEMS).param("sort", "unknown")).andExpect(status().isBadRequest());
  }

  @Test
  void itemFieldsUniquenessUpdateAndStatus() throws Exception {
    JsonNode item =
        postJson(
            ITEMS,
            "{\"name\":\"Service\",\"kind\":\"SERVICE\",\"sku\":\"001\",\"barcode\":\"002\",\"salePrice\":0}",
            201);
    assertThat(item.path("barcode").asText()).isEqualTo("002");
    postJson(ITEMS, "{\"name\":\"Duplicate\",\"sku\":\"001\"}", 409);
    postJson(ITEMS, "{\"name\":\"Duplicate\",\"barcode\":\"002\"}", 409);
    postJson(ITEMS, "{\"name\":\"Negative\",\"salePrice\":-1}", 400);
    long id = item.path("id").asLong();
    mvc.perform(
            put(ITEMS + "/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(item.path("code").asLong()))
        .andExpect(jsonPath("$.kind").value("PRODUCT"));
    mvc.perform(
            patch(ITEMS + "/{id}/status", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.active").value(false));
    mvc.perform(
            patch(ITEMS + "/{id}/status", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":true}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.active").value(true));
  }

  @Test
  void managesUnitsAndProtectsDefault() throws Exception {
    JsonNode unit =
        postJson(UNITS, "{\"code\":\" pack \",\"name\":\"Pack\",\"allowsFraction\":false}", 201);
    assertThat(unit.path("code").asText()).isEqualTo("PACK");
    postJson(UNITS, "{\"code\":\"PACK\",\"name\":\"Other\",\"allowsFraction\":false}", 409);
    long id = unit.path("id").asLong();
    mvc.perform(
            put(UNITS + "/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"PACK\",\"name\":\"Packet\",\"allowsFraction\":true}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Packet"));
    mvc.perform(
            patch(UNITS + "/{id}/status", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false}"))
        .andExpect(status().isOk());
    postJson(ITEMS, "{\"name\":\"No\",\"unitOfMeasureId\":" + id + "}", 400);
    JsonNode list =
        mapper.readTree(
            mvc.perform(get(UNITS).param("search", "UN"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    long defaultId = -1;
    for (JsonNode u : list.path("content"))
      if (u.path("code").asText().equals("UN")) defaultId = u.path("id").asLong();
    assertThat(defaultId).isPositive();
    mvc.perform(
            patch(UNITS + "/{id}/status", defaultId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void validatesManufacturerThroughPartner() throws Exception {
    JsonNode manufacturer =
        postJson(
            "/partners",
            "{\"name\":\"Maker\",\"personType\":\"LEGAL_ENTITY\",\"kinds\":[\"MANUFACTURER\"]}",
            201);
    long id = manufacturer.path("id").asLong();
    postJson(ITEMS, "{\"name\":\"Valid\",\"manufacturerId\":" + id + "}", 201);
    postJson(ITEMS, "{\"name\":\"Invalid\",\"manufacturerId\":9223372036854775807}", 400);
    mvc.perform(delete("/partners/{id}", id)).andExpect(status().isOk());
    postJson(ITEMS, "{\"name\":\"Inactive\",\"manufacturerId\":" + id + "}", 400);
  }

  @Test
  void historicalReferencesAndPredefinedUnits() throws Exception {
    JsonNode initial =
        mapper.readTree(
            mvc.perform(get(UNITS).param("size", "100"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    assertThat(initial.path("content").findValuesAsText("code"))
        .contains("UN", "KG", "G", "L", "ML", "M", "CM", "CX", "PAR", "H");
    JsonNode unit =
        postJson(
            UNITS, "{\"code\":\"HIST\",\"name\":\"Historical\",\"allowsFraction\":false}", 201);
    long unitId = unit.path("id").asLong();
    JsonNode item =
        postJson(ITEMS, "{\"name\":\"Historical item\",\"unitOfMeasureId\":" + unitId + "}", 201);
    mvc.perform(
            patch(UNITS + "/{id}/status", unitId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false}"))
        .andExpect(status().isOk());
    mvc.perform(
            put(ITEMS + "/{id}", item.path("id").asLong())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Still valid\",\"unitOfMeasureId\":" + unitId + "}"))
        .andExpect(status().isOk());
    mvc.perform(get(UNITS + "/{id}", unitId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.active").value(false));
    postJson(ITEMS, "{\"name\":\"Missing unit\",\"unitOfMeasureId\":9223372036854775807}", 400);
    JsonNode buyer =
        postJson(
            "/partners",
            "{\"name\":\"Buyer\",\"personType\":\"INDIVIDUAL\",\"kinds\":[\"BUYER\"]}",
            201);
    postJson(
        ITEMS,
        "{\"name\":\"Wrong role\",\"manufacturerId\":" + buyer.path("id").asLong() + "}",
        400);
  }

  @Test
  void concurrentDuplicateSkuAllowsOnlyOneRegistration() throws Exception {
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    try {
      Callable<Integer> attempt =
          () -> {
            start.await();
            return mvc.perform(
                    post(ITEMS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Concurrent\",\"sku\":\"CONCURRENT-SKU\"}"))
                .andReturn()
                .getResponse()
                .getStatus();
          };
      Future<Integer> first = pool.submit(attempt);
      Future<Integer> second = pool.submit(attempt);
      start.countDown();
      assertThat(
              java.util.List.of(first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(201, 409);
    } finally {
      pool.shutdownNow();
    }
  }
}
