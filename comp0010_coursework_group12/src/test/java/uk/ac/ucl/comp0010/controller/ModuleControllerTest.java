package uk.ac.ucl.comp0010.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.repository.ModuleRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class ModuleControllerTest {

  private static final Logger log = LoggerFactory.getLogger(ModuleControllerTest.class);
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ModuleRepository moduleRepository;

  @Autowired
  private ObjectMapper objectMapper;

  private Module testModule;

  private final String testModuleCode = "COMP0010";
  @BeforeEach
  void setUp() {
    moduleRepository.deleteAll();
    testModule = new Module("SWE", testModuleCode, true);

    moduleRepository.save(testModule);
  }

  @AfterEach
  void tearDown() {
    moduleRepository.deleteAll();
  }

  @Test
  void testGetModuleById_SdrEndpoint() throws Exception {
    mockMvc.perform(get("/sdr/modules/" + testModuleCode)) // 4. 使用 String ID
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name", is("SWE")))
        .andExpect(jsonPath("$.mnc", is(true)));
  }

  @Test
  void testGetAllModules_SdrEndpoint() throws Exception {
    mockMvc.perform(get("/sdr/modules"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$._embedded.modules[0].name", is("SWE")));
  }

  @Test
  void testCreateModule_SdrEndpoint_HappyPath() throws Exception {
    Module newModule = new Module("Algebra", "MATH0014", false);
    String moduleJson = objectMapper.writeValueAsString(newModule);

    mockMvc.perform(post("/sdr/modules")
            .contentType(MediaType.APPLICATION_JSON)
            .content(moduleJson))
        .andExpect(status().isCreated()) // http 201
        .andExpect(jsonPath("$.code", is("MATH0014")));
  }

  @Test
  void testDeleteModule_SdrEndpoint() throws Exception {
    mockMvc.perform(delete("/sdr/modules/" + testModuleCode))
        .andExpect(status().isNoContent()); // http 204

    // check whether repo delete such module
    assertFalse(moduleRepository.findById(testModuleCode).isPresent());
  }

  @Test
  void testCreateModule_FailsWhenCodeIsNull() throws Exception {
    Map<String, Object> badModule = new HashMap<>();
    badModule.put("code", null);
    badModule.put("name", "Test Module");
    badModule.put("mnc", false);

    String moduleJson = objectMapper.writeValueAsString(badModule);

    mockMvc.perform(post("/sdr/modules")
            .contentType(MediaType.APPLICATION_JSON)
            .content(moduleJson))
        .andExpect(status().isBadRequest()) // http 400
        .andExpect(content().string(containsString(
            "Module code is required and cannot be null or empty.")));
  }

  @Test
  void testCreateModule_FailsWhenCodeAlreadyExists() throws Exception {
    Map<String, Object> badModule = new HashMap<>();
    badModule.put("code", testModuleCode);
    badModule.put("name", "Duplicate Module");
    badModule.put("mnc", false);

    String moduleJson = objectMapper.writeValueAsString(badModule);

    mockMvc.perform(post("/sdr/modules")
            .contentType(MediaType.APPLICATION_JSON)
            .content(moduleJson))
        .andExpect(status().isBadRequest()) // 400
        .andExpect(content().string(containsString(
            "Module code " + testModuleCode + " already exists.")));
  }




}
