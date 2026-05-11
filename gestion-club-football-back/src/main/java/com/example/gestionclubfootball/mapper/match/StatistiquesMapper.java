package com.example.gestionclubfootball.mapper.match;


import com.example.gestionclubfootball.dto.match.StatistiquesRequestDTO;
import com.example.gestionclubfootball.dto.match.StatistiquesResponseDTO;
import com.example.gestionclubfootball.entity.match.Statistiques;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StatistiquesMapper {

    @Mapping(source = "match.dateMatch", target = "dateMatch")
    @Mapping(source = "match.lieu", target = "lieu")
    StatistiquesResponseDTO toResponseDTO(Statistiques statistiques);

    @Mapping(source = "matchId", target = "match.id")
    Statistiques toEntity(StatistiquesRequestDTO statistiquesRequestDTO);
}