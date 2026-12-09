package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.AgenceVehiculesCountDto;

import java.util.List;

public interface IBasicAgenceService extends IGenericService<Agence, Long> {

    boolean hasVehicules(Long id);

    Agence findByNomExact(String nom);

    List<Agence> findByAdresseContaining(String adresse);

    List<AgenceVehiculesCountDto> findAgencesWithVehicleCount();

    Agence updateAvecEmployes(Long id, Agence agence, List<Employe> nouveauxEmployes);
}
