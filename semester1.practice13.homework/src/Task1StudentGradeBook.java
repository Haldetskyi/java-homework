
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

class StudentGradeBook {
    private String studentName;
    private HashMap<String, Integer> grades = new HashMap<>();

    public StudentGradeBook(String studentName) {
        this.studentName = studentName;
    }

    public boolean setGrade(String subject, int score) {
        if (subject != null && !subject.trim().isEmpty()
                && score >= 0 && score <= 100) {
            grades.put(subject, score);
            return true;
        }
        return false;
    }

    public int getGrade(String subject) {
        return grades.getOrDefault(subject, 0);
    }

    public double getAverageGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }

        int sum = 0;
        for (int score : grades.values()) {
            sum += score;
        }

        return (double) sum / grades.size();
    }

    public String getBestSubject() {
        if (grades.isEmpty()) {
            return "Немає";
        }

        String bestSubject = "Немає";
        int bestScore = -1;

        for (Map.Entry<String, Integer> entry : grades.entrySet()) {
            if (entry.getValue() > bestScore) {
                bestScore = entry.getValue();
                bestSubject = entry.getKey();
            }
        }

        return bestSubject;
    }

    public int removeFailingSubjects(int minPassScore) {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = grades.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();

            if (entry.getValue() < minPassScore) {
                it.remove();
                removed++;
            }
        }

        return removed;
    }

    public HashMap<String, Integer> getGradesCopy() {
        return new HashMap<>(grades);
    }

    public String getStudentName() {
        return studentName;
    }

    public int getSubjectCount() {
        return grades.size();
    }
}

public class Task1StudentGradeBook {
    public static void main(String[] args) {
        StudentGradeBook book = new StudentGradeBook("Олександр Коваленко");

        System.out.println("================ ЕЛЕКТРОННИЙ ЖУРНАЛ СТУДЕНТА ================");
        System.out.println("Студент: " + book.getStudentName());

        book.setGrade("Java", 95);
        book.setGrade("Алгоритми", 82);
        book.setGrade("Вища математика", 54);
        book.setGrade("Бази даних", 89);
        book.setGrade("Фізика", 48);

        if (!book.setGrade("Java", 120)) {
            System.out.println("Відхилено некоректну оцінку: Java -> 120");
        }

        System.out.println();
        System.out.println("--- Стан до відсіву (" + book.getSubjectCount() + " предметів) ---");
        System.out.printf("Середній бал: %.2f%n", book.getAverageGrade());
        System.out.println("Найкращий предмет: " + book.getBestSubject()
                + " (" + book.getGrade(book.getBestSubject()) + ")");
        System.out.println("Оцінка з \"Англійська\": "
                + book.getGrade("Англійська"));

        HashMap<String, Integer> gradesBeforeCleaning = book.getGradesCopy();
        StringBuilder removedSubjects = new StringBuilder();

        for (Map.Entry<String, Integer> entry : gradesBeforeCleaning.entrySet()) {
            if (entry.getValue() < 60) {
                if (removedSubjects.length() > 0) {
                    removedSubjects.append(", ");
                }
                removedSubjects.append(entry.getKey());
            }
        }

        System.out.println();
        System.out.println("--- Очищення нескладених предметів (< 60) через Iterator ---");
        int removed = book.removeFailingSubjects(60);
        System.out.println("Видалено предметів: " + removed
                + " (" + removedSubjects + ")");
        System.out.println("Залишилось предметів: " + book.getSubjectCount());
        System.out.printf("Новий середній бал: %.2f%n", book.getAverageGrade());

        System.out.println();
        System.out.println("--- Перевірка захисної копії ---");
        HashMap<String, Integer> copy = book.getGradesCopy();
        copy.clear();

        System.out.println("Розмір copy після clear(): " + copy.size()
                + " | Розмір у журналі: " + book.getSubjectCount());
        System.out.println("==============================================================");
    }
}
