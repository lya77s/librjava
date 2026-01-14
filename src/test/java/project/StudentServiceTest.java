package project;
import kz.practice.project.Student;
import kz.practice.project.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {
    private StudentService service;
    @BeforeEach
    void setUp() {
        service = new StudentService();
    }

    @Test
    void addStudent_age16OrOlder_shouldAddSuccessfully() {
        service.addStudent(new Student("Ayan", 16, 3.2));
        assertEquals(1, service.getTotalStudents());
    }

    @Test
    void addStudent_ageBelow16_shouldThrowException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.addStudent(new Student("Dana", 15, 3.8))
        );
        assertEquals("Student age must be 16 or older", ex.getMessage());
    }

    @Test
    void totalStudents_initially_shouldBeZero() {
        assertEquals(0, service.getTotalStudents());
    }

    @Test
    void totalStudents_afterAddingTwoStudents_shouldBeTwo() {
        service.addStudent(new Student("A", 16, 3.0));
        service.addStudent(new Student("B", 17, 3.5));
        assertEquals(2, service.getTotalStudents());
    }

    @Test
    void calculateAverageGpa_noStudents_shouldReturnZero() {
        assertEquals(0.0, service.calculateAverageGpa(), 1e-9);
    }

    @Test
    void calculateAverageGpa_twoStudents_shouldReturnAverage() {
        service.addStudent(new Student("A", 16, 3.0));
        service.addStudent(new Student("B", 17, 4.0));
        assertEquals(3.5, service.calculateAverageGpa(), 1e-9);
    }

    @Test
    void hasExcellentStudent_allBelow35_shouldReturnFalse() {
        service.addStudent(new Student("A", 16, 3.49));
        service.addStudent(new Student("B", 17, 2.8));
        assertFalse(service.hasExcellentStudent());
    }

    @Test
    void hasExcellentStudent_atLeastOne35OrMore_shouldReturnTrue() {
        service.addStudent(new Student("A", 16, 3.2));
        service.addStudent(new Student("B", 17, 3.5));
        assertTrue(service.hasExcellentStudent());
    }

    @Test
    void findTopStudent_shouldReturnHighestGpaStudent() {
        service.addStudent(new Student("A", 16, 3.1));
        service.addStudent(new Student("B", 17, 3.9));
        service.addStudent(new Student("C", 18, 3.5));

        Student top = service.findTopStudent();
        assertNotNull(top);
        assertEquals("B", top.getName());
        assertEquals(3.9, top.getGpa(), 1e-9);
    }

    @Test
    void findTopStudent_noStudents_shouldReturnNull() {
        assertNull(service.findTopStudent());
    }
}
