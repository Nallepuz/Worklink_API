package com.work.WorkLink.service;
import com.work.WorkLink.Dto.ApplicationInDto;
import com.work.WorkLink.Dto.ApplicationOutDto;
import com.work.WorkLink.exception.ApplicationNotFoundException;
import com.work.WorkLink.model.Application;
import com.work.WorkLink.model.Rol;
import com.work.WorkLink.model.User;
import com.work.WorkLink.repository.ApplicationRepository;
import com.work.WorkLink.repository.RolRepository;
import com.work.WorkLink.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RolRepository rolRepository;
    @Autowired
    private UserRepository userRepository;

    // GET
    public List<ApplicationOutDto> findAll(String type, String status, Boolean urgent)throws ApplicationNotFoundException {
        List<Application> applications = applicationRepository.findAll();

        if (type != null) {
            applications = applications.stream()
                    .filter(application -> type.equals(application.getType()))
                    .toList();
        }

        if (status != null) {
            applications = applications.stream()
                    .filter(application -> status.equals(application.getStatus()))
                    .toList();
        }

        if (urgent != null) {
            applications = applications.stream()
                    .filter(application -> application.getUrgent().equals(urgent))
                    .toList();
        }

        return modelMapper.map(applications, new TypeToken<List<ApplicationOutDto>>() {}.getType());
    }

    public ApplicationOutDto findById(Long id) throws ApplicationNotFoundException{
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found"));

        return modelMapper.map(application, ApplicationOutDto.class);
    }

    // POST
    public Application addApp(ApplicationInDto application) throws ApplicationNotFoundException{
        Long userId = application.getUserId();
        Long resolverId = application.getResolverId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("User not found"));;
        User resolver = userRepository.findById(resolverId)
                .orElseThrow(() -> new ApplicationNotFoundException("resolver not found"));

        Application newApp = modelMapper.map(application, Application.class);
        newApp.setUser(user);
        newApp.setResolver(resolver);

        return applicationRepository.save(newApp);
    }

    // PUT
    public Application modify(Long id, ApplicationInDto application)throws ApplicationNotFoundException {
        Application newApplication = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found"));

        Long userId = application.getUserId();
        Long resolverId = application.getResolverId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("User not found"));
        User resolver = userRepository.findById(resolverId)
                .orElseThrow(() -> new ApplicationNotFoundException("Resolver not found"));

        modelMapper.map(application, newApplication);

        //LocalTime fromTime = newApplication.getFromTime();
        //LocalTime toTime = newApplication.getToTime();

        newApplication.setUser(user);
        newApplication.setResolver(resolver);
        newApplication.setResolved(LocalDateTime.now());
       //newApplication.setFromTime(fromTime);
        // newApplication.setToTime(toTime);
        newApplication.setFromTime(application.getFromTime());
        newApplication.setToTime(application.getToTime());

        return applicationRepository.save(newApplication);
    }

    // DELETE
    public void deleteApp(Long id) throws ApplicationNotFoundException{
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found"));;

        applicationRepository.deleteById(id);
    }

    // ********************************************************************************
    public List<ApplicationOutDto> findByUser(Long userId) {
        List<Application> applications = applicationRepository.findByUserId(userId);
        return modelMapper.map(applications, new TypeToken<List<ApplicationOutDto>>() {}.getType());
    }

    // ********************************************************************************
}
