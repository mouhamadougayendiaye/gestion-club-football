package com.example.gestionclubfootball.mapper.match;


import com.example.gestionclubfootball.dto.match.MatchRequestDTO;
import com.example.gestionclubfootball.dto.match.MatchResponseDTO;
import com.example.gestionclubfootball.entity.match.Match;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MatchMapper {

    @Mapping(source = "entraineur.id", target = "entraineurId")
    @Mapping(source = "entraineur.nom", target = "entraineurNom")
    @Mapping(source = "entraineur.prenom", target = "entraineurPrenom")
    @Mapping(source = "score", target = "score")
    MatchResponseDTO toResponseDTO(Match match);

    @Mapping(source = "entraineurId", target = "entraineur.id")
    Match toEntity(MatchRequestDTO matchRequestDTO);
}