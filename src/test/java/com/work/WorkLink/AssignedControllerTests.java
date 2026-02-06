package com.work.WorkLink;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.work.WorkLink.Dto.AssignedInDto;
import com.work.WorkLink.Dto.AssignedOutDto;
import com.work.WorkLink.controller.AssignedController;
import com.work.WorkLink.controller.UserController;
import com.work.WorkLink.exception.ApplicationNotFoundException;
import com.work.WorkLink.exception.TurnAssignedNotFoundException;
import com.work.WorkLink.model.TurnAssigned;
import com.work.WorkLink.model.Turns;
import com.work.WorkLink.model.User;
import com.work.WorkLink.service.AssignedService;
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

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AssignedController.class)
public class AssignedControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssignedService assignedService;

    @MockitoBean
    private ModelMapper modelMapper;

    @Autowired
    private ObjectMapper objectMapper;


    // GET 200 y 400
    @Test
    public void testGetAll200() throws Exception {
        List<AssignedOutDto> assigned = List.of(
                new AssignedOutDto(1L, "Turno de Mañanas asignado", LocalDate.now(), 8.0f, false, 1L, 2L),
                new AssignedOutDto(2L, "Turno de Noches asignado", LocalDate.now(), 12.0f, false, 1L, 2L)
        );

        when(assignedService.findAll(null, null, null)).thenReturn(assigned);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/assigned")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<AssignedOutDto> assignedListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(assignedListResponse);
        assertEquals(2, assignedListResponse.size());
        assertEquals("Turno de Mañanas asignado", assignedListResponse.getFirst().getComments());
        assertEquals("Turno de Noches asignado", assignedListResponse.getLast().getComments());
    }

    @Test
    public void testGetAllByComments200() throws Exception {
        List<AssignedOutDto> assigned = List.of(
                new AssignedOutDto(1L, "Turno de Mañanas asignado", LocalDate.now(), 8.0f, false, 1L, 2L));
        when(assignedService.findAll("Turno de Mañanas asignado", null, null)).thenReturn(assigned);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/assigned")
                        .queryParam("comments", "Turno de Mañanas asignado")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<AssignedOutDto> assignedListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(assignedListResponse);
        assertEquals(1, assignedListResponse.size());
        assertEquals("Turno de Mañanas asignado", assignedListResponse.getFirst().getComments());
    }

    @Test
    public void testGetAll400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.get("/assigned")
                        .param("confirmed", "zaragoza")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    // GetById 200, 400 y 404
    @Test
    public void testGetById200() throws Exception {
        AssignedOutDto assigned = new AssignedOutDto(1L, "Turno de Mañanas asignado", LocalDate.now(), 8.0f, false, 1L, 2L);

        when(assignedService.findById(1L)).thenReturn(assigned);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/assigned/1")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        AssignedOutDto response = objectMapper.readValue(jsonResponse, AssignedOutDto.class);

        assertNotNull(response);
        assertEquals("Turno de Mañanas asignado", response.getComments());
    }

    @Test
    public void testGetById400() throws Exception {
        AssignedOutDto assigned = new AssignedOutDto(1L, "Turno de Mañanas asignado", LocalDate.now(), 8.0f, false, 1L, 2L);

        when(assignedService.findById(1L)).thenReturn(assigned);

        mockMvc.perform(MockMvcRequestBuilders.get("/assigned/prueba")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest())
                .andReturn();

    }

    @Test
    public void testGetById404() throws Exception {

        when(assignedService.findById(999L))
                .thenThrow(new TurnAssignedNotFoundException("Turn Assigned not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/assigned/999")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andReturn();

    }

    // POST 201, 400
    @Test
    public void testCreateAssigned201() throws Exception {

        LocalDate today = LocalDate.now();

        AssignedInDto assigned = new AssignedInDto(
                "Turno de Mañanas asignado",
                today,
                8.0f,
                false,
                1L,
                2L);


        TurnAssigned savedAssigned = new TurnAssigned();
        savedAssigned.setId(1L);
        savedAssigned.setComments("Turno de Mañanas asignado");
        savedAssigned.setDate(today);
        savedAssigned.setTurnCost(8.0f);
        savedAssigned.setConfirmed(false);

        User user = new User();
        user.setId(1L);
        savedAssigned.setUser(user);

        Turns turn = new Turns();
        turn.setId(2L);
        savedAssigned.setTurn(turn);

        when(assignedService.addAssigned(any(AssignedInDto.class))).thenReturn(savedAssigned);

        mockMvc.perform(MockMvcRequestBuilders.post("/assigned")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assigned)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.comments").value("Turno de Mañanas asignado"))
                .andExpect(jsonPath("$.date").value(today.toString()))
                .andExpect(jsonPath("$.turnCost").value(8))
                .andExpect(jsonPath("$.confirmed").value(false))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.turn.id").value(2));
    }

    @Test
    public void testCreateAssigned400() throws Exception {
        LocalDate today = LocalDate.now();

        AssignedInDto assigned = new AssignedInDto(
                "",
                today,
                8.0f,
                false,
                1L,
                2L);

        mockMvc.perform(MockMvcRequestBuilders.post("/assigned")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assigned)))
                .andExpect(status().isBadRequest());
    }

    // PUT 202, 400, 404

    @Test
    public void testModifyAssigned200() throws Exception {
        Long id = 1L;
        LocalDate today = LocalDate.now();

        AssignedInDto assigned = new AssignedInDto(
                "Turno de Mañanas asignado",
                today,
                8.0f,
                false,
                1L,
                2L);

        TurnAssigned updated = new TurnAssigned();
        updated.setId(1L);
        updated.setComments("Turno de Mañanas asignado");
        updated.setTurnCost(8.0f);
        updated.setConfirmed(false);

        User user = new User();
        user.setId(1L);
        updated.setUser(user);

        Turns turn = new Turns();
        turn.setId(2L);
        updated.setTurn(turn);

        when(assignedService.modify(eq(id), any(AssignedInDto.class))).thenReturn(updated);

        mockMvc.perform(MockMvcRequestBuilders.put("/assigned/{id}",id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assigned)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.comments").value("Turno de Mañanas asignado"))
                .andExpect(jsonPath("$.turnCost").value(8))
                .andExpect(jsonPath("$.confirmed").value(false))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.turn.id").value(2));
    }

    @Test
    public void testModifyAssigned400() throws Exception {
        Long id = 1L;
        LocalDate today = LocalDate.now();

        AssignedInDto assigned = new AssignedInDto(
                "",
                today,
                8.0f,
                false,
                1L,
                2L);

        mockMvc.perform(MockMvcRequestBuilders.put("/assigned/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assigned))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testModifyAssigned404() throws Exception {
        Long id = 999L;
        LocalDate today = LocalDate.now();

        AssignedInDto assigned = new AssignedInDto(
                "Turno de Mañanas asignado",
                today,
                8.0f,
                false,
                1L,
                2L);

        when(assignedService.modify(eq(id), any(AssignedInDto.class)))
                .thenThrow(new TurnAssignedNotFoundException("Turn Assigned not found"));

        mockMvc.perform(MockMvcRequestBuilders.put("/assigned/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assigned))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // DELETE 200, 400, 404

    @Test
    public void testDeleteById204() throws Exception {
        Long id = 1L;

        doNothing().when(assignedService).deleteAssigned(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/assigned/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    public void testDeleteById400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.delete("/assigned/prueba"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    public void testDeleteById404() throws Exception {
        Long id = 999L;

        doThrow(new TurnAssignedNotFoundException("Application not found"))
                .when(assignedService).deleteAssigned(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/assigned/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }
}

