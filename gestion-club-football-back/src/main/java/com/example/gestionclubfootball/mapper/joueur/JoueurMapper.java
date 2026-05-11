package com.example.gestionclubfootball.mapper.joueur;

import com.example.gestionclubfootball.dto.joueur.JoueurRequestDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface JoueurMapper {

    @Mapping(source = "equipe.id", target = "equipeId")
    @Mapping(source = "equipe.nom", target = "equipeNom")
    JoueurResponseDTO toResponseDTO(Joueur joueur);

    @Mapping(source = "equipeId", target = "equipe.id")
    Joueur toEntity(JoueurRequestDTO joueurRequestDTO);
}