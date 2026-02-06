package com.work.WorkLink.controller;
import com.work.WorkLink.Dto.RolInDto;
import com.work.WorkLink.Dto.RolOutDto;
import com.work.WorkLink.exception.ErrorResponse;
import com.work.WorkLink.exception.RolNotFoundException;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.Rol;
import com.work.WorkLink.service.RolService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class RolController {

    @Autowired
    private RolService rolService;
    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/rol")
    public List<RolOutDto> getAll(@RequestParam(value = "name", required = false) String name,
                                  @RequestParam(value = "accessLevel", required = false) Float accessLevel,
                                  @RequestParam(value = "active", required = false) Boolean active) {
        return rolService.findAll(name, accessLevel, active);
    }

    @GetMapping("/rol/{id}")
    public ResponseEntity<RolOutDto> getRolId(@PathVariable Long id) throws RolNotFoundException {
        RolOutDto rol = rolService.findById(id);

        return ResponseEntity.ok(rol);
    }

    @PostMapping("/rol")
    public ResponseEntity<Rol> addRol(@Valid @RequestBody RolInDto rol) throws RolNotFoundException {
        Rol newRol = rolService.addRol(rol);
        return new ResponseEntity<Rol>(newRol, HttpStatus.CREATED);
    }

    @PutMapping("/rol/{id}")
    public ResponseEntity<Rol> updateRol(@PathVariable Long id, @Valid @RequestBody RolInDto rol) throws RolNotFoundException {
        Rol newRol = rolService.modify(id, rol);
        return ResponseEntity.ok(newRol);
    }

    @DeleteMapping("/rol/{id}")
    public ResponseEntity<Void> deleteRol(@PathVariable Long id) throws RolNotFoundException {
        rolService.deleteRol(id);
        return ResponseEntity.noContent().build();
    }

    // MANEJO DE ERRORES
    @ExceptionHandler(RolNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(RolNotFoundException rnfe) {
        ErrorResponse errorResponse = ErrorResponse.generalError(404, "not-found", "The rol does not exist");
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleException(MethodArgumentNotValidException manve) {
        Map<String, String> errors = new HashMap<>();
        manve.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(fieldName, message);
        });

        ErrorResponse errorResponse = ErrorResponse.validationError(errors);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
}
