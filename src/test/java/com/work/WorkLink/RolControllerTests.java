package com.work.WorkLink;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.work.WorkLink.Dto.RolInDto;
import com.work.WorkLink.Dto.RolOutDto;
import com.work.WorkLink.Dto.UserInDto;
import com.work.WorkLink.Dto.UserOutDto;
import com.work.WorkLink.controller.RolController;
import com.work.WorkLink.exception.RolNotFoundException;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.Rol;
import com.work.WorkLink.model.User;
import com.work.WorkLink.service.RolService;
import com.work.WorkLink.service.UserService;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RolController.class)
public class RolControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RolService rolService;

    @MockitoBean
    private ModelMapper modelMapper;

    @Autowired
    private ObjectMapper objectMapper;


    // GET 200 y 400
    @Test
    public void testGetAll200() throws Exception {
        List<RolOutDto> rol = List.of(
                new RolOutDto(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true),
                new RolOutDto(2L, "Empleado", "puesto de empleado", LocalDateTime.now(), LocalDateTime.now(),  1.0f, true)
        );

        when(rolService.findAll(any(), any(), any())).thenReturn(rol);


        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/rol")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<RolOutDto> rolListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(rolListResponse);
        assertEquals(2, rolListResponse.size());
        assertEquals("Encargado", rolListResponse.getFirst().getName());
        assertEquals("Empleado", rolListResponse.getLast().getName());
    }

    @Test
    public void testGetAllByName200() throws Exception {
        List<RolOutDto> rol = List.of(
                new RolOutDto(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true)
        );

        when(rolService.findAll(eq("Encargado"), any(), any())).thenReturn(rol);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/rol")
                        .queryParam("name", "Encargado")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<RolOutDto> rolListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(rolListResponse);
        assertEquals(1, rolListResponse.size());
        assertEquals("Encargado", rolListResponse.getFirst().getName());
    }

    @Test
    public void testGetAll400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.get("/rol")
                        .param("accessLevel", "zaragoza")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    // GetById 200, 400 y 404
    @Test
    public void testGetById200() throws Exception {
        RolOutDto rol = new RolOutDto(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true);

        when(rolService.findById(1L)).thenReturn(rol);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/rol/1")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        RolOutDto response = objectMapper.readValue(jsonResponse, RolOutDto.class);

        assertNotNull(response);
        assertEquals("Encargado", response.getName());
    }

    @Test
    public void testGetById400() throws Exception {
        RolOutDto rol = new RolOutDto(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true);

        when(rolService.findById(1L)).thenReturn(rol);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/rol/prueba")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest())
                .andReturn();

    }

    @Test
    public void testGetById404() throws Exception {

        when(rolService.findById(999L))
                .thenThrow(new RolNotFoundException("User not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/rol/999")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andReturn();

    }

    // POST 201, 400
    @Test
    public void testCreateRol201() throws Exception {
        RolInDto rol = new RolInDto(
                "Encargado",
                "puesto de encargado",
                LocalDateTime.now(),
                LocalDateTime.now(),
                5.0f,
                true);


        Rol savedRol = new Rol();
        savedRol.setId(1L);
        savedRol.setName("Encargado");
        savedRol.setDescription("puesto de encargado");
        savedRol.setUpdated(LocalDateTime.now());
        savedRol.setCreated(LocalDateTime.now());
        savedRol.setAccessLevel(5.0f);
        savedRol.setActive(true);



        when(rolService.addRol(any(RolInDto.class))).thenReturn(savedRol);

        mockMvc.perform(MockMvcRequestBuilders.post("/rol")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rol)))
                .andExpect(status().isCreated());
    }

    @Test
    public void testCreateRol400() throws Exception {
        RolInDto rol = new RolInDto(
                "",
                "puesto de encargado",
                LocalDateTime.now(),
                LocalDateTime.now(),
                5.0f,
                true);

        mockMvc.perform(MockMvcRequestBuilders.post("/rol")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rol)))
                .andExpect(status().isBadRequest());
    }

    // PUT 202, 400, 404

    @Test
    public void testModifyRol200() throws Exception {

        Long id = 1L;

        RolInDto rol = new RolInDto(
                "Encargado",
                "puesto de encargado",
                LocalDateTime.now(),
                LocalDateTime.now(),
                5.0f,
                true);

        Rol updated = new Rol();
        updated.setId(1L);
        updated.setName("Encargado");
        updated.setDescription("puesto de encargado");
        updated.setUpdated(LocalDateTime.now());
        updated.setCreated(LocalDateTime.now());
        updated.setAccessLevel(5.0f);
        updated.setActive(true);

        when(rolService.modify(eq(id), any(RolInDto.class))).thenReturn(updated);

        mockMvc.perform(MockMvcRequestBuilders.put("/rol/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rol))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    public void testModifyRol400() throws Exception {

        Long id = 1L;

        RolInDto rol = new RolInDto(
                "",
                "puesto de encargado",
                LocalDateTime.now(),
                LocalDateTime.now(),
                5.0f,
                true);

        mockMvc.perform(MockMvcRequestBuilders.put("/rol/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rol))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testModifyRol404() throws Exception {
        Long id = 999L;

        RolInDto rol = new RolInDto(
                "Encargado",
                "puesto de encargado",
                LocalDateTime.now(),
                LocalDateTime.now(),
                5.0f,
                true);

        when(rolService.modify(eq(id), any(RolInDto.class)))
                .thenThrow(new RolNotFoundException("Rol not found"));

        mockMvc.perform(MockMvcRequestBuilders.put("/rol/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rol))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // DELETE 200, 400, 404

    @Test
    public void testDeleteById204() throws Exception {
        Long id = 1L;

        doNothing().when(rolService).deleteRol(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/rol/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    public void testDeleteById400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.delete("/rol/prueba"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    public void testDeleteById404() throws Exception {
        Long id = 999L;

        doThrow(new RolNotFoundException("Rol not found"))
                .when(rolService).deleteRol(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/rol/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }
}

