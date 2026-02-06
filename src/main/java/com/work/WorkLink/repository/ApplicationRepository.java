package com.work.WorkLink.repository;

import com.work.WorkLink.model.Application;
import com.work.WorkLink.model.Turns;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends CrudRepository<Application, Long> {

    List<Application> findAll();
    Optional<Application> findById(Long id);
    List<Application> findByType(String type);
    List<Application> findByStatus(String status);
    List<Application> findByUrgent(boolean urgent);
    List<Application> findByUserId(Long userId);

}
