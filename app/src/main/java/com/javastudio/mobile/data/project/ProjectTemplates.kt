package com.javastudio.mobile.data.project

import com.javastudio.mobile.data.model.ProjectTemplate

object ProjectTemplates {
    private val emptyMain = """
        public class Main {
            public static void main(String[] args) {
                System.out.println("Hello from Java Studio!");
            }
        }
    """.trimIndent()

    val all: List<ProjectTemplate> = listOf(
        ProjectTemplate(
            id = "empty",
            name = "Empty Java Project",
            description = "A clean console project with one Main class.",
            files = mapOf("src/Main.java" to emptyMain, "README.md" to "# New Java Project\n"),
        ),
        ProjectTemplate(
            id = "console",
            name = "Console Application",
            description = "Starter console app with output and input.",
            files = mapOf(
                "src/Main.java" to """
                    import java.util.Scanner;

                    public class Main {
                        public static void main(String[] args) {
                            Scanner scanner = new Scanner(System.in);
                            System.out.print("What is your name? ");
                            String name = scanner.hasNextLine() ? scanner.nextLine() : "developer";
                            System.out.println("Hello, " + name + "!");
                        }
                    }
                """.trimIndent(),
                "README.md" to "# Console Application\nRun the program, then enter your name in the console input tab.\n",
            ),
        ),
        ProjectTemplate(
            id = "oop",
            name = "Object-Oriented Project",
            description = "A small model and service split across files.",
            files = mapOf(
                "src/Main.java" to """
                    public class Main {
                        public static void main(String[] args) {
                            Student student = new Student("Maya", 92);
                            System.out.println(student.describe());
                        }
                    }
                """.trimIndent(),
                "src/Student.java" to """
                    public class Student {
                        private final String name;
                        private final int score;

                        public Student(String name, int score) {
                            this.name = name;
                            this.score = score;
                        }

                        public String describe() {
                            return name + " scored " + score;
                        }
                    }
                """.trimIndent(),
            ),
        ),
        ProjectTemplate(
            id = "calculator",
            name = "Calculator Project",
            description = "A command-line calculator with clean methods.",
            files = mapOf(
                "src/Main.java" to """
                    public class Main {
                        public static void main(String[] args) {
                            Calculator calculator = new Calculator();
                            System.out.println(calculator.add(12, 8));
                            System.out.println(calculator.divide(24, 6));
                        }
                    }
                """.trimIndent(),
                "src/Calculator.java" to """
                    public class Calculator {
                        public int add(int a, int b) { return a + b; }
                        public int subtract(int a, int b) { return a - b; }
                        public int multiply(int a, int b) { return a * b; }
                        public int divide(int a, int b) {
                            if (b == 0) throw new ArithmeticException("Cannot divide by zero");
                            return a / b;
                        }
                    }
                """.trimIndent(),
            ),
        ),
        ProjectTemplate(
            id = "student",
            name = "Student Management",
            description = "Collections-backed student records example.",
            files = mapOf(
                "src/Main.java" to """
                    import java.util.ArrayList;
                    import java.util.List;

                    public class Main {
                        public static void main(String[] args) {
                            List<Student> students = new ArrayList<>();
                            students.add(new Student("Ava", 88));
                            students.add(new Student("Noah", 94));
                            for (Student student : students) {
                                System.out.println(student);
                            }
                        }
                    }
                """.trimIndent(),
                "src/Student.java" to """
                    public class Student {
                        private final String name;
                        private final int score;

                        public Student(String name, int score) {
                            this.name = name;
                            this.score = score;
                        }

                        @Override
                        public String toString() {
                            return name + ": " + score;
                        }
                    }
                """.trimIndent(),
            ),
        ),
        ProjectTemplate(
            id = "algorithms",
            name = "Algorithms Project",
            description = "Sorting and searching starting points.",
            files = mapOf(
                "src/Main.java" to """
                    import java.util.Arrays;

                    public class Main {
                        public static void main(String[] args) {
                            int[] values = { 5, 2, 9, 1, 3 };
                            Arrays.sort(values);
                            System.out.println(Arrays.toString(values));
                        }
                    }
                """.trimIndent(),
            ),
        ),
        ProjectTemplate(
            id = "data-structures",
            name = "Data Structures Project",
            description = "A minimal stack implementation.",
            files = mapOf(
                "src/Main.java" to """
                    public class Main {
                        public static void main(String[] args) {
                            IntStack stack = new IntStack();
                            stack.push(10);
                            stack.push(20);
                            System.out.println(stack.pop());
                            System.out.println(stack.pop());
                        }
                    }
                """.trimIndent(),
                "src/IntStack.java" to """
                    public class IntStack {
                        private int[] values = new int[8];
                        private int size = 0;

                        public void push(int value) {
                            if (size == values.length) {
                                values = java.util.Arrays.copyOf(values, size * 2);
                            }
                            values[size++] = value;
                        }

                        public int pop() {
                            if (size == 0) throw new IllegalStateException("Stack is empty");
                            return values[--size];
                        }
                    }
                """.trimIndent(),
            ),
        ),
        ProjectTemplate(
            id = "file-handling",
            name = "File Handling Project",
            description = "Read and write a local text file.",
            files = mapOf(
                "src/Main.java" to """
                    import java.io.IOException;
                    import java.nio.file.Files;
                    import java.nio.file.Path;

                    public class Main {
                        public static void main(String[] args) throws IOException {
                            Path file = Path.of("notes.txt");
                            Files.writeString(file, "Java Studio");
                            System.out.println(Files.readString(file));
                        }
                    }
                """.trimIndent(),
            ),
        ),
    )

    fun byId(id: String): ProjectTemplate = all.firstOrNull { it.id == id } ?: all.first()
}
