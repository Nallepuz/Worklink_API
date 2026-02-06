package com.work.WorkLink;

import com.work.WorkLink.Dto.RolInDto;
import com.work.WorkLink.Dto.RolOutDto;
import com.work.WorkLink.Dto.UserInDto;
import com.work.WorkLink.Dto.UserOutDto;
import com.work.WorkLink.exception.RolNotFoundException;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.Rol;
import com.work.WorkLink.model.User;
import com.work.WorkLink.repository.RolRepository;
import com.work.WorkLink.service.RolService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RolServiceTests {
    @InjectMocks
    private RolService rolService;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private ModelMapper modelMapper;

    // GET
    @Test
    public void testFindAll() {

        Rol rolAdmin = new Rol();
        rolAdmin.setId(2L);

        List<Rol> rol = List.of(
                new Rol(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true),
                new Rol(2L, "Empleado", "puesto de empleado", LocalDateTime.now(), LocalDateTime.now(),  1.0f, true)
        );
        List<RolOutDto> model = List.of(
                new RolOutDto(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true),
                new RolOutDto(2L, "Empleado", "puesto de empleado", LocalDateTime.now(), LocalDateTime.now(),  1.0f, true)
        );

        when(rolRepository.findAll()).thenReturn(rol);
        when(modelMapper.map(rol, new TypeToken<List<RolOutDto>>() {}.getType())).thenReturn(model);

        List<RolOutDto> acualRolList = rolService.findAll(null, null, null);
        assertEquals(2, acualRolList.size());
        assertEquals("Encargado", acualRolList.getFirst().getName());
        assertEquals("Empleado", acualRolList.getLast().getName());

        Mockito.verify(rolRepository, times(1)).findAll();
        Mockito.verify(rolRepository, times(0)).findByName("");
    }

    @Test
    public void testFindByName() {
        Rol rolAdmin = new Rol();
        rolAdmin.setId(2L);

        List<Rol> rol = List.of(
                new Rol(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true),
                new Rol(2L, "Empleado", "puesto de empleado", LocalDateTime.now(), LocalDateTime.now(),  1.0f, true),
                new Rol(3L, "Empleado", "puesto de becario", LocalDateTime.now(), LocalDateTime.now(),  1.0f, true)
        );

        List<RolOutDto> model = List.of(
                        new RolOutDto(2L, "Empleado", "puesto de empleado", LocalDateTime.now(), LocalDateTime.now(),  1.0f, true),
                        new RolOutDto(3L, "Empleado", "puesto de becario", LocalDateTime.now(), LocalDateTime.now(),  1.0f, true)
        );

        when(rolRepository.findAll()).thenReturn(rol);
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenReturn(model);

        List<RolOutDto> acualRolList = rolService.findAll("Empleado", null, null);

        ArgumentCaptor<List<Rol>>captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<Rol> filtrado = captor.getValue();
        assertEquals(2, filtrado.size());
        assertEquals("Empleado", filtrado.get(0).getName());

        assertEquals(2, acualRolList.size());
        assertEquals("puesto de empleado", acualRolList.getFirst().getDescription());
        assertEquals("puesto de becario", acualRolList.getLast().getDescription());

        Mockito.verify(rolRepository, times(1)).findAll();
    }

    @Test
    public void testFindAllEmpty() {
        List<Rol> rol = List.of(
                new Rol(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true),
                new Rol(2L, "Empleado", "puesto de empleado", LocalDateTime.now(), LocalDateTime.now(),  1.0f, true)
        );

        when(rolRepository.findAll()).thenReturn(rol);
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenReturn(List.of());

        List<RolOutDto> acualRolList = rolService.findAll("Jefe", null, null);
        assertNotNull(acualRolList);
        assertTrue(acualRolList.isEmpty());

        ArgumentCaptor<List<Rol>> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<Rol> roles = captor.getValue();
        assertTrue(roles.isEmpty());
        Mockito.verify(rolRepository, times(1)).findAll();
    }

    // GET ById
    @Test
    public void testFindById() {
        Rol rol = new Rol(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true);

        RolOutDto model = new RolOutDto(1L, "Encargado", "puesto de encargado", LocalDateTime.now(), LocalDateTime.now(),  5.0f, true);


        when(rolRepository.findById(1L)).thenReturn(Optional.of(rol));
        when(modelMapper.map(rol, RolOutDto.class)).thenReturn(model);

        RolOutDto acualRol = rolService.findById(1L);
        assertEquals(1, acualRol.getId());
        assertEquals("Encargado", acualRol.getName());

        Mockito.verify(rolRepository, times(1)).findById(1L);
    }

    @Test
    public void testFindByIdFailed() {
        when(rolRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(RolNotFoundException.class,
                () -> rolService.findById(2L));

        verify(rolRepository, times(1)).findById(2L);
        verify(modelMapper, never()).map(any(), any());
    }

    // POST
    @Test
    public void testAddRol() {
        RolInDto rol = new RolInDto();
        rol.setName("Empleado");
        rol.setDescription("puesto de empleado");
        rol.setAccessLevel(1.0f);
        rol.setActive(true);

        Rol mapped = new Rol();
        Rol saved = new Rol();
        saved.setId(1L);

        when(modelMapper.map(rol, Rol.class)).thenReturn(mapped);
        when(rolRepository.save(mapped)).thenReturn(saved);

        Rol result = rolService.addRol(rol);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(modelMapper, times(1)).map(rol, Rol.class);
        verify(rolRepository, times(1)).save(mapped);
    }

    @Test
    public void testAddRolFailed() {

        RolInDto rol = new RolInDto();
        rol.setName("Empleado");
        rol.setActive(true);

        Rol mapped = new Rol();

        when(modelMapper.map(rol, Rol.class)).thenReturn(mapped);
        when(rolRepository.save(mapped)).thenThrow(new RuntimeException("error"));

        assertThrows(RuntimeException.class, () -> rolService.addRol(rol));

        verify(modelMapper, times(1)).map(rol, Rol.class);
        verify(rolRepository, times(1)).save(mapped);
    }

    // PUT
    @Test
    public void testModifyRol() {
        Long id = 1L;

        RolInDto rol = new RolInDto();
        rol.setName("Empleado");
        rol.setDescription("puesto de empleado");
        rol.setAccessLevel(1.0f);
        rol.setActive(true);

        Rol existing = new Rol();
        existing.setId(id);
        existing.setName("Becario");
        existing.setDescription("puesto de becario");
        existing.setCreated(LocalDateTime.now());
        existing.setUpdated(LocalDateTime.now());
        existing.setAccessLevel(1.0f);
        existing.setActive(false);

        Rol saved = new Rol();
        saved.setId(id);

        when(rolRepository.findById(id)).thenReturn(Optional.of(existing));
        when(rolRepository.save(existing)).thenReturn(saved);

        Rol result = rolService.modify(1L, rol);

        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals(id, existing.getId());

        Mockito.verify(rolRepository, times(1)).findById(id);
        Mockito.verify(rolRepository, times(1)).save(existing);
    }

    @Test
    public void testModifyRolFailed() {
        Long id = 999L;

        RolInDto rol = new RolInDto();
        rol.setName("Empleado");
        rol.setDescription("puesto de empleado");
        rol.setAccessLevel(1.0f);
        rol.setActive(true);

        Rol saved = new Rol();
        saved.setId(id);

        when(rolRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RolNotFoundException.class, () -> rolService.modify(id, rol));

        Mockito.verify(rolRepository, times(1)).findById(id);
        Mockito.verify(modelMapper, never()).map(any(), any());
        Mockito.verify(rolRepository, never()).save(any());
    }

    // DELETE
    @Test
    public void testDeleteRol() throws RolNotFoundException {
        Long id = 1L;

        Rol deleted = new Rol();
        deleted.setId(id);

        when(rolRepository.findById(id)).thenReturn(Optional.of(deleted));

        rolService.deleteRol(id);

        Mockito.verify(rolRepository, times(1)).findById(id);
        Mockito.verify(rolRepository, times(1)).deleteById(id);
    }

    @Test
    public void testDeleteRolFailed() {
        Long id = 999L;

        Rol deleted = new Rol();
        deleted.setId(id);

        when(rolRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RolNotFoundException.class, () -> rolService.deleteRol(id));

        Mockito.verify(rolRepository, times(1)).findById(id);
        Mockito.verify(rolRepository, never()).deleteById(any());
    }
}
