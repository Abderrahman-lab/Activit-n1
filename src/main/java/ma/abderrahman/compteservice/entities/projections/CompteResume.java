package ma.abderrahman.compteservice.entities.projections;

import ma.abderrahman.compteservice.entities.Compte;
import ma.abderrahman.compteservice.enums.TypeCompte;
import org.springframework.data.rest.core.config.Projection;

@Projection(name = "resume", types = Compte.class)
public interface CompteResume {

    String getId();

    TypeCompte getType();
}
