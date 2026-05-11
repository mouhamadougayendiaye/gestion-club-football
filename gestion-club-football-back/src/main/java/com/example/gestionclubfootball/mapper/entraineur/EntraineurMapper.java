package com.example.gestionclubfootball.mapper.entraineur;

import com.example.gestionclubfootball.dto.entraineur.EntraineurRequestDTO;
import com.example.gestionclubfootball.dto.entraineur.EntraineurResponseDTO;
import com.example.gestionclubfootball.entity.entraineur.Entraineur;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EntraineurMapper {

    @Mapping(source = "equipe.nom", target = "equipeNom")
    EntraineurResponseDTO toResponseDTO(Entraineur entraineur);

    @Mapping(source = "equipeId", target = "equipe.id")
    Entraineur toEntity(EntraineurRequestDTO entraineurRequestDTO);
}