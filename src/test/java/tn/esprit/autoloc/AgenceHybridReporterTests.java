package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.io.AgenceHybridReporter;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AgenceHybridReporterTests {

    @Test
    void separatesTextReportLines() {
        AgenceHybridReporter reporter = new AgenceHybridReporter();
        reporter.putTarif("Tarif total : 300.0");
        reporter.putEffectif("Effectif : 2");

        assertEquals("Tarif total : 300.0" + System.lineSeparator() + "Effectif : 2", reporter.getString());
    }
}
