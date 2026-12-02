package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    Vehicule desaffecterAgence(Long idVehicule);
    Vehicule affecterAgence(Long idVehicule, Long idAgence);
    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    double calculTarif(Vehicule vehicule, int jours, VehiculeOffre offre);

    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal tarifJournalier);

    Vehicule findByImmatriculation(String immatriculation);

    List<Vehicule> findByAgenceEffectifGreaterThanEqual(int effectif);

    List<String> listMarques();

    List<Vehicule> findAboveAverageTarifJournalier();

    Vehicule ajouterVehiculeParDefaut(Long idAgence);
}
