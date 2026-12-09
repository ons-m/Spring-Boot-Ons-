package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import java.util.List;
import java.util.ArrayList;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.AgenceEffectifDto;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.exception.MultipleResultsException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.web.dto.AgenceVehiculesCountDto;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService, ISimulationAgenceService {

    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;
    private final IAgenceService agenceServiceProxy;
    private final IAgenceRepository agenceRepository;

    public AgenceServiceImpl(IAgenceRepository repository, IVehiculeService vehiculeService,
            IEmployeService employeService,
            @Lazy IAgenceService agenceServiceProxy) {
        super(repository);
        this.agenceRepository = repository;
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
        this.agenceServiceProxy = agenceServiceProxy;
    }

    @Override
    @ReportBehavior(type = ReportType.LOGGER)
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        double total = 0;

        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }

        // La Factory choisit l'affichage ; le calcul ne depend pas du mode de rapport.
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader("Rapport agence : " + agence.getNom());
        reporter.putTarif("Tarif total : " + total);
        reporter.putEffectif("Effectif : " + agence.getEffectif());
        return reporter.getString();
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return agence != null
                && Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getVille())
                && Utils.isNotEmpty(agence.getAdresse())
                && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    @Transactional
    public Agence update(Long id, Agence agence) {
        if (agence != null && agence.getIdAgence() != null && !id.equals(agence.getIdAgence())) {
            throw new IllegalArgumentException("L'identifiant du corps doit correspondre a celui de l'URL");
        }
        return super.update(id, agence);
    }

    @Override
    @Transactional
    public Agence updateAvecEmployes(Long id, Agence agence, List<Employe> nouveauxEmployes) {
        Agence existante = agenceServiceProxy.update(id, agence);
        if (nouveauxEmployes == null) {
            throw new IllegalArgumentException("La liste des nouveaux employes est obligatoire");
        }
        for (Employe employe : nouveauxEmployes) {
            // La validation reste dans le service employe : une erreur annule toute l'operation.
            Employe cree = employeService.create(employe);
            existante.ajouterEmploye(cree);
        }
        existante.setEffectif(existante.getEmployes().size());
        return existante;
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Agence agence = findById(id);
        // Les cles etrangeres appartiennent aux enfants : on les detache sans les supprimer.
        agence.getVehicules().forEach(vehicule -> vehicule.setAgence(null));
        new ArrayList<>(agence.getEmployes()).forEach(agence::retirerEmploye);
        super.deleteById(id);
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    @Override
    public Agence findByNomExact(String nom) {
        List<Agence> agences = agenceRepository.findByNom(nom);
        if (agences.isEmpty()) {
            throw new ResourceNotFoundException("Agence", "nom", nom);
        }
        if (agences.size() > 1) {
            throw new MultipleResultsException("agence", "nom", nom);
        }
        return agences.get(0);
    }

    @Override
    public List<Agence> findByAdresseContaining(String adresse) {
        return agenceRepository.findByAdresseContainingIgnoreCase(adresse);
    }

    @Override
    public List<AgenceVehiculesCountDto> findAgencesWithVehicleCount() {
        return agenceRepository.countVehiculesByAgence();
    }

    @Override
    public List<AgenceEffectifDto> getAllWithEmployeeCount() {
        return agenceRepository.findAllWithEmployeeCount();
    }

    @Override
    @Scheduled(fixedRate = 15_000)
    @ReportBehavior(type = ReportType.LOGGER)
    public void checkEffectif() {
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader("V?rification de l'effectif en cours...");
        for (AgenceEffectifDto agence : getAllWithEmployeeCount()) {
            if (agence.effectif() != agence.nbEmployes()) {
                reporter.putEffectif("Incoh?rence pour l'agence " + agence.nomAgence()
                        + " : effectif d?clar?=" + agence.effectif()
                        + ", nombre d'employ?s=" + agence.nbEmployes());
            }
        }
    }
}
