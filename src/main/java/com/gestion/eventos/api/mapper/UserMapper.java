package com.gestion.eventos.api.mapper;

import com.gestion.eventos.api.domain.Role;
import com.gestion.eventos.api.domain.User;
import com.gestion.eventos.api.dto.UserResponseDto;
import com.gestion.eventos.api.exception.ResourceNotFoundException;
import com.gestion.eventos.api.security.dto.RegisterDto;
import com.gestion.eventos.api.repository.RoleRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Por que cambiamos de interfaz a abstract class
// Principio de responsabilidad unica (SOLID)
// La logica de como mapear nombre de roles de Set<String> a Set<Role>
// Incluyendo la busqueda en la base de datos apartir de la inyeccion del repositorio
// Y la asignacion del role por defecto es una tarea compleja de mapeo.
// Al delegar completamente esta responsabilidad al UserMapper
// La idea es sacarle la responsabilidad al controller (simplificarlo, ya que el hace el manejo de http, validaciones de unicidad y codificación de la contraseña ) y pasarselo al mapper.
// Otra cosa ademas es que en una Interfaz no podemos inyectar un repositorio

@Mapper(componentModel = "spring")
public abstract class UserMapper {

    @Autowired
    protected RoleRepository roleRepository;

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roles", source = "registerDto.roles", qualifiedByName = "mapRolesStringsToRoles")
    @Mapping(target = "attendedEvents", ignore = true)
    public abstract User registerDtoToUser(RegisterDto registerDto);

    public abstract UserResponseDto toUserResponseDto(User user);

    public abstract List<UserResponseDto> toUserResponseDtoList(List<User> user);

    @Named("mapRolesStringsToRoles")
    public Set<Role> mapRolesStringsToRoles(Set<String> roleNames){
        if(roleNames==null || roleNames.isEmpty()){
            return roleRepository.findByName("ROLE_USER")
                    .map(Collections::singleton)
                    .orElseThrow(() -> new ResourceNotFoundException("Error: Rol 'ROLE_USER' no encontrado en la base de datos. " +
                            "Asegurate de que el rol ROLE_USER exista al iniciar la aplicación."));
        }
        return roleNames.stream()
                .map(roleName -> roleRepository.findByName(roleName).orElseThrow(
                        () -> new ResourceNotFoundException("Error: Rol no encontrado: " + roleName)
                ))
                .collect(Collectors.toSet());
    }
}
