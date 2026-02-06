package com.work.WorkLink.controller;
import com.work.WorkLink.Dto.AssignedInDto;
import com.work.WorkLink.Dto.AssignedOutDto;
import com.work.WorkLink.exception.ErrorResponse;
import com.work.WorkLink.exception.TurnAssignedNotFoundException;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.TurnAssigned;
import com.work.WorkLink.repository.AssignedRepository;
import com.work.WorkLink.service.AssignedService;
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
public class AssignedController {

    @Autowired
    private AssignedService assignedService;
    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/assigned")
    public ResponseEntity<List<AssignedOutDto>> getAll(@RequestParam(value = "comments", required = false) String comments,
                                                       @RequestParam(value = "turnCost", required = false) Float turnCost,
                                                       @RequestParam(value = "confirmed", required = false) Boolean confirmed)
            throws TurnAssignedNotFoundException {
        List<AssignedOutDto> assigned = assignedService.findAll(comments, turnCost, confirmed);
        return ResponseEntity.ok(assigned);
    }

    @GetMapping("/assigned/{id}")
    public ResponseEntity<AssignedOutDto> getById(@PathVariable Long id) throws TurnAssignedNotFoundException{
        AssignedOutDto assigned = assignedService.findById(id);
        return ResponseEntity.ok(assigned);
    }

    @PostMapping("/assigned")
    public ResponseEntity<TurnAssigned> addAssigned(@Valid @RequestBody AssignedInDto assigned)throws TurnAssignedNotFoundException {
        TurnAssigned newAssigned = assignedService.addAssigned(assigned);
        return new ResponseEntity<TurnAssigned>(newAssigned, HttpStatus.CREATED);
    }

    @PutMapping("/assigned/{id}")
    public ResponseEntity<TurnAssigned> modify(@PathVariable Long id, @Valid @RequestBody AssignedInDto assigned) throws TurnAssignedNotFoundException{
        TurnAssigned newAssigned = assignedService.modify(id, assigned);
        return ResponseEntity.ok(newAssigned);
    }

    @DeleteMapping("/assigned/{id}")
    public ResponseEntity<Void> deleteAssigned(@PathVariable Long id) throws TurnAssignedNotFoundException{
        assignedService.deleteAssigned(id);
        return ResponseEntity.noContent().build();
    }

    // MANEJO DE ERRORES
    @ExceptionHandler(TurnAssignedNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(TurnAssignedNotFoundException tanfe) {
        ErrorResponse errorResponse = ErrorResponse.generalError(404, "not-found", "The turn assigned does not exist");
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
