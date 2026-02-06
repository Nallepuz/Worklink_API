package com.work.WorkLink;

import com.work.WorkLink.Dto.TurnInDto;
import com.work.WorkLink.Dto.TurnOutDto;
import com.work.WorkLink.exception.TurnsNotFoundException;
import com.work.WorkLink.model.Turns;
import com.work.WorkLink.repository.TurnRepository;
import com.work.WorkLink.service.TurnService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;


import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TurnServiceTests {
    @InjectMocks
    private TurnService turnService;

    @Mock
    private TurnRepository turnRepository;

    @Mock
    private ModelMapper modelMapper;

    // GET
    @Test
    public void testFindAll() {
        List<Turns> turn = List.of(
                new Turns(1L,"Mañanas", "turno de mañanas", LocalTime.now(), LocalTime.now(), 10.0f, false),
                new Turns(3L,"Noches", "turno de noches", LocalTime.now(), LocalTime.now(), 12.0f, true)
                );

        List<TurnOutDto> model = List.of(
                new TurnOutDto(1L,"Mañanas", "turno de mañanas", LocalTime.now(), LocalTime.now(),  10.0f, false),
                new TurnOutDto(3L,"Noches", "turno de noches", LocalTime.now(), LocalTime.now(),  14.0f, true)
        );

        when(turnRepository.findAll()).thenReturn(turn);
        when(modelMapper.map(turn, new TypeToken<List<TurnOutDto>>() {}.getType())).thenReturn(model);

        List<TurnOutDto> acualTurnList = turnService.findAll(null, null, null);
        assertEquals(2, acualTurnList.size());
        assertEquals("Mañanas", acualTurnList.getFirst().getName());
        assertEquals("Noches", acualTurnList.getLast().getName());

        Mockito.verify(turnRepository, times(1)).findAll();
    }

    @Test
    public void testFindByName() {
        List<Turns> turn = List.of(
                new Turns(1L,"Mañanas", "turno de mañanas", LocalTime.now(), LocalTime.now(), 10.0f, false),
                new Turns(3L,"Noches", "turno de noches", LocalTime.now(), LocalTime.now(), 12.0f, true)
        );

        List<TurnOutDto> model = List.of(
                new TurnOutDto(3L,"Noches", "turno de noches", LocalTime.now(), LocalTime.now(),  14.0f, true)
        );

        when(turnRepository.findAll()).thenReturn(turn);
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenReturn(model);

        List<TurnOutDto> acualTurnList = turnService.findAll("Noches", null, null);

        ArgumentCaptor<List<Turns>>captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<Turns> filtrado = captor.getValue();
        assertEquals(1, filtrado.size());
        assertEquals(3L, filtrado.get(0).getId());

        assertEquals(1, acualTurnList.size());
        assertEquals("Noches", acualTurnList.getFirst().getName());
        assertEquals("turno de noches", acualTurnList.getFirst().getDescription());

        Mockito.verify(turnRepository, times(1)).findAll();
    }

    @Test
    public void testFindAllEmpty() {
        List<Turns> turn = List.of(
                new Turns(1L,"Mañanas", "turno de mañanas", LocalTime.now(), LocalTime.now(), 10.0f, false),
                new Turns(3L,"Noches", "turno de noches", LocalTime.now(), LocalTime.now(), 12.0f, true)
        );

        when(turnRepository.findAll()).thenReturn(turn);
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenReturn(List.of());

        List<TurnOutDto> acualTurnList = turnService.findAll("Crepusculo", null, null);
        assertNotNull(acualTurnList);
        assertTrue(acualTurnList.isEmpty());

        ArgumentCaptor<List<Turns>>captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<Turns> filtrado = captor.getValue();
        assertTrue(filtrado.isEmpty());
        Mockito.verify(turnRepository, times(1)).findAll();
    }

    // GET ID
    @Test
    public void testFindById() {
        Turns turn = new Turns(3L,"Noches", "turno de noches", LocalTime.now(), LocalTime.now(), 12.0f, true);

        TurnOutDto model = new TurnOutDto(3L,"Noches", "turno de noches", LocalTime.now(), LocalTime.now(),  14.0f, true);

        when(turnRepository.findById(3L)).thenReturn(Optional.of(turn));
        when(modelMapper.map(turn, TurnOutDto.class)).thenReturn(model);

        TurnOutDto actualTurn = turnService.findById(3L);
        assertEquals("Noches", actualTurn.getName());
        Mockito.verify(turnRepository, times(1)).findById(3L);
        Mockito.verify(modelMapper, times(1)).map(turn, TurnOutDto.class);
    }

    @Test
    public void testFindByIdFailed() {
        when(turnRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TurnsNotFoundException.class,
                () -> turnService.findById(999L));

        Mockito.verify(turnRepository, times(1)).findById(999L);
        Mockito.verify(modelMapper, never()).map(any(), any());
    }

    // POST
    @Test
    public void testAddTurn() {
        TurnInDto turn = new TurnInDto();
        turn.setName("Mañanas");
        turn.setDescription("turno de mañanas");
        turn.setWorkStart(LocalTime.now());
        turn.setWorkEnd(LocalTime.now());
        turn.setPriceHour(10.0f);
        turn.setNights(false);

        Turns mapped = new Turns();
        Turns saved = new Turns();
        saved.setId(1L);

        when(modelMapper.map(turn, Turns.class)).thenReturn(mapped);
        when(turnRepository.save(mapped)).thenReturn(saved);

        Turns result = turnService.addTurn(turn);
        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());

        Mockito.verify(turnRepository, times(1)).save(mapped);
        Mockito.verify(modelMapper, times(1)).map(turn, Turns.class);
    }

    @Test
    public void testAddTurnFailed() {
        TurnInDto turn = new TurnInDto();
        turn.setName("Mañanas");
        turn.setDescription("turno de mañanas");
        turn.setWorkStart(LocalTime.now());
        turn.setWorkEnd(LocalTime.now());
        turn.setPriceHour(10.0f);
        turn.setNights(false);

        Turns mapped = new Turns();
        when(modelMapper.map(turn, Turns.class)).thenReturn(mapped);
        when(turnRepository.save(mapped)).thenThrow(new RuntimeException("error"));

        assertThrows(RuntimeException.class, () -> turnService.addTurn(turn));

        Mockito.verify(turnRepository, times(1)).save(mapped);
        Mockito.verify(modelMapper, times(1)).map(turn, Turns.class);
    }

    // PUT
    @Test
    public void testModifyTurn() {
        Long id = 1L;

        TurnInDto turn = new TurnInDto();
        turn.setName("Mañanas");
        turn.setDescription("turno de mañanas");
        turn.setWorkStart(LocalTime.now());
        turn.setWorkEnd(LocalTime.now());
        turn.setPriceHour(10.0f);
        turn.setNights(false);

        Turns existing = new Turns();
        existing.setId(id);

        Turns saved = new Turns();
        saved.setId(id);

        when(turnRepository.findById(id)).thenReturn(Optional.of(existing));
        when(turnRepository.save(existing)).thenReturn(saved);

        Turns result = turnService.modify(id, turn);

        assertNotNull(result);
        assertEquals(id, result.getId());

        Mockito.verify(turnRepository, times(1)).findById(id);
        Mockito.verify(modelMapper, times(1)).map(turn, existing);
        Mockito.verify(turnRepository, times(1)).save(existing);
    }

    @Test
    public void testModifyTurnFailed() {
        Long id = 999L;

        TurnInDto turn = new TurnInDto();
        turn.setName("Mañanas");
        turn.setDescription("turno de mañanas");
        turn.setWorkStart(LocalTime.now());
        turn.setWorkEnd(LocalTime.now());
        turn.setPriceHour(10.0f);
        turn.setNights(false);

        Turns saved = new Turns();
        saved.setId(id);

        when(turnRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(TurnsNotFoundException.class, () -> turnService.modify(id, turn));

        Mockito.verify(turnRepository, times(1)).findById(id);
        Mockito.verify(modelMapper, never()).map(any(), any());
        Mockito.verify(turnRepository, never()).save(any());
    }

    // DELETE
    @Test
    public void testDeleteTurn() throws TurnsNotFoundException {
        Long id = 1L;

        Turns deleted = new Turns();
        deleted.setId(id);

        when(turnRepository.findById(id)).thenReturn(Optional.of(deleted));

        turnService.deleteTurn(id);

        Mockito.verify(turnRepository, times(1)).findById(id);
        Mockito.verify(turnRepository, times(1)).deleteById(id);
    }

    @Test
    public void testDeleteTurnFailed() {
        Long id = 999L;

        Turns deleted = new Turns();
        deleted.setId(id);

        when(turnRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(TurnsNotFoundException.class, () -> turnService.deleteTurn(id));

        Mockito.verify(turnRepository, times(1)).findById(id);
        Mockito.verify(turnRepository, never()).deleteById(any());
    }
}
