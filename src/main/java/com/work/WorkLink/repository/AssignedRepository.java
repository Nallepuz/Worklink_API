package com.work.WorkLink.repository;
import com.work.WorkLink.model.Application;
import com.work.WorkLink.model.TurnAssigned;
import org.hibernate.id.Assigned;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface AssignedRepository extends CrudRepository<TurnAssigned, Long> {

    List<TurnAssigned> findAll();
    Optional<TurnAssigned> findById(Long id);

    List<TurnAssigned> findByComments(String comments);
    List<TurnAssigned> findByTurnCost(Float turnCost);
    List<TurnAssigned> findByConfirmed(Boolean confirmed);
}
