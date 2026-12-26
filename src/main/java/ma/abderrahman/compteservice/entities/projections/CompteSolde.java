package ma.abderrahman.compteservice.entities.projections;

import ma.abderrahman.compteservice.entities.Compte;
import org.springframework.data.rest.core.config.Projection;

import java.math.BigDecimal;

@Projection(name = "solde", types = Compte.class)
public interface CompteSolde {

    BigDecimal getSolde();

    String getDevise();
}
