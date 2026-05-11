package com.example.gestionclubfootball.mapper.match;


import com.example.gestionclubfootball.dto.match.ScoreRequestDTO;
import com.example.gestionclubfootball.dto.match.ScoreResponseDTO;
import com.example.gestionclubfootball.entity.match.Score;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ScoreMapper {

    ScoreResponseDTO toResponseDTO(Score score);

    @Mapping(source = "matchId", target = "match.id")
    Score toEntity(ScoreRequestDTO scoreRequestDTO);
}