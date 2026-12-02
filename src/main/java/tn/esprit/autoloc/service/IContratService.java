package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;
import java.util.List;

public interface IContratService extends IGenericService<Contrat, Long> {

    List<Contrat> findSignedInCurrentYear();
}
