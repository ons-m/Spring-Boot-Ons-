package tn.esprit.autoloc.exception;

public class MultipleResultsException extends RuntimeException {

    public MultipleResultsException(String resource, String attribute, Object value) {
        super("Plusieurs " + resource + "s trouvent avec " + attribute + " = " + value);
    }
}
