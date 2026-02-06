package com.work.WorkLink;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.work.WorkLink.Dto.*;
import com.work.WorkLink.controller.TurnController;
import com.work.WorkLink.exception.RolNotFoundException;
import com.work.WorkLink.exception.TurnsNotFoundException;
import com.work.WorkLink.model.Rol;
import com.work.WorkLink.model.Turns;
import com.work.WorkLink.service.RolService;
import com.work.WorkLink.service.TurnService;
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
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TurnController.class)
public class TurnControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TurnService turnService;

    @MockitoBean
    private ModelMapper modelMapper;

    @Autowired
    private ObjectMapper objectMapper;


    // GET 200 y 400
    @Test
    public void testGetAll200() throws Exception {
        List<TurnOutDto> turn = List.of(
                new TurnOutDto(1L,"Mañanas", "turno de mañanas", LocalTime.now(), LocalTime.now(),  10.0f, false),
                new TurnOutDto(2L,"Noches", "turno de noches", LocalTime.now(), LocalTime.now(),  14.0f, true)
        );

        when(turnService.findAll(any(), any(), any())).thenReturn(turn);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/turns")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<RolOutDto> turnListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(turnListResponse);
        assertEquals(2, turnListResponse.size());
        assertEquals("Mañanas", turnListResponse.getFirst().getName());
        assertEquals("Noches", turnListResponse.getLast().getName());
    }

    @Test
    public void testGetAllByPriceHour200() throws Exception {
        List<TurnOutDto> turn = List.of(
                new TurnOutDto(1L,"Mañanas", "turno de mañanas", LocalTime.now(), LocalTime.now(),  10.0f, false)
        );

        when(turnService.findAll(any(), eq(10.0f), any())).thenReturn(turn);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/turns")
                        .queryParam("priceHour", "10.0")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<TurnOutDto> turnListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(turnListResponse);
        assertEquals(1, turnListResponse.size());
        assertEquals("Mañanas", turnListResponse.getFirst().getName());
    }

    @Test
    public void testGetAll400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.get("/turns")
                        .param("priceHour", "Zaragoza")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    // GetById 200, 400 y 404
    @Test
    public void testGetById200() throws Exception {
        TurnOutDto turn = new TurnOutDto(1L,"Mañanas", "turno de mañanas", LocalTime.now(), LocalTime.now(),  10.0f, false);


        when(turnService.findById(1L)).thenReturn(turn);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/turns/1")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        TurnOutDto response = objectMapper.readValue(jsonResponse, TurnOutDto.class);

        assertNotNull(response);
        assertEquals("Mañanas", response.getName());
    }

    @Test
    public void testGetById400() throws Exception {
        TurnOutDto turn = new TurnOutDto(1L,"Mañanas", "turno de mañanas", LocalTime.now(), LocalTime.now(),  10.0f, false);

        when(turnService.findById(1L)).thenReturn(turn);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/turns/prueba")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest())
                .andReturn();

    }

    @Test
    public void testGetById404() throws Exception {

        when(turnService.findById(999L))
                .thenThrow(new TurnsNotFoundException("Turn not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/turns/999")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andReturn();

    }

    // POST 201, 400
    @Test
    public void testCreateTurn201() throws Exception {
        TurnInDto turn = new TurnInDto(
                "Mañanas",
                "turno de mañanas",
                LocalTime.now(),
                LocalTime.now(),
                10.0f,
                false);

        Turns savedTurn = new Turns();
        savedTurn.setId(1L);
        savedTurn.setName("Mañanas");
        savedTurn.setDescription("turno de mañanas");
        savedTurn.setWorkStart(LocalTime.now());
        savedTurn.setWorkEnd(LocalTime.now());
        savedTurn.setPriceHour(10.0f);
        savedTurn.setNights(true);



        when(turnService.addTurn(any(TurnInDto.class))).thenReturn(savedTurn);

        mockMvc.perform(MockMvcRequestBuilders.post("/turns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn)))
                .andExpect(status().isCreated());
    }

    @Test
    public void testCreateTurn400() throws Exception {
        TurnInDto turn = new TurnInDto(
                "",
                "turno de mañanas",
                LocalTime.now(),
                LocalTime.now(),
                10.0f,
                false);

        mockMvc.perform(MockMvcRequestBuilders.post("/turns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn)))
                .andExpect(status().isBadRequest());
    }

    // PUT 202, 400, 404

    @Test
    public void testModifyTurn200() throws Exception {

        Long id = 1L;

        TurnInDto turn = new TurnInDto(
                "Mañanas",
                "turno de mañanas",
                LocalTime.now(),
                LocalTime.now(),
                10.0f,
                false);

        Turns updated = new Turns();
        updated.setId(1L);
        updated.setName("Mañanas");
        updated.setDescription("turno de mañanas");
        updated.setWorkStart(LocalTime.now());
        updated.setWorkEnd(LocalTime.now());
        updated.setPriceHour(10.0f);
        updated.setNights(true);

        when(turnService.modify(eq(id), any(TurnInDto.class))).thenReturn(updated);

        mockMvc.perform(MockMvcRequestBuilders.put("/turns/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    public void testModifyTurn400() throws Exception {

        Long id = 1L;

        TurnInDto turn = new TurnInDto(
                "",
                "turno de mañanas",
                LocalTime.now(),
                LocalTime.now(),
                10.0f,
                false);

        mockMvc.perform(MockMvcRequestBuilders.put("/turns/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testModifyTurn404() throws Exception {
        Long id = 999L;

        TurnInDto turn = new TurnInDto(
                "Mañanas",
                "turno de mañanas",
                LocalTime.now(),
                LocalTime.now(),
                10.0f,
                false);

        when(turnService.modify(eq(id), any(TurnInDto.class)))
                .thenThrow(new TurnsNotFoundException("Turn not found"));

        mockMvc.perform(MockMvcRequestBuilders.put("/turns/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

    }

    // DELETE 200, 400, 404

    @Test
    public void testDeleteById204() throws Exception {
        Long id = 1L;

        doNothing().when(turnService).deleteTurn(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/turns/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    public void testDeleteById400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.delete("/turns/prueba"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    public void testDeleteById404() throws Exception {
        Long id = 999L;

        doThrow(new TurnsNotFoundException("Turn not found"))
                .when(turnService).deleteTurn(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/turns/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }
}
