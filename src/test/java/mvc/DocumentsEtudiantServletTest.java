package mvc;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DocumentsEtudiantServletTest {
    @Test void anneeScolaireRespecteLaRentreeDeSeptembre() {
        assertEquals("2026 / 2027", DocumentsEtudiantServlet.anneeScolaire(LocalDate.of(2026, 9, 1)));
        assertEquals("2026 / 2027", DocumentsEtudiantServlet.anneeScolaire(LocalDate.of(2027, 8, 31)));
        assertEquals("2027 / 2028", DocumentsEtudiantServlet.anneeScolaire(LocalDate.of(2027, 9, 1)));
    }
}

