import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

class Employee {
    String firstName;
    String lastName;
    double salary;

    Employee(String firstName, String lastName, double salary) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
    }

    // Два працівники рівні, якщо в них однакові ім'я та прізвище
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Employee)) {
            return false;
        }
        Employee other = (Employee) o;
        return firstName.equals(other.firstName) && lastName.equals(other.lastName);
    }

    // Рівні об'єкти обов'язково мають однаковий хеш-код
    public int hashCode() {
        return 31 * firstName.hashCode() + lastName.hashCode();
    }

    public String toString() {
        return firstName + " " + lastName + " (" + salary + ")";
    }
}

class Department {
    String name;
    Employee head;
    Set<Employee> employees = new HashSet<Employee>();

    Department(String name, Employee head) {
        this.name = name;
        this.head = head;
    }

    // Відділи рівні, якщо в них однакова назва
    public boolean equals(Object o) {
        return o instanceof Department && name.equals(((Department) o).name);
    }

    public int hashCode() {
        return name.hashCode();
    }

    public String toString() {
        return name;
    }
}

class Firm {
    String name;
    Employee director;
    Set<Department> departments = new HashSet<Department>();

    Firm(String name, Employee director) {
        this.name = name;
        this.director = director;
    }
}

public class Lab08 {
    public static void main(String[] args) {
        Firm firm = new Firm("Roga i Kopyta", new Employee("Ivan", "Petrenko", 50000));

        Department it = new Department("IT", new Employee("Olena", "Shevchenko", 40000));
        it.employees.add(new Employee("Taras", "Bondar", 35000));
        it.employees.add(new Employee("Maria", "Koval", 55000));
        it.employees.add(new Employee("Maria", "Koval", 55000)); // дублікат — не додасться

        Department sales = new Department("Sales", new Employee("Petro", "Melnyk", 30000));
        sales.employees.add(new Employee("Anna", "Tkachenko", 25000));
        sales.employees.add(new Employee("Oleh", "Kravets", 28000));

        Department hr = new Department("HR", new Employee("Andrii", "Hnatiuk", 30000));
        hr.employees.add(new Employee("Sofiia", "Moroz", 32000));

        firm.departments.add(sales);
        firm.departments.add(it);
        firm.departments.add(hr);

        System.out.println("=== Test 1: " + firm.name + " ===");
        System.out.println("IT employees after adding a duplicate: " + it.employees.size());
        printReport(firm, "Koval");

        // Тест 2 — інша фірма з іншими даними
        Firm small = new Firm("Mala Firma", new Employee("Iryna", "Lysenko", 60000));
        Department dev = new Department("Dev", new Employee("Yurii", "Savchuk", 45000));
        dev.employees.add(new Employee("Roman", "Hrytsenko", 42000));
        dev.employees.add(new Employee("Daria", "Bilyk", 47000));
        Department qa = new Department("QA", new Employee("Viktor", "Kuzmenko", 35000));
        qa.employees.add(new Employee("Nazar", "Zinchenko", 33000));
        small.departments.add(qa);
        small.departments.add(dev);

        System.out.println();
        System.out.println("=== Test 2: " + small.name + " ===");
        printReport(small, "Koval");
    }

    static void printReport(Firm firm, String lastName) {
        System.out.println("Departments: " + firm.departments);
        System.out.println("1) Max salary: " + maxSalary(firm));
        System.out.println("2) Departments where someone earns more than head: " + departmentsWithRichEmployee(firm));
        System.out.println("3) All employees:");
        for (Employee e : allEmployees(firm)) {
            System.out.println("   " + e);
        }
        System.out.println("4) Salary fund by department: " + salaryFund(firm));
        Map<String, Employee> index = employeesByLastName(firm);
        System.out.println("5) Search by last name '" + lastName + "': " + index.get(lastName));
    }

    // типізований for-each
    static double maxSalary(Firm firm) {
        double max = firm.director.salary;
        for (Department d : firm.departments) {
            if (d.head.salary > max) {
                max = d.head.salary;
            }
            for (Employee e : d.employees) {
                if (e.salary > max) {
                    max = e.salary;
                }
            }
        }
        return max;
    }

    // типізований ітератор
    static Set<Department> departmentsWithRichEmployee(Firm firm) {
        Set<Department> result = new HashSet<Department>();
        Iterator<Department> depIt = firm.departments.iterator();
        while (depIt.hasNext()) {
            Department d = depIt.next();
            Iterator<Employee> empIt = d.employees.iterator();
            while (empIt.hasNext()) {
                Employee e = empIt.next();
                if (e.salary > d.head.salary) {
                    result.add(d);
                    break;
                }
            }
        }
        return result;
    }

    // нетипізований ітератор
    static Set<Employee> allEmployees(Firm firm) {
        Set<Employee> result = new HashSet<Employee>();
        result.add(firm.director);
        Iterator depIt = firm.departments.iterator();
        while (depIt.hasNext()) {
            Department d = (Department) depIt.next();
            result.add(d.head);
            Iterator empIt = d.employees.iterator();
            while (empIt.hasNext()) {
                result.add((Employee) empIt.next());
            }
        }
        return result;
    }

    // Map 1: назва відділу -> фонд заробітної плати (TreeMap — назви за алфавітом)
    static Map<String, Double> salaryFund(Firm firm) {
        Map<String, Double> result = new TreeMap<String, Double>();
        for (Department d : firm.departments) {
            double sum = d.head.salary;
            for (Employee e : d.employees) {
                sum += e.salary;
            }
            result.put(d.name, sum);
        }
        return result;
    }

    // Map 2: прізвище -> працівник (HashMap — швидкий пошук за ключем)
    static Map<String, Employee> employeesByLastName(Firm firm) {
        Map<String, Employee> result = new HashMap<String, Employee>();
        for (Employee e : allEmployees(firm)) {
            result.put(e.lastName, e);
        }
        return result;
    }
}
