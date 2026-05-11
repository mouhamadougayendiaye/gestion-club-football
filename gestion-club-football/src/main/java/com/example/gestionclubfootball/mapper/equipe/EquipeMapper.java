package com.example.gestionclubfootball.mapper.equipe;

import com.example.gestionclubfootball.dto.equipe.EquipeRequestDTO;
import com.example.gestionclubfootball.dto.equipe.EquipeResponseDTO;
import com.example.gestionclubfootball.entity.equipe.Equipe;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface EquipeMapper {

    EquipeResponseDTO toResponseDTO(Equipe equipe);
    Equipe toEntity(EquipeRequestDTO equipeResponseDTO);
}