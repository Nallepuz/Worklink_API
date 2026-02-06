package com.work.WorkLink;

import com.work.WorkLink.Dto.ApplicationInDto;
import com.work.WorkLink.Dto.ApplicationOutDto;
import com.work.WorkLink.exception.ApplicationNotFoundException;
import com.work.WorkLink.exception.TurnsNotFoundException;
import com.work.WorkLink.model.Application;
import com.work.WorkLink.model.Turns;
import com.work.WorkLink.model.User;
import com.work.WorkLink.repository.ApplicationRepository;
import com.work.WorkLink.repository.UserRepository;
import com.work.WorkLink.service.ApplicationService;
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
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApplicationServiceTests {
    @InjectMocks
    private ApplicationService applicationService;

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    // GET
    @Test
    public void testFindAll() {
        User user = new User();
        user.setId(1L);

        User resolver = new User();
        resolver.setId(2L);

        List<Application> application = List.of(
                new Application(1L, "Vacaciones", "pendiente", LocalDateTime.now(), 8, LocalTime.now(), LocalTime.now(), LocalDateTime.now(), false , user, resolver),
                new Application(2L, "Bolsa de horas", "pendiente", LocalDateTime.now(), 4, LocalTime.now(), LocalTime.now(), LocalDateTime.now(), true, user, resolver)
        );

        List<ApplicationOutDto> model = List.of(
                new ApplicationOutDto(1L, "Vacaciones", "pendiente", 8, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), false , LocalDateTime.now(), 1L, 2L),
                new ApplicationOutDto(2L, "Bolsa de horas", "pendiente", 4, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), true, LocalDateTime.now(), 1L, 2L)
        );

        when(applicationRepository.findAll()).thenReturn(application);
        when(modelMapper.map(application, new TypeToken<List<ApplicationOutDto>>() {}.getType())).thenReturn(model);

        List<ApplicationOutDto> actualApplicationList = applicationService.findAll(null, null, null);
        assertEquals(2, actualApplicationList.size());
        assertEquals("Vacaciones", actualApplicationList.getFirst().getType());
        assertEquals("Bolsa de horas", actualApplicationList.getLast().getType());

        Mockito.verify(applicationRepository, times(1)).findAll();
    }

    @Test
    public void testFindByType() {
        User user = new User();
        user.setId(1L);

        User resolver = new User();
        resolver.setId(2L);

        List<Application> application = List.of(
                new Application(1L, "Vacaciones", "pendiente", LocalDateTime.now(), 8, LocalTime.now(), LocalTime.now(), LocalDateTime.now(), false , user, resolver),
                new Application(2L, "Bolsa de horas", "pendiente", LocalDateTime.now(), 4, LocalTime.now(), LocalTime.now(), LocalDateTime.now(), true, user, resolver)
        );

        List<ApplicationOutDto> model = List.of(
                new ApplicationOutDto(2L, "Bolsa de horas", "pendiente", 4, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), true, LocalDateTime.now(), 1L, 2L));

        when(applicationRepository.findAll()).thenReturn(application);
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenReturn(model);

        List<ApplicationOutDto> actualApplicationList = applicationService.findAll("Bolsa de horas", null, null);

        ArgumentCaptor<List<Application>> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<Application> filtrado = captor.getValue();
        assertEquals(1, filtrado.size());
        assertEquals(2L, filtrado.get(0).getId());

        assertEquals(1, actualApplicationList.size());
        assertEquals("Bolsa de horas", actualApplicationList.getFirst().getType());
        assertEquals("pendiente", actualApplicationList.getFirst().getStatus());

        Mockito.verify(applicationRepository, times(1)).findAll();
    }

    @Test
    public void testFindAllEmpty() {
        User user = new User();
        user.setId(1L);

        User resolver = new User();
        resolver.setId(2L);

        List<Application> application = List.of(
                new Application(1L, "Vacaciones", "pendiente", LocalDateTime.now(), 8, LocalTime.now(), LocalTime.now(), LocalDateTime.now(), false , user, resolver),
                new Application(2L, "Bolsa de horas", "pendiente", LocalDateTime.now(), 4, LocalTime.now(), LocalTime.now(), LocalDateTime.now(), true, user, resolver)
        );

        when(applicationRepository.findAll()).thenReturn(application);
        when(modelMapper.map(any(), any(java.lang.reflect.Type.class))).thenReturn(List.of());

        List<ApplicationOutDto> actualApplicationList = applicationService.findAll( "Pirola", null, null);
        assertNotNull(actualApplicationList);
        assertTrue(actualApplicationList.isEmpty());

        ArgumentCaptor<List<Application>> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<Application> filtrado = captor.getValue();
        assertTrue(filtrado.isEmpty());
        Mockito.verify(applicationRepository, times(1)).findAll();

    }

    // GET ID
    @Test
    public void testFindById() throws ApplicationNotFoundException {
        Long id = 1L;
        User user = new User();
        user.setId(1L);

        User resolver = new User();
        resolver.setId(2L);

        Application application = new Application(1L, "Vacaciones", "pendiente", LocalDateTime.now(), 4, LocalTime.now(), LocalTime.now(), LocalDateTime.now(), true , user, resolver);
        ApplicationOutDto model = new ApplicationOutDto(1L, "Vacaciones", "pendiente", 4, LocalDateTime.now(), LocalTime.now(), LocalTime.now(), true, LocalDateTime.now(), 1L, 2L);

        when(applicationRepository.findById(id)).thenReturn(Optional.of(application));
        when(modelMapper.map(application, ApplicationOutDto.class)).thenReturn(model);

        ApplicationOutDto actualApplication =  applicationService.findById(id);
        assertEquals("Vacaciones", actualApplication.getType());
        Mockito.verify(applicationRepository, times(1)).findById(id);
        Mockito.verify(modelMapper, times(1)).map(application, ApplicationOutDto.class);
    }

    @Test
    public void testFindByIdFailed() {
        when(applicationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ApplicationNotFoundException.class, () -> applicationService.findById(999L));

        Mockito.verify(applicationRepository, times(1)).findById(999L);
        Mockito.verify(modelMapper, never()).map(any(), any());
    }

    // POST
    @Test
    public void testAddApplication() {
        User user = new User();
        user.setId(1L);

        User resolver = new User();
        resolver.setId(2L);

        ApplicationInDto app = new ApplicationInDto();
        app.setType("Vacaciones");
        app.setStatus("pendiente");
        app.setHoursRequested(4);
        app.setToTime(LocalTime.now());
        app.setFromTime(LocalTime.now());
        app.setUrgent(true);
        app.setUserId(1L);
        app.setResolverId(2L);

        Application mapped = new Application();
        Application saved = new Application();
        saved.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findById(2L)).thenReturn(Optional.of(resolver));
        when(modelMapper.map(app, Application.class)).thenReturn(mapped);
        when(applicationRepository.save(mapped)).thenReturn(saved);

        Application result = applicationService.addApp(app);
        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());

        Mockito.verify(applicationRepository, times(1)).save(mapped);
        Mockito.verify(modelMapper, times(1)).map(app, Application.class);

    }

    @Test
    public void testAddApplicationFailed() {
        User user = new User();
        user.setId(1L);

        User resolver = new User();
        resolver.setId(2L);

        ApplicationInDto app = new ApplicationInDto();
        app.setType("Vacaciones");
        app.setStatus("pendiente");
        app.setHoursRequested(4);
        app.setToTime(LocalTime.now());
        app.setFromTime(LocalTime.now());
        app.setUrgent(true);
        app.setUserId(1L);
        app.setResolverId(2L);

        Application mapped = new Application();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findById(2L)).thenReturn(Optional.of(resolver));
        when(modelMapper.map(app, Application.class)).thenReturn(mapped);
        when(applicationRepository.save(mapped)).thenThrow(new RuntimeException("error"));

        assertThrows(RuntimeException.class, () -> applicationService.addApp(app));

        Mockito.verify(userRepository).findById(1L);
        Mockito.verify(userRepository).findById(2L);
        Mockito.verify(applicationRepository, times(1)).save(mapped);
        Mockito.verify(modelMapper, times(1)).map(app, Application.class);
    }

    // PUT
    @Test
    public void testModifyApplication() {
        Long id = 1L;

        User user = new User();
        user.setId(1L);

        User resolver = new User();
        resolver.setId(2L);

        ApplicationInDto app = new ApplicationInDto();
        app.setType("Vacaciones");
        app.setStatus("pendiente");
        app.setHoursRequested(4);
        app.setToTime(LocalTime.now());
        app.setFromTime(LocalTime.now());
        app.setUrgent(true);
        app.setUserId(1L);
        app.setResolverId(2L);

        Application existing = new Application();
        existing.setId(id);

        Application saved = new Application();
        saved.setId(id);

        when(applicationRepository.findById(id)).thenReturn(Optional.of(existing));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findById(2L)).thenReturn(Optional.of(resolver));
        when(applicationRepository.save(existing)).thenReturn(saved);


        Application result = applicationService.modify(id, app);

        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());

        Mockito.verify(applicationRepository, times(1)).findById(id);
        Mockito.verify(userRepository, times(1)).findById(1L);
        Mockito.verify(userRepository, times(1)).findById(2L);
        Mockito.verify(modelMapper, times(1)).map(app, existing);
        Mockito.verify(applicationRepository, times(1)).save(existing);
    }

    @Test
    public void testModifyApplicationFailed() {
        Long id = 999L;

        ApplicationInDto app = new ApplicationInDto();
        app.setType("Vacaciones");
        app.setStatus("pendiente");
        app.setHoursRequested(4);
        app.setToTime(LocalTime.now());
        app.setFromTime(LocalTime.now());
        app.setUrgent(true);
        app.setUserId(1L);
        app.setResolverId(2L);

        when(applicationRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ApplicationNotFoundException.class, () -> applicationService.modify(id, app));

        Mockito.verify(applicationRepository, times(1)).findById(id);
        Mockito.verify(modelMapper, never()).map(any(), any());
        Mockito.verify(applicationRepository, never()).save(any());
    }

    // DELETE
    @Test
    public void testDeleteApplication() throws ApplicationNotFoundException {
        Long id = 1L;

        Application deleted = new Application();
        deleted.setId(id);

        when(applicationRepository.findById(id)).thenReturn(Optional.of(deleted));

        applicationService.deleteApp(id);
        Mockito.verify(applicationRepository, times(1)).findById(id);
        Mockito.verify(applicationRepository, times(1)).deleteById(id);
    }

    @Test
    public void testDeleteApplicationFailed() {
        Long id = 999L;

        Application deleted = new Application();
        deleted.setId(id);

        when(applicationRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ApplicationNotFoundException.class, () -> applicationService.deleteApp(id));

        Mockito.verify(applicationRepository, times(1)).findById(id);
        Mockito.verify(applicationRepository, never()).deleteById(id);
    }
}
