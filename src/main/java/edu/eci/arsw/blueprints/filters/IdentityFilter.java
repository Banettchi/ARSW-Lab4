package edu.eci.arsw.blueprints.filters;

import edu.eci.arsw.blueprints.model.Blueprint;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Filtro por defecto: devuelve el plano sin modificar.
 * Se activa cuando ningún perfil de filtro (redundancy / undersampling) está habilitado.
 * @Primary garantiza que Spring inyecte este bean por defecto cuando hay múltiples implementaciones.
 */
@Component
@Primary
public class IdentityFilter implements BlueprintsFilter {
    @Override
    public Blueprint apply(Blueprint bp) { return bp; }
}
