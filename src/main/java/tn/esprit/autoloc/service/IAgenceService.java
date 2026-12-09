package tn.esprit.autoloc.service;

import tn.esprit.autoloc.repository.AgenceEffectifDto;
import java.util.List;

public interface IAgenceService extends IBasicAgenceService {

    List<AgenceEffectifDto> getAllWithEmployeeCount();

    @SuppressWarnings("unused") // Appel?e p?riodiquement par Spring Scheduler via l'impl?mentation.
    void checkEffectif();
}
