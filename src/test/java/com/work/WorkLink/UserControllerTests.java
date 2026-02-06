package com.work.WorkLink;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.work.WorkLink.Dto.UserInDto;
import com.work.WorkLink.Dto.UserOutDto;
import com.work.WorkLink.controller.UserController;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.User;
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
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(controllers = UserController.class)
@org.springframework.test.context.ContextConfiguration(classes = com.work.WorkLink.WorkLinkApplication.class)
public class UserControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private ModelMapper modelMapper;

    @Autowired
    private ObjectMapper objectMapper;


    // GET 200 y 400
    @Test
    public void testGetAll200() throws Exception {
        List<UserOutDto> user = List.of(
                new UserOutDto(1L, "paco", "paco@gmail.com", "1234", "123456789", 12, true, 2L),
                new UserOutDto(2L, "pedro", "pedro@gmail.com", "1234", "123456789", 12, true, 1L)
        );

        when(userService.findAll("", "", null)).thenReturn(user);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/users")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<UserOutDto> userListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(userListResponse);
        assertEquals(2, userListResponse.size());
        assertEquals("paco", userListResponse.getFirst().getName());
        assertEquals("pedro", userListResponse.getLast().getName());
    }

    @Test
    public void testGetAllByEmail200() throws Exception {
        List<UserOutDto> user = List.of(
                new UserOutDto(1L, "paco", "paco@gmail.com", "1234", "123456789", 12, true, 2L)

        );

        when(userService.findAll("paco@gmail.com", "", null)).thenReturn(user);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/users")
                        .queryParam("email", "paco@gmail.com")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<UserOutDto> userListResponse = objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });

        assertNotNull(userListResponse);
        assertEquals(1, userListResponse.size());
        assertEquals("paco@gmail.com", userListResponse.getFirst().getEmail());
    }

    @Test
    public void testGetAll400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.get("/users")
                        .param("active", "zaragoza")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest());
    }

    // GetById 200, 400 y 404
    @Test
    public void testGetById200() throws Exception {
        UserOutDto user = new UserOutDto(1L, "paco", "paco@gmail.com", "1234", "123456789", 12, true, 2L);

        when(userService.findById(1L)).thenReturn(user);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/users/1")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        UserOutDto response = objectMapper.readValue(jsonResponse, UserOutDto.class);

        assertNotNull(response);
        assertEquals("paco", response.getName());
    }

    @Test
    public void testGetById400() throws Exception {
        UserOutDto user = new UserOutDto(1L, "paco", "paco@gmail.com", "1234", "123456789", 12, true, 2L);

        when(userService.findById(1L)).thenReturn(user);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/users/prueba")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest())
                .andReturn();

    }

    @Test
    public void testGetById404() throws Exception {

        when(userService.findById(999L))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/users/999")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andReturn();

    }

    // POST 201, 400
    @Test
    public void testCreateUser201() throws Exception {
        UserInDto user = new UserInDto("Paco",
                "paco@gmail.com",
                "1234",
                "123456789",
                12,
                true,
                2L);

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("Paco");
        savedUser.setEmail("paco@gmail.com");
        savedUser.setPassword("1234");
        savedUser.setPhone("123456789");
        savedUser.setHoursBalance(12f);
        savedUser.setActive(true);

        when(userService.addUser(any(UserInDto.class))).thenReturn(savedUser);

        mockMvc.perform(MockMvcRequestBuilders.post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated());
    }

    @Test
    public void testCreateUser400() throws Exception {
        UserInDto user = new UserInDto("Paco",
                "",
                "1234",
                "123456789",
                12,
                true,
                2L);

        mockMvc.perform(MockMvcRequestBuilders.post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest());
    }

    // PUT 202, 400, 404
    @Test
    public void testModifyUser200() throws Exception {

        Long id = 1L;

        UserInDto user = new UserInDto("Paco",
                "paco@gmail.com",
                "1234",
                "123456789",
                12,
                true,
                2L);

        User update = new User();
        update.setId(1L);
        update.setName("Paco Nuevo");
        update.setEmail("paco@gmail.com");
        update.setPassword("1234");
        update.setPhone("123456789");
        update.setHoursBalance(12f);
        update.setActive(true);

        when(userService.modify(eq(id), any(UserInDto.class))).thenReturn(update);

        mockMvc.perform(MockMvcRequestBuilders.put("/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    public void testModifyUser400() throws Exception {

        Long id = 1L;

        UserInDto user = new UserInDto("Paco",
                "",
                "1234",
                "123456789",
                12,
                true,
                2L);

        mockMvc.perform(MockMvcRequestBuilders.put("/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testModifyUser404() throws Exception {
        Long id = 999L;

        UserInDto user = new UserInDto(
                "Paco",
                "paco@gmail.com",
                "1234",
                "123456789",
                12,
                true,
                2L
        );

        when(userService.modify(eq(id), any(UserInDto.class)))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(MockMvcRequestBuilders.put("/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // DELETE 200, 400, 404

    @Test
    public void testDeleteById204() throws Exception {
        Long id = 1L;

        doNothing().when(userService).deleteUser(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteById400() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/prueba"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testDeleteById404() throws Exception {
        Long id = 999L;

        doThrow(new UserNotFoundException("User not found"))
                .when(userService).deleteUser(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/{id}", id))
                .andExpect(status().isNotFound());
    }

}
