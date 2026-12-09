package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceVehiculesCountDto;

import java.util.List;

// JpaRepository fournit CrudRepository + tri + pagination.
// Le nom commence par I uniquement parce que l'atelier impose cette convention.
public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    @Query("SELECT new tn.esprit.autoloc.repository.AgenceEffectifDto(a.nom, a.effectif, COUNT(e)) "
            + "FROM Agence a LEFT JOIN a.employes e GROUP BY a.idAgence, a.nom, a.effectif ORDER BY a.nom ASC")
    List<AgenceEffectifDto> findAllWithEmployeeCount();

    List<Agence> findByNom(String nom);

    List<Agence> findByAdresseContainingIgnoreCase(String adresse);

    @Query("SELECT new tn.esprit.autoloc.web.dto.AgenceVehiculesCountDto(a.nom, COUNT(v)) "
            + "FROM Agence a LEFT JOIN a.vehicules v GROUP BY a.idAgence, a.nom ORDER BY a.nom ASC")
    List<AgenceVehiculesCountDto> countVehiculesByAgence();
}
