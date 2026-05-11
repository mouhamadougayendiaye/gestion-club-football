package com.example.gestionclubfootball.mapper.staff;

import com.example.gestionclubfootball.dto.staff.MedecinRequestDTO;
import com.example.gestionclubfootball.dto.staff.MedecinResponseDTO;
import com.example.gestionclubfootball.entity.staff.Medecin;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MedecinMapper {

    @Mapping(source = "equipe.nom", target = "equipeNom")
    MedecinResponseDTO toResponseDTO(Medecin medecin);

    @Mapping(source = "equipeId", target = "equipe.id")
    Medecin toEntity(MedecinRequestDTO medecinRequestDTO);
}