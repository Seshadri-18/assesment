import org.example.Model.Employee;
import org.example.OrganizationAssessmentMain;
import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class OrganizationExerciseMainTest {

    List<Employee> employeeList = OrganizationAssessmentMain.getEmployees();

    public OrganizationExerciseMainTest() throws IOException {
    }

    @Test
    public void testCheckSalaryUnderAndOverPaid() {

        Map<Employee, String> salaryResults = OrganizationAssessmentMain.checkSalary(employeeList);
        assertNotNull(salaryResults);
        salaryResults.values().forEach(msg -> {
            assertTrue(msg.contains("under paid") || msg.contains("over paid"));
        });
    }

    @Test
    public void testEmployeeWithTooLongReportingLine() {
        Map<Employee, Integer> reportingLineResults =
                OrganizationAssessmentMain.employeeWithTooLongReportingLine(employeeList);
        assertNotNull(reportingLineResults);
        reportingLineResults.values().forEach(depth -> assertTrue(depth > 0));
    }

    @Test
    public void testDepthCalculationConsistency() {
        Employee topManager = employeeList.stream()
                .filter(e -> e.getMangerId() == null)
                .findFirst()
                .orElseThrow();

        int depth = OrganizationAssessmentMain.employeeWithTooLongReportingLine(employeeList)
                .getOrDefault(topManager, 0);
        assertEquals(0, depth);
    }
}