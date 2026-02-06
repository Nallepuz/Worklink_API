package com.work.WorkLink;

import com.work.WorkLink.Dto.UserInDto;
import com.work.WorkLink.Dto.UserOutDto;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.Rol;
import com.work.WorkLink.model.User;
import com.work.WorkLink.repository.RolRepository;
import com.work.WorkLink.repository.UserRepository;
import com.work.WorkLink.service.UserService;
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
public class UserServiceTests {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private ModelMapper modelMapper;

    // GET
    @Test
    public void testFindAll() {

        Rol rolAdmin = new Rol();
        rolAdmin.setId(2L);

        Rol rolUser = new Rol();
        rolUser.setId(1L);

        List<User> user = List.of(
                new User(1L, "paco", "paco@gmail.com", "1234", "123456789", LocalDateTime.now(), LocalDateTime.now(), 12, true, rolAdmin),
                new User(2L, "pedro", "pedro@gmail.com", "1234", "123456789", LocalDateTime.now(), LocalDateTime.now(), 12, true, rolUser)
        );
        List<UserOutDto> model = List.of(
                new UserOutDto(1L, "paco", "paco@gmail.com", "1234", "123456789", 12, true, 2L),
                new UserOutDto(2L, "pedro", "pedro@gmail.com", "1234", "123456789", 12, true, 1L)
        );

        when(userRepository.findAll()).thenReturn(user);
        when(modelMapper.map(user, new TypeToken<List<UserOutDto>>() {}.getType())).thenReturn(model);

        List<UserOutDto> acualUserList = userService.findAll("", "", null);
        assertEquals(2, acualUserList.size());
        assertEquals("paco", acualUserList.getFirst().getName());
        assertEquals("pedro", acualUserList.getLast().getName());

        Mockito.verify(userRepository, times(1)).findAll();
        Mockito.verify(userRepository, times(0)).findByEmail("");
    }

    @Test
    public void testFindByName() {
        Rol rolAdmin = new Rol();
        rolAdmin.setId(2L);

        Rol rolUser = new Rol();
        rolUser.setId(1L);

        List<User> user = List.of(
                new User(1L, "paco", "paco@gmail.com", "1234", "123456789", LocalDateTime.now(), LocalDateTime.now(), 12, true, rolAdmin),
                new User(2L, "pedro", "pedro@gmail.com", "1234", "123456789", LocalDateTime.now(), LocalDateTime.now(), 12, true, rolUser),
                new User(1L, "paco", "pacpac@gmail.com", "4333", "111111111", LocalDateTime.now(), LocalDateTime.now(), 12, true, rolUser));

        List<UserOutDto> model = List.of(
                new UserOutDto(1L, "paco", "paco@gmail.com", "1234", "123456789", 12, true, 2L),
                new UserOutDto(1L, "paco", "pacpac@gmail.com", "4333", "111111111", 12, true, 1L));

        when(userRepository.findAll()).thenReturn(user);
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenReturn(model);

        List<UserOutDto> acualUserList = userService.findAll(null, "paco", null);

        ArgumentCaptor<List<User>>captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<User> users = captor.getValue();
        assertEquals(2, users.size());
        assertEquals("paco", users.get(0).getName());

        assertEquals(2, acualUserList.size());
        assertEquals("paco@gmail.com", acualUserList.getFirst().getEmail());
        assertEquals("pacpac@gmail.com", acualUserList.getLast().getEmail());

        Mockito.verify(userRepository, times(1)).findAll();
    }

    @Test
    public void testFindAllEmpty() {
        Rol rolAdmin = new Rol();
        rolAdmin.setId(2L);

        Rol rolUser = new Rol();
        rolUser.setId(1L);

        List<User> user = List.of(
                new User(1L, "paco", "paco@gmail.com", "1234", "123456789", LocalDateTime.now(), LocalDateTime.now(), 12, true, rolAdmin),
                new User(2L, "pedro", "pedro@gmail.com", "1234", "123456789", LocalDateTime.now(), LocalDateTime.now(), 12, true, rolUser)
        );

        when(userRepository.findAll()).thenReturn(user);
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenReturn(List.of());

        List<UserOutDto> acualUserList = userService.findAll("fallo@gmail.com", "", null);
        assertNotNull(acualUserList);
        assertTrue(acualUserList.isEmpty());

        ArgumentCaptor<List<User>> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(modelMapper).map(captor.capture(), any(java.lang.reflect.Type.class));

        List<User> users = captor.getValue();
        assertTrue(users.isEmpty());
        Mockito.verify(userRepository, times(1)).findAll();
    }

    // GET ById
    @Test
    public void testFindById() {
        Rol rolAdmin = new Rol();
        rolAdmin.setId(2L);

        Rol rolUser = new Rol();
        rolUser.setId(1L);

        User user = new User(1L, "paco", "paco@gmail.com", "1234", "123456789", LocalDateTime.now(), LocalDateTime.now(), 12, true, rolAdmin);
        UserOutDto model = new UserOutDto(1L, "paco", "paco@gmail.com", "1234", "123456789", 12, true, 2L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(modelMapper.map(user, UserOutDto.class)).thenReturn(model);

        UserOutDto acualUser = userService.findById(1L);
        assertEquals(1, acualUser.getId());
        assertEquals("paco", acualUser.getName());

        Mockito.verify(userRepository, times(1)).findById(1L);
    }

    @Test
    public void testFindByIdFailed() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.findById(2L));

        verify(userRepository, times(1)).findById(2L);
        verify(modelMapper, never()).map(any(), any());
    }

    // POST
    @Test
    public void testAddUser() {

        UserInDto user = new UserInDto();
        user.setRolId(2L);

        Rol rol = new Rol();
        rol.setId(2L);

        User mapped = new User();
        User saved = new User();
        saved.setId(1L);

        when(rolRepository.findById(2L)).thenReturn(Optional.of(rol));
        when(modelMapper.map(user, User.class)).thenReturn(mapped);
        when(userRepository.save(mapped)).thenReturn(saved);

        User result = userService.addUser(user);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(rolRepository, times(1)).findById(2L);
        verify(modelMapper, times(1)).map(user, User.class);
        verify(userRepository, times(1)).save(mapped);

        assertEquals(rol, mapped.getRol());

        assertNotNull(mapped.getCreated());
    }

    @Test
    public void testAddUserFailed() {

        UserInDto user = new UserInDto();
        user.setRolId(999L);

        when(rolRepository.findById(999L)).thenReturn(Optional.empty());

        User result = userService.addUser(user);

        assertNull(result);

        verify(rolRepository, times(1)).findById(999L);
        verify(modelMapper, never()).map(any(), any());
        verify(userRepository, never()).save(any());
    }

    // PUT
    @Test
    public void testModifyUser() {
        UserInDto user = new UserInDto();
        user.setRolId(2L);

        Rol rol = new Rol();
        rol.setId(2L);

        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setPassword("oldPass");
        existingUser.setCreated(LocalDateTime.now());

        User saved = new User();
        saved.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(rolRepository.findById(2L)).thenReturn(Optional.of(rol));
        when(userRepository.save(existingUser)).thenReturn(saved);

        User result = userService.modify(1L, user);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("oldPass", existingUser.getPassword());
        assertEquals(rol, existingUser.getRol());
        assertEquals(1L, existingUser.getId());

        // VERIFY (flujo)
        verify(userRepository, times(1)).findById(1L);
        verify(rolRepository, times(1)).findById(2L);
        verify(modelMapper, times(1)).map(user, existingUser);
        verify(userRepository, times(1)).save(existingUser);
    }

    @Test
    public void testModifyUserFailed() {
        // ARRANGE
        UserInDto user = new UserInDto();
        user.setRolId(99L);

        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setPassword("oldPass");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(rolRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT
        User result = userService.modify(1L, user);

        // ASSERT
        assertNull(result);

        // VERIFY (corta antes de mapear/guardar)
        verify(userRepository, times(1)).findById(1L);
        verify(rolRepository, times(1)).findById(99L);
        verify(modelMapper, never()).map(any(), any());
        verify(userRepository, never()).save(any());
    }

    // DELETE
    @Test
    public void testDeleteUser() throws UserNotFoundException {
       Long id = 1L;

        User deleted = new User();
        deleted.setId(id);

        when(userRepository.findById(id)).thenReturn(Optional.of(deleted));

        userService.deleteUser(id);

        Mockito.verify(userRepository, times(1)).findById(id);
        Mockito.verify(userRepository, times(1)).deleteById(id);
    }

    @Test
    public void testDeleteUserFailed(){
        Long id = 1L;

        User deleted = new User();
        deleted.setId(id);

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(id));

        Mockito.verify(userRepository, times(1)).findById(id);
        Mockito.verify(userRepository, never()).deleteById(any());
    }
}
