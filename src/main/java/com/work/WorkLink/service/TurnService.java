package com.work.WorkLink.service;
import com.work.WorkLink.Dto.TurnInDto;
import com.work.WorkLink.Dto.TurnOutDto;
import com.work.WorkLink.exception.RolNotFoundException;
import com.work.WorkLink.exception.TurnsNotFoundException;
import com.work.WorkLink.exception.UserNotFoundException;
import com.work.WorkLink.model.Turns;
import com.work.WorkLink.repository.TurnRepository;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TurnService {

    @Autowired
    private TurnRepository turnRepository;
    @Autowired
    private ModelMapper modelMapper;

    // GET
    public List<TurnOutDto> findAll(String name, Float priceHour, Boolean nights)throws TurnsNotFoundException {
        List<Turns> turns = turnRepository.findAll();

        if (name != null) {
            turns = turns.stream()
                    .filter(turn -> turn.getName().equals(name))
                    .toList();
        }

        if (priceHour != null) {
            turns = turns.stream()
                    .filter(turn -> priceHour.equals(turn.getPriceHour()))
                    .toList();
        }

        if (nights != null) {
            turns = turns.stream()
                    .filter(turn -> turn.getNights().equals(nights))
                    .toList();
        }

        return modelMapper.map(turns, new TypeToken<List<TurnOutDto>>() {}.getType());
    }

    public TurnOutDto findById(Long id) throws TurnsNotFoundException {
        Turns turn = turnRepository.findById(id)
                .orElseThrow(() -> new TurnsNotFoundException("Turn not-found"));

        return modelMapper.map(turn, TurnOutDto.class);
    }

    // POST
    public Turns addTurn(TurnInDto turn) throws TurnsNotFoundException {
        Turns newTurn = modelMapper.map(turn, Turns.class);
        return turnRepository.save(newTurn);
    }

    // PUT
    public Turns modify(Long id, TurnInDto turn) throws TurnsNotFoundException {
        Turns existingTurn = turnRepository.findById(id)
                .orElseThrow(() -> new TurnsNotFoundException("Turn not-found"));

        modelMapper.map(turn, existingTurn);
        existingTurn.setId(id);

        return turnRepository.save(existingTurn);
    }

    // DELETE
    public void deleteTurn(Long id) throws TurnsNotFoundException {
        Turns existingTurn = turnRepository.findById(id)
                .orElseThrow(() -> new TurnsNotFoundException("Turn not-found"));
        turnRepository.deleteById(id);
    }
}
