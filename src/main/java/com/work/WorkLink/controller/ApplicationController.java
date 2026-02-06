package com.work.WorkLink.controller;
import com.work.WorkLink.Dto.ApplicationInDto;
import com.work.WorkLink.Dto.ApplicationOutDto;
import com.work.WorkLink.exception.ApplicationNotFoundException;
import com.work.WorkLink.exception.ErrorResponse;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.Application;
import com.work.WorkLink.service.ApplicationService;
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
public class                                                                                    ApplicationController {

    @Autowired
    private ApplicationService applicationService;
    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/application")
    public ResponseEntity<List<ApplicationOutDto>> getAll(@RequestParam(value = "type", required = false) String type,
                                                    @RequestParam(value = "status", required = false) String status,
                                                    @RequestParam(value = "urgent", required = false) Boolean urgent) throws ApplicationNotFoundException {
        List<ApplicationOutDto> application = applicationService.findAll(type, status, urgent);

        return ResponseEntity.ok(application);
    }

    @GetMapping("/application/{id}")
    public ResponseEntity<ApplicationOutDto> getApplicationId(@PathVariable Long id) throws ApplicationNotFoundException {
        ApplicationOutDto application = applicationService.findById(id);

        return ResponseEntity.ok(application);
    }

    @PostMapping("/application")
    public ResponseEntity<Application> addApplication(@Valid @RequestBody ApplicationInDto application) throws ApplicationNotFoundException {
        Application newApplication = applicationService.addApp(application);
        return new ResponseEntity<Application>(newApplication, HttpStatus.CREATED);
    }

    @PutMapping("/application/{id}")
    public ResponseEntity<Application> updateApplication(@PathVariable Long id, @Valid @RequestBody ApplicationInDto application) throws ApplicationNotFoundException {
        Application newApplication = applicationService.modify(id, application);
        return ResponseEntity.ok(newApplication);
    }

    @DeleteMapping("/application/{id}")
    public ResponseEntity<Void> deleteApplication(@PathVariable Long id) throws ApplicationNotFoundException {
        applicationService.deleteApp(id);
        return ResponseEntity.noContent().build();
    }


    // ***************************************************
    @GetMapping("/user/{userId}")
    public List<ApplicationOutDto> getByUser(@PathVariable Long userId) {
        return applicationService.findByUser(userId);
    }
    // ***************************************************

    // MANEJO DE ERRORES
    @ExceptionHandler(ApplicationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(ApplicationNotFoundException anfe) {
        ErrorResponse errorResponse = ErrorResponse.generalError(404, "not-found", "The application does not exist");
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
