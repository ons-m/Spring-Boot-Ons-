package tn.esprit.autoloc.io;

import java.util.logging.Logger;

public class AgenceLoggerReporter implements IAgenceReporter {
    Logger logger = Logger.getLogger(getClass().getName());
    @Override
    public void putHeader(String msg) {
        logger.info(msg);
    }

    @Override
    public void putTarif(String msg) {
        logger.info(msg);
    }

    @Override
    public void putEffectif(String msg) {
        logger.info(msg);
    }

    @Override
    public String getString() {
        return "";
    }
}
