package com.work.WorkLink.service;

import com.work.WorkLink.Dto.UserInDto;
import com.work.WorkLink.Dto.UserOutDto;
import com.work.WorkLink.exception.RolNotFoundException;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.Rol;
import com.work.WorkLink.model.User;
import com.work.WorkLink.repository.RolRepository;
import com.work.WorkLink.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RolRepository rolRepository;

    // GET
    public List<UserOutDto> findAll(String email, String name, Boolean active) throws UserNotFoundException {

        List<User> users = userRepository.findAll();

        if (email != null && !email.isBlank()) {
            users = users.stream()
                    .filter(user -> email.equals(user.getEmail()))
                    .toList();
        }
        if (name != null && !name.isBlank()) {
            users = users.stream()
                    .filter(user -> name.equals(user.getName()))
                    .toList();
        }
        if (active != null) {
            users = users.stream()
                    .filter(user -> user.isActive() == active)
                    .toList();
        }

        return modelMapper.map(users,new TypeToken<List<UserOutDto>>() {}.getType());
}

    public UserOutDto findById(Long id) throws UserNotFoundException {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("User not found"));
    return modelMapper.map(user, UserOutDto.class);
}

    // POST
    public User addUser(UserInDto user) throws UserNotFoundException {
        Long rolId = user.getRolId();
        Rol rol = rolRepository.findById(rolId).orElse(null);
        if (rol == null) {
            return null;
        }

        User newUser = modelMapper.map(user, User.class);
        newUser.setRol(rol);

        newUser.setCreated(LocalDateTime.now());
        return userRepository.save(newUser);
    }

    // PUT
    public User modify(Long id, UserInDto user) throws UserNotFoundException {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User Not-Found"));

        // Buscamos el objeto Rol
        Long rolId = user.getRolId();
        Rol rol = rolRepository.findById(rolId).orElse(null);
        if (rol == null) {
            return null;
        }

        String newPassword = user.getPassword();
        if (newPassword == null || newPassword.isBlank()) {
            user.setPassword(existingUser.getPassword());
        }

        modelMapper.map(user, existingUser);

        existingUser.setRol(rol);
        existingUser.setId(id);

        return userRepository.save(existingUser);
    }

    // DELETE
    public void deleteUser(Long id) throws UserNotFoundException {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        userRepository.deleteById(id);
    }
}
