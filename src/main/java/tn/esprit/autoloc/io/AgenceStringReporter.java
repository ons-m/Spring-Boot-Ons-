package tn.esprit.autoloc.io;

public class AgenceStringReporter implements IAgenceReporter {
    StringBuilder builder = new StringBuilder();
    @Override
    public void putHeader(String msg) {
        builder.append(msg);
    }

    @Override
    public void putTarif(String msg) {
        builder.append(msg);
    }

    @Override
    public void putEffectif(String msg) {
        builder.append(msg);
    }

    @Override
    public String getString() {
        return builder.toString();
    }
}
