package org.example.insuranceapp.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.IBuildingService;
import org.example.insuranceapp.util.BuildingTestDataFactory;
import org.example.insuranceapp.web.controller.BuildingController;
import org.example.insuranceapp.web.dto.building.BuildingRequestDTO;
import org.example.insuranceapp.web.dto.building.BuildingResponseDTO;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(CustomExceptionHandler.class)
@WebMvcTest(BuildingController.class)
class BuildingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private IBuildingService buildingService;

    private String createRequestBody(Long cityId, String street, String number, Integer constructionYear, String buildingType, Integer floors,
                                     Double surfaceArea,
                                     Double insuredValue,
                                     List<String> riskIndicators) throws JsonProcessingException {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("cityId", cityId);
        body.put("street", street);
        body.put("number", number);
        body.put("constructionYear", constructionYear);
        body.put("buildingType", buildingType);
        body.put("floors", floors);
        body.put("surfaceArea", surfaceArea);
        body.put("insuredValue", insuredValue);
        body.put("riskIndicators", riskIndicators);
        return objectMapper.writeValueAsString(body);
    }

    // ================= GET LIST =================

    @Tag("get")
    @Test
    void getBuildingsForClient_shouldReturn200() throws Exception {
        Long clientId = 1L;
        BuildingResponseDTO response = BuildingTestDataFactory.aBuildingResponse(10L, clientId);
        Page<BuildingResponseDTO> page = new PageImpl<>(List.of(response), PageRequest.of(0, 20), 1);

        when(buildingService.getBuildingsForClient(eq(clientId), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/brokers/clients/{clientId}/buildings", clientId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].street").value("Strada Principala"));

        verify(buildingService).getBuildingsForClient(eq(clientId), any(Pageable.class));
        verifyNoMoreInteractions(buildingService);
    }

    @Tag("get")
    @Test
    void getBuildingsForClient_shouldRespectPageableParams() throws Exception {
        Long clientId = 1L;
        when(buildingService.getBuildingsForClient(eq(clientId), any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/brokers/clients/{clientId}/buildings", clientId).param("page", "2")
                .param("size", "5")
                .param("sort", "id,desc")).andExpect(status().isOk());

        verify(buildingService).getBuildingsForClient(eq(clientId), argThat(p ->
                p.getPageNumber() == 2
                        && p.getPageSize() == 5
                        && p.getSort().getOrderFor("id") != null
                        && p.getSort().getOrderFor("id").isDescending()
        ));
    }

    // ================= GET DETAILS =================

    @Tag("get")
    @Test
    void getBuildingDetails_shouldReturn200() throws Exception {
        Long buildingId = 10L;
        BuildingResponseDTO response = BuildingTestDataFactory.aBuildingResponse(buildingId, 1L);

        when(buildingService.getBuilding(buildingId)).thenReturn(response);

        mockMvc.perform(get("/brokers/buildings/{buildingId}", buildingId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.cityName").value("Cluj-Napoca"))
                .andExpect(jsonPath("$.countryName").value("Romania"));

        verify(buildingService).getBuilding(buildingId);
        verifyNoMoreInteractions(buildingService);
    }

    @Tag("get")
    @Test
    void getBuildingDetails_shouldReturn404_whenBuildingNotFound() throws Exception {
        Long buildingId = 999L;
        when(buildingService.getBuilding(buildingId)).thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.BUILDING_NOT_FOUND))));

        mockMvc.perform(get("/brokers/buildings/{buildingId}", buildingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].code").value("BUILDING_NOT_FOUND"));

        verify(buildingService).getBuilding(buildingId);
    }

    // ================= CREATE =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createBuilding_shouldReturn201() throws Exception {
        Long clientId = 1L;
        String requestBody = createRequestBody(10L, "Strada Principala", "12A", 2005, "RESIDENTIAL",
                2,
                120.5,
                150000.0,
                List.of("FIRE_RISK", "EARTHQUAKE_ZONE")
        );

        BuildingResponseDTO response = BuildingTestDataFactory.aBuildingResponse(10L, clientId);
        when(buildingService.createBuilding(eq(clientId), any(BuildingRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/brokers/clients/{clientId}/buildings", clientId).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.buildingType").value("RESIDENTIAL"));

        verify(buildingService).createBuilding(eq(clientId), any(BuildingRequestDTO.class));
        verifyNoMoreInteractions(buildingService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBuilding_shouldReturn400_whenCityIdIsNull() throws Exception {
        String requestBody = createRequestBody(null, "Strada Principala", "12A", 2005, "RESIDENTIAL",
                2,
                120.5,
                150000.0,
                List.of("FIRE_RISK")
        );

        mockMvc.perform(post("/brokers/clients/{clientId}/buildings", 1L).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("cityId"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(buildingService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBuilding_shouldReturn400_whenStreetIsNull() throws Exception {
        String requestBody = createRequestBody(10L, null, "12A", 2005, "RESIDENTIAL", 2, 120.5,
                150000.0,
                List.of("FIRE_RISK")
        );

        mockMvc.perform(post("/brokers/clients/{clientId}/buildings", 1L).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("street"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(buildingService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBuilding_shouldReturn400_whenBuildingTypeIsNull() throws Exception {
        String requestBody = createRequestBody(10L, "Strada Principala", "12A", 2005, null, 2,
                120.5,
                150000.0,
                List.of("FIRE_RISK")
        );

        mockMvc.perform(post("/brokers/clients/{clientId}/buildings", 1L).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("buildingType"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(buildingService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBuilding_shouldReturn400_whenSurfaceAreaIsNull() throws Exception {
        String requestBody = createRequestBody(10L, "Strada Principala", "12A", 2005, "RESIDENTIAL", 2,
                null,
                150000.0,
                List.of("FIRE_RISK")
        );

        mockMvc.perform(post("/brokers/clients/{clientId}/buildings", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("surfaceArea"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(buildingService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBuilding_shouldReturn400_whenInsuredValueIsNull() throws Exception {
        String requestBody = createRequestBody(10L, "Strada Principala", "12A", 2005, "RESIDENTIAL", 2, 120.5,
                null,
                List.of("FIRE_RISK")
        );

        mockMvc.perform(post("/brokers/clients/{clientId}/buildings", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("insuredValue"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(buildingService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBuilding_shouldReturn400_whenBuildingTypeInvalidEnum() throws Exception {
        String requestBody = createRequestBody(10L, "Strada Principala", "12A", 2005, "CASTLE", 2,
                120.5,
                150000.0,
                List.of("FIRE_RISK")
        );

        mockMvc.perform(post("/brokers/clients/{clientId}/buildings", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(buildingService);
    }

    // ================= UPDATE =================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateBuilding_shouldReturn200() throws Exception {
        Long buildingId = 10L;
        String requestBody = createRequestBody(10L, "Strada Principala", "12A", 2005, "RESIDENTIAL", 2,
                120.5,
                150000.0,
                List.of("FIRE_RISK")
        );

        when(buildingService.updateBuilding(eq(buildingId), any(BuildingRequestDTO.class)))
                .thenReturn(BuildingTestDataFactory.aBuildingResponse(buildingId, 1L));

        mockMvc.perform(put("/brokers/buildings/{buildingId}", buildingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());

        verify(buildingService).updateBuilding(eq(buildingId), any(BuildingRequestDTO.class));
        verifyNoMoreInteractions(buildingService);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateBuilding_shouldReturn400_whenStreetBlank() throws Exception {
        Long buildingId = 10L;
        String requestBody = createRequestBody(10L, "   ", "12A", 2005, "RESIDENTIAL", 2, 120.5,
                150000.0,
                List.of("FIRE_RISK")
        );

        mockMvc.perform(put("/brokers/buildings/{buildingId}", buildingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("street"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(buildingService);
    }

    @Tag("update")
    @Test
    void updateBuilding_shouldReturn404_whenNotFound() throws Exception {
        Long buildingId = 999L;
        String requestBody = createRequestBody(10L, "Strada Principala", "12A", 2005, "RESIDENTIAL", 2,
                120.5,
                150000.0,
                List.of("FIRE_RISK")
        );

        when(buildingService.updateBuilding(eq(buildingId), any(BuildingRequestDTO.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.BUILDING_NOT_FOUND))));

        mockMvc.perform(put("/brokers/buildings/{buildingId}", buildingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].code").value("BUILDING_NOT_FOUND"));

        verify(buildingService).updateBuilding(eq(buildingId), any(BuildingRequestDTO.class));
    }
}
