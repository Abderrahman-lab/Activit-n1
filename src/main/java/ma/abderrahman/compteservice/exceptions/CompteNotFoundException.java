package ma.abderrahman.compteservice.exceptions;

public class CompteNotFoundException extends RuntimeException {

    public CompteNotFoundException(String id) {
        super("Compte introuvable : " + id);
    }
}
