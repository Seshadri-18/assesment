package org.example;

import org.example.Model.Employee;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class OrganizationAssessmentMain {
    public static void main(String[] args) throws IOException {
        List<Employee> employeeList = getEmployees();
        checkSalary(employeeList);
        Map<Employee, Integer> employeeReportingLineMap = employeeWithTooLongReportingLine(employeeList);

        employeeReportingLineMap.forEach((employee, depth) -> {
            System.out.println(employee.getFirstName() + " " + employee.getLastName() + "has a reporting line too long by " + depth + " levels");
        });
    }

    public static List<Employee> getEmployees() throws IOException {
        List<Employee> employeeList = Files.lines(
                        Paths.get("src/main/resources/EmployeeInformation.csv"))
                .skip(1)
                .map(line -> line.split(","))
                .map(empArray -> {
                    Integer managerId = empArray.length > 4 ? Integer.parseInt(empArray[4]) : null;
                    return new Employee(Integer.parseInt(empArray[0]), empArray[1], empArray[2], Double.parseDouble(empArray[3]), managerId);
                })
                .collect(Collectors.toUnmodifiableList());
        return employeeList;
    }

    public static Map<Employee, String> checkSalary(List<Employee> employeeList) {
        Map<Integer, List<Employee>> collect = employeeList.stream().filter(employee -> employee.getMangerId() != null)
                .collect(Collectors.groupingBy(employee -> employee.getMangerId()));

        Map<Employee, String> result = new HashMap<>();
        for (Map.Entry<Integer, List<Employee>> entry : collect.entrySet()) {
            Integer managerId = entry.getKey();
            Employee manager = employeeList.stream().filter(employee -> employee.getId() == managerId).findFirst().orElse(null);
            if (manager == null) continue;

            double avgSalary = entry.getValue().stream().mapToDouble(employee -> employee.getSalary()).average().orElse(0);
            double lowerLimit = 1.2 * avgSalary;
            double upperLimit = 1.5 * avgSalary;

            if (manager.getSalary() < lowerLimit) {
                result.put(manager, manager.getFirstName() + " " + manager.getLastName() + " is under paid by " + String.format("%.2f", lowerLimit - manager.getSalary()));
                System.out.println(manager.getFirstName() + " " + manager.getLastName() + " is under paid by " + String.format("%.2f", lowerLimit - manager.getSalary()));
            } else if (manager.getSalary() > upperLimit) {
                result.put(manager, manager.getFirstName() + " " + manager.getLastName() + " is over paid by " + String.format("%.2f", manager.getSalary() - upperLimit));
                System.out.println(manager.getFirstName() + " " + manager.getLastName() + " is over paid by " + String.format("%.2f", manager.getSalary() - upperLimit));
            }
        }
        return result;
    }

    public static Map<Employee, Integer> employeeWithTooLongReportingLine(List<Employee> employeeList) {
        Map<Integer, Employee> employeeMap = employeeList.stream().collect(Collectors.toMap(Employee::getId, employee -> employee));
        Map<Integer, Integer> depthMap = new HashMap<>();

        Map<Employee, Integer> employeeWithReportingLineMap = new HashMap<>();

        for (Employee employee : employeeList) {
            int depth = getDepth(employee, employeeMap, depthMap);
            if (depth > 4)
                employeeWithReportingLineMap.put(employee, depth - 4);
        }

        return employeeWithReportingLineMap;
    }

    private static int getDepth(Employee employee, Map<Integer, Employee> employeeMap, Map<Integer, Integer> depthMap) {

        Integer managerId = employee.getMangerId();
        if (employee.getMangerId() == null) {
            return 1;
        }

        if (depthMap.containsKey(employee.getId())) {
            return depthMap.get(employee.getId());
        }

        Employee manager = employeeMap.get(managerId);
        int depth = 1 + getDepth(manager, employeeMap, depthMap);

        depthMap.put(employee.getId(), depth);
        return depth;
    }
}
