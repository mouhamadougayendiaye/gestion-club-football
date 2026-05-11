package com.example.gestionclubfootball.mapper.staff;

import com.example.gestionclubfootball.dto.staff.AdministrateurRequestDTO;
import com.example.gestionclubfootball.dto.staff.AdministrateurResponseDTO;
import com.example.gestionclubfootball.entity.staff.Administrateur;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AdministrateurMapper {

    @Mapping(source = "equipe.nom", target = "equipeNom")
    AdministrateurResponseDTO toResponseDTO(Administrateur administrateur);

    @Mapping(source = "equipeId", target = "equipe.id")
    Administrateur toEntity(AdministrateurRequestDTO administrateurRequestDTO);
}