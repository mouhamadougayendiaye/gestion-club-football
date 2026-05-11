package com.example.gestionclubfootball.mapper.transfert;


import com.example.gestionclubfootball.dto.transfert.TransfertRequestDTO;
import com.example.gestionclubfootball.dto.transfert.TransfertResponseDTO;
import com.example.gestionclubfootball.entity.transfert.Transfert;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransfertMapper {

    @Mapping(source = "joueur.id", target = "joueurId")
    @Mapping(source = "joueur.nom", target = "joueurNom")
    @Mapping(source = "joueur.prenom", target = "joueurPrenom")
    TransfertResponseDTO toResponseDTO(Transfert transfert);

    @Mapping(source = "joueurId", target = "joueur.id")
    Transfert toEntity(TransfertRequestDTO transfertRequestDTO);
}