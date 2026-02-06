package com.work.WorkLink.service;
import com.work.WorkLink.Dto.RolInDto;
import com.work.WorkLink.Dto.RolOutDto;
import com.work.WorkLink.exception.RolNotFoundException;
import com.work.WorkLink.model.Rol;
import com.work.WorkLink.repository.RolRepository;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RolService {

    @Autowired
    private RolRepository rolRepository;
    @Autowired
    private ModelMapper modelMapper;

    // GET
    public List<RolOutDto> findAll(String name, Float accessLevel, Boolean active) throws RolNotFoundException {
        List<Rol> rols = rolRepository.findAll();
        if (name != null && !name.isBlank()) {
            rols = rols.stream()
                    .filter(rol -> name.equals(rol.getName()))
                    .toList();
        }
        if (accessLevel != null) {
            rols = rols.stream()
                    .filter(rol -> accessLevel.equals(rol.getAccessLevel()))
                    .toList();
        }
        if (active != null) {
            rols = rols.stream()
                    .filter(rol -> rol.getActive().equals(active))
                    .toList();
        }


        return modelMapper.map(rols, new TypeToken<List<RolOutDto>>() {}.getType());
    }

    public RolOutDto findById(Long id) throws RolNotFoundException {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new RolNotFoundException("Rol Not-Found"));
        return modelMapper.map(rol, RolOutDto.class);
    }

    // POST
    public Rol addRol(RolInDto rol) throws RolNotFoundException {
        Rol newRol = modelMapper.map(rol, Rol.class);
        rol.setCreated(LocalDateTime.now());

        return rolRepository.save(newRol);
    }

    // PUT
    public Rol modify(Long id, RolInDto rol) throws RolNotFoundException {
        Rol existingRol = rolRepository.findById(id)
                .orElseThrow(() -> new RolNotFoundException("Rol Not-Found"));

        LocalDateTime created = existingRol.getCreated();

        modelMapper.map(rol, existingRol);
        existingRol.setId(id);
        existingRol.setCreated(created);

        return rolRepository.save(existingRol);
    }

    // DELETE
    public void deleteRol(Long id) throws RolNotFoundException {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new RolNotFoundException("Rol Not-Found"));

        rolRepository.deleteById(id);
    }


}
