package com.work.WorkLink.controller;

import com.work.WorkLink.Dto.TurnInDto;
import com.work.WorkLink.Dto.TurnOutDto;
import com.work.WorkLink.exception.ErrorResponse;
import com.work.WorkLink.exception.TurnsNotFoundException;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.Turns;
import com.work.WorkLink.service.TurnService;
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
public class TurnController {

    @Autowired
    private TurnService turnService;
    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/turns")
    public ResponseEntity<List<TurnOutDto>> getAll(@RequestParam(value = "name", required = false) String name,
                                                   @RequestParam(value = "priceHour", required = false) Float priceHour,
                                                   @RequestParam(value = "nights", required = false) Boolean nights)
            throws TurnsNotFoundException {
        List <TurnOutDto> turn = turnService.findAll(name, priceHour, nights);

        return ResponseEntity.ok(turn);
    }

    @GetMapping("/turns/{id}")
    public ResponseEntity<TurnOutDto> getTurnId(@PathVariable Long id) throws TurnsNotFoundException {
        TurnOutDto turn = turnService.findById(id);

        return ResponseEntity.ok(turn);
    }

    @PostMapping("/turns")
    public ResponseEntity<Turns> addTurn(@Valid @RequestBody TurnInDto turn) throws TurnsNotFoundException {
        Turns newTurn = turnService.addTurn(turn);
        return new ResponseEntity<Turns>(newTurn, HttpStatus.CREATED);
    }

    @PutMapping("/turns/{id}")
    public ResponseEntity<Turns> updateTurn(@PathVariable Long id, @Valid @RequestBody TurnInDto turn) throws TurnsNotFoundException {
        Turns newTurn = turnService.modify(id, turn);
        return ResponseEntity.ok(newTurn);
    }

    @DeleteMapping("/turns/{id}")
    public ResponseEntity<Void> deleteTurn(@PathVariable Long id) throws TurnsNotFoundException {
        turnService.deleteTurn(id);
        return ResponseEntity.noContent().build();
    }

    // MANEJO DE ERRORES
    @ExceptionHandler(TurnsNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(TurnsNotFoundException tnfe) {
        ErrorResponse errorResponse = ErrorResponse.generalError(404, "not-found", "The turn does not exist");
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
