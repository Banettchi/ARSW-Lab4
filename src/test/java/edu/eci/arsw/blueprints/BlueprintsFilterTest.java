package edu.eci.arsw.blueprints;

import edu.eci.arsw.blueprints.filters.RedundancyFilter;
import edu.eci.arsw.blueprints.filters.UndersamplingFilter;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para los filtros de blueprints.
 * No requieren Spring Context — son tests puros de lógica.
 */
class BlueprintsFilterTest {

    // ── RedundancyFilter ──────────────────────────────────────────────────────

    @Test
    void redundancyFilter_eliminatesConsecutiveDuplicates() {
        Blueprint bp = new Blueprint("test", "bp",
                List.of(new Point(1, 1), new Point(1, 1), new Point(2, 2), new Point(2, 2), new Point(3, 3)));
        Blueprint result = new RedundancyFilter().apply(bp);
        assertEquals(3, result.getPoints().size(), "Debe quedar: (1,1), (2,2), (3,3)");
        assertEquals(new Point(1, 1), result.getPoints().get(0));
        assertEquals(new Point(2, 2), result.getPoints().get(1));
        assertEquals(new Point(3, 3), result.getPoints().get(2));
    }

    @Test
    void redundancyFilter_nonConsecutiveDuplicates_areKept() {
        Blueprint bp = new Blueprint("test", "bp",
                List.of(new Point(1, 1), new Point(2, 2), new Point(1, 1)));
        Blueprint result = new RedundancyFilter().apply(bp);
        // (1,1) aparece dos veces pero NO son consecutivas → se conservan
        assertEquals(3, result.getPoints().size());
    }

    @Test
    void redundancyFilter_emptyBlueprint_returnsUnchanged() {
        Blueprint bp = new Blueprint("test", "bp", List.of());
        Blueprint result = new RedundancyFilter().apply(bp);
        assertTrue(result.getPoints().isEmpty());
    }

    // ── UndersamplingFilter ───────────────────────────────────────────────────

    @Test
    void undersamplingFilter_keepEveryOtherPoint() {
        Blueprint bp = new Blueprint("test", "bp",
                List.of(new Point(0, 0), new Point(1, 1), new Point(2, 2),
                        new Point(3, 3), new Point(4, 4)));
        Blueprint result = new UndersamplingFilter().apply(bp);
        // índices pares: 0, 2, 4
        assertEquals(3, result.getPoints().size());
        assertEquals(new Point(0, 0), result.getPoints().get(0));
        assertEquals(new Point(2, 2), result.getPoints().get(1));
        assertEquals(new Point(4, 4), result.getPoints().get(2));
    }

    @Test
    void undersamplingFilter_twoOrFewerPoints_returnsUnchanged() {
        Blueprint bp = new Blueprint("test", "bp",
                List.of(new Point(0, 0), new Point(1, 1)));
        Blueprint result = new UndersamplingFilter().apply(bp);
        assertEquals(2, result.getPoints().size(), "Con ≤2 puntos no se filtra");
    }
}
