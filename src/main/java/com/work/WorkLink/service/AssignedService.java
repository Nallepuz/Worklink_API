package com.work.WorkLink.service;
import com.work.WorkLink.Dto.AssignedInDto;
import com.work.WorkLink.Dto.AssignedOutDto;
import com.work.WorkLink.exception.TurnAssignedNotFoundException;
import com.work.WorkLink.model.TurnAssigned;
import com.work.WorkLink.model.Turns;
import com.work.WorkLink.model.User;
import com.work.WorkLink.repository.AssignedRepository;
import com.work.WorkLink.repository.TurnRepository;
import com.work.WorkLink.repository.UserRepository;
import org.hibernate.id.Assigned;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
public class AssignedService {

    @Autowired
    private AssignedRepository assignedRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TurnRepository turnRepository;

    // GET
    public List<AssignedOutDto> findAll(String comments, Float turnCost, Boolean confirmed)throws TurnAssignedNotFoundException {
        List<TurnAssigned> assigned = assignedRepository.findAll();

        if (comments != null) {
            assigned = assigned.stream()
                    .filter(a -> comments.equals(a.getComments()))
                    .toList();
        }

        if (turnCost != null) {
            assigned = assigned.stream()
                    .filter(a -> turnCost.equals(a.getTurnCost()))
                    .toList();
        }

        if (confirmed != null) {
            assigned = assigned.stream()
                    .filter(a -> a.isConfirmed() == confirmed)
                    .toList();
        }

        return modelMapper.map(assigned, new TypeToken<List<AssignedOutDto>>() {}.getType());
    }

    public AssignedOutDto findById(Long id)throws TurnAssignedNotFoundException {
        TurnAssigned assigned = assignedRepository.findById(id)
                .orElseThrow(() -> new TurnAssignedNotFoundException("Turn assigned not found"));

        return modelMapper.map(assigned, AssignedOutDto.class);
    }

    // POST
    public TurnAssigned addAssigned(AssignedInDto assigned)throws TurnAssignedNotFoundException {
        Long userId = assigned.getUserId();
        Long turnId = assigned.getTurnId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new TurnAssignedNotFoundException("User not found"));
        Turns turn = turnRepository.findById(turnId)
                .orElseThrow(() -> new TurnAssignedNotFoundException("Turn not found"));

        TurnAssigned newAssigned = modelMapper.map(assigned, TurnAssigned.class);
        newAssigned.setUser(user);
        newAssigned.setTurn(turn);

        return assignedRepository.save(newAssigned);
    }

    // PUT
    public TurnAssigned modify(Long id, AssignedInDto assigned)throws TurnAssignedNotFoundException {
        TurnAssigned existingAssigned = assignedRepository.findById(id)
                .orElseThrow(() -> new TurnAssignedNotFoundException("Turn assigned not found"));

        Long userId = assigned.getUserId();
        Long turnId = assigned.getTurnId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new TurnAssignedNotFoundException("User not found"));
        Turns turn = turnRepository.findById(turnId)
                .orElseThrow(() -> new TurnAssignedNotFoundException("Turn not found"));

        modelMapper.map(assigned, existingAssigned);

        existingAssigned.setUser(user);
        existingAssigned.setTurn(turn);

        return assignedRepository.save(existingAssigned);
    }

    // DELETE
    public void deleteAssigned(Long id)throws TurnAssignedNotFoundException {
        TurnAssigned assigned = assignedRepository.findById(id)
                .orElseThrow(() -> new TurnAssignedNotFoundException("Turn assigned not found"));
        assignedRepository.deleteById(id);
    }

}
