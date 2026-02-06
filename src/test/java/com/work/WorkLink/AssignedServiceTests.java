package com.work.WorkLink;

import com.work.WorkLink.Dto.AssignedInDto;
import com.work.WorkLink.Dto.AssignedOutDto;
import com.work.WorkLink.exception.TurnAssignedNotFoundException;
import com.work.WorkLink.model.TurnAssigned;
import com.work.WorkLink.model.Turns;
import com.work.WorkLink.model.User;
import com.work.WorkLink.repository.AssignedRepository;
import com.work.WorkLink.repository.TurnRepository;
import com.work.WorkLink.repository.UserRepository;
import com.work.WorkLink.service.AssignedService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AssignedServiceTests {
    @InjectMocks
    private AssignedService assignedService;

    @Mock
    private AssignedRepository assignedRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TurnRepository turnRepository;

    @Mock
    private ModelMapper modelMapper;

    // GET
    @Test
    public void testFindAll() {
        User user = new User();
        user.setId(1L);

        Turns turn = new Turns();
        turn.setId(1L);

        List<TurnAssigned> assigned = List.of(
                new TurnAssigned(1L, "Turno de Mañanas asignado", LocalDate.now(), LocalDateTime.now(), 8.0f, false, user, turn),
                new TurnAssigned(2L, "Turno de Noches asignado", LocalDate.now(), LocalDateTime.now(), 12.0f, false, user, turn)
        );

        List<AssignedOutDto> model = List.of(
                new AssignedOutDto(1L, "Turno de Mañanas asignado", LocalDate.now(), 8.0f, false, 1L, 2L),
                new AssignedOutDto(2L, "Turno de Noches asignado", LocalDate.now(), 12.0f, false, 1L, 2L)
        );

        when(assignedRepository.findAll()).thenReturn(assigned);
        when(modelMapper.map(assigned, new TypeToken<List<AssignedOutDto>>() {
        }.getType())).thenReturn(model);

        List<AssignedOutDto> actualAssignedList = assignedService.findAll(null, null, null);
        assertEquals(2, actualAssignedList.size());
        assertEquals("Turno de Mañanas asignado", actualAssignedList.getFirst().getComments());
        assertEquals("Turno de Noches asignado", actualAssignedList.getLast().getComments());
    }

    @Test
    public void testFindByComments() {
        User user = new User();
        user.setId(1L);

        Turns turn = new Turns();
        turn.setId(1L);

        List<TurnAssigned> assigned = List.of(
                new TurnAssigned(1L, "Turno de Mañanas asignado", LocalDate.now(), LocalDateTime.now(), 8.0f, false, user, turn),
                new TurnAssigned(2L, "Turno de Noches asignado", LocalDate.now(), LocalDateTime.now(), 12.0f, false, user, turn)
        );

        List<AssignedOutDto> model = List.of(
                new AssignedOutDto(1L, "Turno de Mañanas asignado", LocalDate.now(), 8.0f, false, 1L, 2L)
        );

        when(assignedRepository.findAll()).thenReturn(assigned);
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenReturn(model);

        List<AssignedOutDto> actualAssignedList = assignedService.findAll("Turno de Mañanas asignado", null ,null);

        ArgumentCaptor<List<TurnAssigned>> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<TurnAssigned> filtrado = captor.getValue();
        assertEquals(1, filtrado.size());
        assertEquals(1L, filtrado.get(0).getId());

        assertEquals(1, actualAssignedList.size());
        assertEquals("Turno de Mañanas asignado", actualAssignedList.getFirst().getComments());
        assertEquals(1L, actualAssignedList.getLast().getId());

        Mockito.verify(assignedRepository, times(1)).findAll();
    }

    @Test
    public void testFindAllEmpty() {
        User user = new User();
        user.setId(1L);

        Turns turn = new Turns();
        turn.setId(1L);

        List<TurnAssigned> assigned = List.of(
                new TurnAssigned(1L, "Turno de Mañanas asignado", LocalDate.now(), LocalDateTime.now(), 8.0f, false, user, turn),
                new TurnAssigned(2L, "Turno de Noches asignado", LocalDate.now(), LocalDateTime.now(), 12.0f, false, user, turn)
        );

        when(assignedRepository.findAll()).thenReturn(assigned);
        when(modelMapper.map(any(), any(java.lang.reflect.Type.class))).thenReturn(List.of());

        List<AssignedOutDto> actualAssignedList = assignedService.findAll("Turno inventado", null, null);
        assertNotNull(actualAssignedList);
        assertTrue(actualAssignedList.isEmpty());

        ArgumentCaptor<List<TurnAssigned>> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<TurnAssigned> filtrado = captor.getValue();
        assertTrue(filtrado.isEmpty());
        Mockito.verify(assignedRepository, times(1)).findAll();
    }

    // GET ID
    @Test
    public void testFindById() {
        Long id = 1L;
        User user = new User();
        user.setId(1L);

        Turns turn = new Turns();
        turn.setId(1L);

        TurnAssigned assigned = new TurnAssigned(1L, "Turno de Mañanas asignado", LocalDate.now(), LocalDateTime.now(), 8.0f, false, user, turn);
        AssignedOutDto model = new AssignedOutDto(1L, "Turno de Mañanas asignado", LocalDate.now(), 8.0f, false, 1L, 2L);

        when(assignedRepository.findById(id)).thenReturn(Optional.of(assigned));
        when(modelMapper.map(assigned, AssignedOutDto.class)).thenReturn(model);

        AssignedOutDto actualAssigned = assignedService.findById(id);
        assertEquals(1l, actualAssigned.getId());
        Mockito.verify(assignedRepository, times(1)).findById(id);
        Mockito.verify(modelMapper, times(1)).map(assigned, AssignedOutDto.class);
    }

    @Test
    public void testFindByIdFailed() throws TurnAssignedNotFoundException {
        when(assignedRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TurnAssignedNotFoundException.class, () -> assignedService.findById(999L));

        Mockito.verify(assignedRepository, times(1)).findById(999L);
        Mockito.verify(modelMapper, never()).map(any(), any(java.lang.reflect.Type.class));
    }

    // POST
    @Test
    public void testAddAssigned() {
        User user = new User();
        user.setId(1L);

        Turns turn = new Turns();
        turn.setId(2L);

        AssignedInDto assigned = new AssignedInDto();
        assigned.setComments("Turno de Mañanas asignado");
        assigned.setDate(LocalDate.now());
        assigned.setTurnCost(8.0f);
        assigned.setConfirmed(false);
        assigned.setUserId(1L);
        assigned.setTurnId(2L);

        TurnAssigned mapped = new TurnAssigned();
        TurnAssigned saved = new TurnAssigned();
        saved.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(turnRepository.findById(2L)).thenReturn(Optional.of(turn));
        when(modelMapper.map(assigned, TurnAssigned.class)).thenReturn(mapped);
        when(assignedRepository.save(mapped)).thenReturn(saved);

        TurnAssigned result = assignedService.addAssigned(assigned);
        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());

        Mockito.verify(assignedRepository, times(1)).save(mapped);
        Mockito.verify(modelMapper, times(1)).map(assigned, TurnAssigned.class);
    }

    @Test
    public void testAddAssignedFailed() {
        User user = new User();
        user.setId(1L);

        Turns turn = new Turns();
        turn.setId(2L);

        AssignedInDto assigned = new AssignedInDto();
        assigned.setComments("Turno de Mañanas asignado");
        assigned.setDate(LocalDate.now());
        assigned.setTurnCost(8.0f);
        assigned.setConfirmed(false);
        assigned.setUserId(1L);
        assigned.setTurnId(2L);

        TurnAssigned mapped = new TurnAssigned();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(turnRepository.findById(2L)).thenReturn(Optional.of(turn));
        when(modelMapper.map(assigned, TurnAssigned.class)).thenReturn(mapped);
        when(assignedRepository.save(mapped)).thenThrow(new RuntimeException("error"));

        assertThrows(RuntimeException.class, () -> assignedService.addAssigned(assigned));

        Mockito.verify(userRepository, times(1)).findById(1L);
        Mockito.verify(turnRepository, times(1)).findById(2L);
        Mockito.verify(assignedRepository, times(1)).save(mapped);
        Mockito.verify(modelMapper, times(1)).map(assigned, TurnAssigned.class);

    }

    // PUT
    @Test
    public void testModifyAssigned() {
        Long id = 1L;
        User user = new User();
        user.setId(1L);

        Turns turn = new Turns();
        turn.setId(2L);

        AssignedInDto assigned = new AssignedInDto();
        assigned.setComments("Turno de Mañanas asignado");
        assigned.setDate(LocalDate.now());
        assigned.setTurnCost(8.0f);
        assigned.setConfirmed(false);
        assigned.setUserId(1L);
        assigned.setTurnId(2L);

        TurnAssigned existing = new TurnAssigned();
        existing.setId(1L);

        TurnAssigned saved = new TurnAssigned();
        saved.setId(id);

        when(assignedRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(turnRepository.findById(2L)).thenReturn(Optional.of(turn));
        when(assignedRepository.save(existing)).thenReturn(saved);

        TurnAssigned result = assignedService.modify(id, assigned);
        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());

        Mockito.verify(assignedRepository, times(1)).findById(id);
        Mockito.verify(userRepository, times(1)).findById(1L);
        Mockito.verify(turnRepository, times(1)).findById(2L);
        Mockito.verify(modelMapper, times(1)).map(assigned, existing);
        Mockito.verify(assignedRepository, times(1)).save(existing);

    }

    @Test
    public void testModifyAssignedFailed() {
        Long id = 999L;

        AssignedInDto assigned = new AssignedInDto();
        assigned.setComments("Turno de Mañanas asignado");
        assigned.setDate(LocalDate.now());
        assigned.setTurnCost(8.0f);
        assigned.setConfirmed(false);
        assigned.setUserId(1L);
        assigned.setTurnId(2L);

        when(assignedRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> assignedService.modify(id, assigned));
        Mockito.verify(assignedRepository, times(1)).findById(id);
        Mockito.verify(modelMapper, never()).map(any(), any());
        Mockito.verify(assignedRepository, never()).save(any());

    }

    // DELETE
    @Test
    public void testDeleteAssigned() throws TurnAssignedNotFoundException {
        Long id = 1L;

        TurnAssigned assigned = new TurnAssigned();
        assigned.setId(id);

        when(assignedRepository.findById(id)).thenReturn(Optional.of(assigned));

        assignedService.deleteAssigned(id);
        Mockito.verify(assignedRepository, times(1)).findById(id);
        Mockito.verify(assignedRepository, times(1)).deleteById(id);
    }

    @Test
    public void testDeleteAssignedFailed() {
        Long id = 999L;

        TurnAssigned assigned = new TurnAssigned();
        assigned.setId(id);

        when(assignedRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(TurnAssignedNotFoundException.class, () -> assignedService.deleteAssigned(id));

        Mockito.verify(assignedRepository, times(1)).findById(id);
        Mockito.verify(assignedRepository, never()).deleteById(id);
    }
}
