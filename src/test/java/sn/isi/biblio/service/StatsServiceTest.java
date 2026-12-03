package sn.isi.biblio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sn.isi.biblio.dao.impl.StatsDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.statistics.CategoryLoanCount;
import sn.isi.biblio.model.statistics.TopBorrowedBook;
import sn.isi.biblio.model.statistics.TopStudent;
import sn.isi.biblio.service.impl.StatsServiceImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatsServiceTest {

    private StatsService statsService;

    @BeforeEach
    void setUp() {
        statsService = new StatsServiceImpl(new StatsDaoImpl());
    }

    @Test
    void shouldReturnTopFiveBorrowedBooks() {
        List<TopBorrowedBook> books =
                statsService.topBorrowedBooks(5);

        assertEquals(5, books.size());

        assertEquals("Clean Code", books.get(0).getLabel());
        assertEquals(3, books.get(0).getTotal());

        assertEquals("Une si longue lettre", books.get(1).getLabel());
        assertEquals(3, books.get(1).getTotal());

        assertEquals("Chants d'ombre", books.get(2).getLabel());
        assertEquals(2, books.get(2).getTotal());

        assertEquals("Clean Architecture", books.get(3).getLabel());
        assertEquals(2, books.get(3).getTotal());

        assertEquals("Effective Java", books.get(4).getLabel());
        assertEquals(2, books.get(4).getTotal());
    }

    @Test
    void shouldReturnLoansByCategory() {
        List<CategoryLoanCount> categories =
                statsService.loansByCategory();

        assertEquals(5, categories.size());

        assertEquals("Informatique", categories.get(0).getLabel());
        assertEquals(7, categories.get(0).getTotal());

        assertEquals("Roman", categories.get(1).getLabel());
        assertEquals(7, categories.get(1).getTotal());

        assertEquals("Histoire et société", categories.get(2).getLabel());
        assertEquals(2, categories.get(2).getTotal());

        assertEquals("Littérature anglophone", categories.get(3).getLabel());
        assertEquals(2, categories.get(3).getTotal());

        assertEquals("Poésie", categories.get(4).getLabel());
        assertEquals(2, categories.get(4).getTotal());
    }

    @Test
    void shouldReturnTopFiveStudents() {
        List<TopStudent> students =
                statsService.topStudents(5);

        assertEquals(5, students.size());

        assertEquals("Aïssatou Ba", students.get(0).getLabel());
        assertEquals(2, students.get(0).getTotal());

        assertEquals("Mamadou Diallo", students.get(1).getLabel());
        assertEquals(2, students.get(1).getTotal());

        assertEquals("Moussa Diop", students.get(2).getLabel());
        assertEquals(2, students.get(2).getTotal());

        assertEquals("Fatou Fall", students.get(3).getLabel());
        assertEquals(2, students.get(3).getTotal());

        assertEquals("Ousmane Faye", students.get(4).getLabel());
        assertEquals(2, students.get(4).getTotal());
    }

    @Test
    void shouldReturnFundOccupancyRate() {
        double rate = statsService.occupancyRate();

        assertEquals(14.93, rate, 0.01);
    }

    @Test
    void shouldRejectInvalidLimit() {
        assertThrows(
                BusinessRuleException.class,
                () -> statsService.topBorrowedBooks(0)
        );

        assertThrows(
                BusinessRuleException.class,
                () -> statsService.topStudents(-1)
        );
    }
}
