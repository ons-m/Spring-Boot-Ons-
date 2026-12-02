package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

// Depot Spring Data pour manipuler les vehicules en base.
public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(BigDecimal tarifJournalier);

    @Query("SELECT v FROM Vehicule v WHERE v.immatriculation = :immatriculation")
    List<Vehicule> findByImmatriculationWithJpql(@Param("immatriculation") String immatriculation);

    @Query("SELECT v FROM Vehicule v WHERE v.agence.effectif >= :effectif")
    List<Vehicule> findByAgenceEffectifGreaterThanEqual(@Param("effectif") int effectif);

    @Query("SELECT DISTINCT v.marque FROM Vehicule v ORDER BY v.marque ASC")
    List<String> findDistinctMarques();

    @Query("SELECT v FROM Vehicule v WHERE v.tarifJournalier > (SELECT AVG(v2.tarifJournalier) FROM Vehicule v2) "
            + "ORDER BY v.tarifJournalier DESC")
    List<Vehicule> findAboveAverageTarifJournalier();

}
