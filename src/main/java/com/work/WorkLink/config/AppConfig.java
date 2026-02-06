package com.work.WorkLink.config;

import com.work.WorkLink.Dto.AssignedOutDto;
import com.work.WorkLink.Dto.UserOutDto;
import com.work.WorkLink.model.TurnAssigned;
import com.work.WorkLink.model.User;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);

        // User -> UserDto
        modelMapper.typeMap(User.class, UserOutDto.class)
                .addMappings(m -> m.map(
                        src -> src.getRol().getId(),                                // de dónde saca el dato
                        UserOutDto::setRolId                                                // a qué campo del DTO lo mete
                ));

        // Assigned -> AssignedDto
        modelMapper.typeMap(TurnAssigned.class, AssignedOutDto.class)
                .addMappings(m -> {
                    m.map(src -> src.getUser().getId(), AssignedOutDto::setUserId);
                    m.map(src -> src.getTurn().getId(), AssignedOutDto::setTurnId);
                });

        return modelMapper;
    }
}
