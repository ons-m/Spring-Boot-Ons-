package tn.esprit.autoloc.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, String id) {
        this(resource, "identifiant", id);
    }

    public ResourceNotFoundException(String resource, String attribute, Object value) {
        super(resource + " introuvable avec " + attribute + " = " + value);
    }
}
