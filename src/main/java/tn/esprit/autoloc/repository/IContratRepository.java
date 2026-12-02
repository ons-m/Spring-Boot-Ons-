package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;

import org.springframework.data.jpa.repository.Query;
import java.util.List;

// Depot Spring Data pour manipuler les contrats en base.
public interface IContratRepository extends JpaRepository<Contrat, Long> {

    @Query("SELECT c FROM Contrat c WHERE FUNCTION('YEAR', c.dateSignature) = FUNCTION('YEAR', CURRENT_DATE) "
            + "ORDER BY c.dateSignature ASC")
    List<Contrat> findSignedInCurrentYear();
}
