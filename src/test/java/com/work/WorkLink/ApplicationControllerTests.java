package com.work.WorkLink;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.work.WorkLink.Dto.ApplicationInDto;
import com.work.WorkLink.Dto.ApplicationOutDto;
import com.work.WorkLink.controller.ApplicationController;
import com.work.WorkLink.exception.ApplicationNotFoundException;
import com.work.WorkLink.model.Application;
import com.work.WorkLink.model.User;
import com.work.WorkLink.service.ApplicationService;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(ApplicationController.class)
public class ApplicationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService applicationService;

    @MockitoBean
    private ModelMapper modelMapper;

    @Autowired
    private ObjectMapper objectMapper;


    // GET 200 y 400
    @Test
    public void testGetAll200() throws Exception {
        List<ApplicationOutDto> application = List.of(
                new ApplicationOutDto(1L, "Vacaciones", "pendiente", 0, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), false, LocalDateTime.now() , 1L, 2L),
                new ApplicationOutDto(2L, "Bolsa de horas", "pendiente", 4.0f, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), true, LocalDateTime.now(), 1L, 2L)
        );

        when(applicationService.findAll(any(), any(), any())).thenReturn(application);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/application")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<ApplicationOutDto> applicationListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(applicationListResponse);
        assertEquals(2, applicationListResponse.size());
        assertEquals("Vacaciones", applicationListResponse.getFirst().getType());
        assertEquals("Bolsa de horas", applicationListResponse.getLast().getType());
    }

    @Test
    public void testGetAllByType200() throws Exception {
        List<ApplicationOutDto> application = List.of(
                new ApplicationOutDto(1L, "Vacaciones", "pendiente", 0, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), false, LocalDateTime.now() , 1L, 2L));

        when(applicationService.findAll(eq("Vacaciones"), any(), any())).thenReturn(application);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/application")
                        .queryParam("type", "Vacaciones")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<ApplicationOutDto> applicationListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(applicationListResponse);
        assertEquals(1, applicationListResponse.size());
        assertEquals("Vacaciones", applicationListResponse.getFirst().getType());
    }

    @Test
    public void testGetAll400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.get("/application")
                        .param("urgent", "zaragoza")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    // GetById 200, 400 y 404
    @Test
    public void testGetById200() throws Exception {
        ApplicationOutDto app = new ApplicationOutDto(1L, "Vacaciones", "pendiente", 0, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), false, LocalDateTime.now() , 1L, 2L);

        when(applicationService.findById(1L)).thenReturn(app);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/application/1")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        ApplicationOutDto response = objectMapper.readValue(jsonResponse, ApplicationOutDto.class);

        assertNotNull(response);
        assertEquals("Vacaciones", response.getType());
    }

    @Test
    public void testGetById400() throws Exception {
        ApplicationOutDto app = new ApplicationOutDto(1L, "Vacaciones", "pendiente", 0, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), false, LocalDateTime.now() , 1L, 2L);

        when(applicationService.findById(1L)).thenReturn(app);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/application/prueba")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest())
                .andReturn();

    }

    @Test
    public void testGetById404() throws Exception {

        when(applicationService.findById(999L))
                .thenThrow(new ApplicationNotFoundException("Application not found"));

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/application/999")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andReturn();

    }

    // POST 201, 400
    @Test
    public void testCreateApplication201() throws Exception {
        ApplicationInDto app = new ApplicationInDto(
                "Vacaciones",
                "pendiente",
                0,
                LocalTime.now(),
                LocalTime.now(),
                false,
                1L,
                2L);

        Application savedApp = new Application();
        savedApp.setId(1L);
        savedApp.setType("Vacaciones");
        savedApp.setStatus("pendiente");
        savedApp.setHoursRequested(0);
        savedApp.setUrgent(false);

        User user = new User();
        user.setId(1L);
        savedApp.setUser(user);

        User resolver = new User();
        resolver.setId(2L);
        savedApp.setResolver(resolver);

        when(applicationService.addApp(any(ApplicationInDto.class))).thenReturn(savedApp);

        mockMvc.perform(MockMvcRequestBuilders.post("/application")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.type").value("Vacaciones"))
                .andExpect(jsonPath("$.status").value("pendiente"))
                .andExpect(jsonPath("$.urgent").value(false))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.resolver.id").value(2));
    }

    @Test
    public void testCreateApplication400() throws Exception {
        ApplicationInDto app = new ApplicationInDto(
                "",
                "pendiente",
                0,
                LocalTime.now(),
                LocalTime.now(),
                false,
                1L,
                2L);

        mockMvc.perform(MockMvcRequestBuilders.post("/application")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app)))
                .andExpect(status().isBadRequest());
    }

    // PUT 202, 400, 404

    @Test
    public void testModifyApplication200() throws Exception {
        Long id = 1L;
        ApplicationInDto app = new ApplicationInDto(
                "Vacaciones",
                "pendiente",
                0,
                LocalTime.now(),
                LocalTime.now(),
                false,
                1L,
                2L);

        Application updated = new Application();
        updated.setId(1L);
        updated.setType("Permiso no retribuido");
        updated.setStatus("pendiente");
        updated.setHoursRequested(0);
        updated.setUrgent(false);
        User user = new User();
        user.setId(1L);
        updated.setUser(user);
        User resolver = new User();
        resolver.setId(2L);
        updated.setResolver(resolver);

        when(applicationService.modify(eq(id), any(ApplicationInDto.class))).thenReturn(updated);

        mockMvc.perform(MockMvcRequestBuilders.put("/application/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.type").value("Permiso no retribuido"))
                .andExpect(jsonPath("$.status").value("pendiente"))
                .andExpect(jsonPath("$.urgent").value(false))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.resolver.id").value(2));
    }

    @Test
    public void testModifyApplication400() throws Exception {
        Long id = 1L;

        ApplicationInDto app = new ApplicationInDto(
                "",
                "pendiente",
                0,
                LocalTime.now(),
                LocalTime.now(),
                false,
                1L,
                2L);

        mockMvc.perform(MockMvcRequestBuilders.put("/application/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testModifyApplication404() throws Exception {
        Long id = 999L;

        ApplicationInDto app = new ApplicationInDto(
                "Vacaciones",
                "pendiente",
                0,
                LocalTime.now(),
                LocalTime.now(),
                false,
                1L,
                2L);

        when(applicationService.modify(eq(id), any(ApplicationInDto.class)))
                .thenThrow(new ApplicationNotFoundException("Application not found"));

        mockMvc.perform(MockMvcRequestBuilders.put("/application/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // DELETE 200, 400, 404

    @Test
    public void testDeleteById204() throws Exception {
        Long id = 1L;

        doNothing().when(applicationService).deleteApp(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/application/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    public void testDeleteById400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.delete("/application/prueba"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    public void testDeleteById404() throws Exception {
        Long id = 999L;

        doThrow(new ApplicationNotFoundException("Application not found"))
                .when(applicationService).deleteApp(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/application/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }
}

