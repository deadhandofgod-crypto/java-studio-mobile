package com.javastudio.mobile.content

import com.javastudio.mobile.data.model.Challenge
import com.javastudio.mobile.data.model.ChallengeTestCase
import com.javastudio.mobile.data.model.Difficulty
import com.javastudio.mobile.data.model.ExampleSnippet
import com.javastudio.mobile.data.model.LearningTrack
import com.javastudio.mobile.data.model.Lesson

object LearningContent {
    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "intro-java",
            number = 1,
            title = "Introduction to Java",
            track = LearningTrack.Beginner,
            summary = "Understand how Java source becomes a running program.",
            objectives = listOf("Describe the role of the compiler and runtime", "Recognize Java source structure"),
            explanation = "Java source is written in .java files. A compiler checks the code and produces bytecode, and a runtime executes it. Android uses DEX bytecode, so Java Studio compiles source with ECJ and converts the result with D8 before loading it locally.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("Java is portable.");
                    }
                }
            """.trimIndent(),
            expectedOutput = "Java is portable.",
            commonMistakes = listOf("Naming the file differently from a public class", "Forgetting the main method signature"),
            exercise = "Change the message and run the program again.",
            quizQuestion = "Which method is the entry point of a Java console program?",
            quizOptions = listOf("start()", "main(String[] args)", "run()"),
            correctOption = 1,
        ),
        Lesson(
            id = "first-program",
            number = 2,
            title = "Your First Java Program",
            track = LearningTrack.Beginner,
            summary = "Write, compile, and run a complete Hello World program.",
            objectives = listOf("Create a class", "Print text to standard output"),
            explanation = "A Java program is organized into classes. The main method is where execution begins. System.out.println writes a line to the console.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("Hello, Java Studio!");
                    }
                }
            """.trimIndent(),
            expectedOutput = "Hello, Java Studio!",
            commonMistakes = listOf("Missing a semicolon", "Using System.out.Print with the wrong capitalization"),
            exercise = "Print two lines: your name and your favorite language.",
            quizQuestion = "Which statement prints a line and moves to the next line?",
            quizOptions = listOf("System.out.print()", "System.out.println()", "Console.write()"),
            correctOption = 1,
        ),
        Lesson(
            id = "variables",
            number = 3,
            title = "Variables",
            track = LearningTrack.Beginner,
            summary = "Store and update values with named variables.",
            objectives = listOf("Declare and initialize variables", "Choose meaningful names"),
            explanation = "A variable is a named storage location with a type. Declare it before use, initialize it when possible, and use descriptive names such as totalScore instead of x.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        String language = "Java";
                        int version = 21;
                        System.out.println(language + " " + version);
                    }
                }
            """.trimIndent(),
            expectedOutput = "Java 21",
            commonMistakes = listOf("Using a variable before assigning it", "Declaring the same local variable twice"),
            exercise = "Create variables for a city and population, then print them.",
            quizQuestion = "What does a variable declaration provide?",
            quizOptions = listOf("A name and a type", "Only a comment", "A new Android activity"),
            correctOption = 0,
        ),
        Lesson(
            id = "data-types",
            number = 4,
            title = "Data Types",
            track = LearningTrack.Beginner,
            summary = "Use primitives and reference types correctly.",
            objectives = listOf("Distinguish primitive and reference types", "Use numeric and boolean types"),
            explanation = "Java has eight primitive types, including int, double, char, and boolean. String and objects are reference types. Pick a type that fits the values and operations you need.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        int count = 3;
                        double price = 4.5;
                        boolean ready = true;
                        System.out.println(count * price + " " + ready);
                    }
                }
            """.trimIndent(),
            expectedOutput = "13.5 true",
            commonMistakes = listOf("Storing a decimal in an int", "Comparing strings with =="),
            exercise = "Create a char for a grade and a double for a score.",
            quizQuestion = "Which type stores true or false?",
            quizOptions = listOf("int", "boolean", "String"),
            correctOption = 1,
        ),
        Lesson(
            id = "operators",
            number = 5,
            title = "Operators",
            track = LearningTrack.Beginner,
            summary = "Calculate values and build logical expressions.",
            objectives = listOf("Use arithmetic and comparison operators", "Understand operator precedence"),
            explanation = "Arithmetic operators calculate values, comparison operators produce booleans, and logical operators combine conditions. Parentheses make intent clear and override precedence.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        int total = (4 + 6) * 2;
                        boolean eligible = total > 15 && total % 2 == 0;
                        System.out.println(total + " " + eligible);
                    }
                }
            """.trimIndent(),
            expectedOutput = "20 true",
            commonMistakes = listOf("Confusing = with ==", "Ignoring integer division"),
            exercise = "Compute the average of three integer scores as a double.",
            quizQuestion = "What does 7 / 2 evaluate to when both operands are int?",
            quizOptions = listOf("3", "3.5", "4"),
            correctOption = 0,
        ),
        Lesson(
            id = "user-input",
            number = 6,
            title = "User Input",
            track = LearningTrack.Beginner,
            summary = "Read console input with Scanner.",
            objectives = listOf("Create a Scanner", "Read text and numbers safely"),
            explanation = "Scanner reads from standard input. Always check hasNextLine or hasNextInt before reading when input may be missing, especially in an online judge or mobile console.",
            code = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        Scanner scanner = new Scanner(System.in);
                        System.out.print("Name: ");
                        String name = scanner.hasNextLine() ? scanner.nextLine() : "friend";
                        System.out.println("Welcome, " + name);
                    }
                }
            """.trimIndent(),
            expectedOutput = "Name: Ada\nWelcome, Ada",
            commonMistakes = listOf("Mixing nextInt and nextLine without consuming the newline", "Forgetting to import Scanner"),
            exercise = "Read two integers and print their sum.",
            quizQuestion = "Which class reads formatted console input?",
            quizOptions = listOf("Scanner", "Printer", "Reader"),
            correctOption = 0,
        ),
        Lesson(
            id = "conditions",
            number = 7,
            title = "Conditions",
            track = LearningTrack.Beginner,
            summary = "Make decisions with boolean expressions.",
            objectives = listOf("Write if statements", "Combine boolean conditions"),
            explanation = "Conditions choose which statements run. Keep each condition focused, use braces even for one line, and test edge cases such as zero and negative values.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        int temperature = 31;
                        if (temperature >= 30) {
                            System.out.println("Hot");
                        } else {
                            System.out.println("Comfortable");
                        }
                    }
                }
            """.trimIndent(),
            expectedOutput = "Hot",
            commonMistakes = listOf("Using an assignment inside a condition", "Forgetting braces and changing the intended branch"),
            exercise = "Print Pass when a score is at least 60, otherwise print Retry.",
            quizQuestion = "Which operator checks equality?",
            quizOptions = listOf("=", "==", "!="),
            correctOption = 1,
        ),
        Lesson(
            id = "loops",
            number = 8,
            title = "Loops",
            track = LearningTrack.Beginner,
            summary = "Repeat work with for and while loops.",
            objectives = listOf("Choose a loop type", "Avoid infinite loops"),
            explanation = "A for loop is convenient when the number of iterations is known. A while loop is useful when repetition depends on a condition. Ensure the loop condition can eventually become false.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        for (int i = 1; i <= 3; i++) {
                            System.out.println("Step " + i);
                        }
                    }
                }
            """.trimIndent(),
            expectedOutput = "Step 1\nStep 2\nStep 3",
            commonMistakes = listOf("Forgetting to update the while-loop variable", "Using <= when the last index should be excluded"),
            exercise = "Print the numbers 10 down to 1.",
            quizQuestion = "Which loop is best when the iteration count is known?",
            quizOptions = listOf("for", "while", "switch"),
            correctOption = 0,
        ),
        Lesson(
            id = "arrays",
            number = 9,
            title = "Arrays",
            track = LearningTrack.Beginner,
            summary = "Store fixed-size sequences of values.",
            objectives = listOf("Create and index arrays", "Iterate safely"),
            explanation = "Arrays hold multiple values of one type and use zero-based indexes. The valid indexes are 0 through length - 1. Use the enhanced for loop when you only need values.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        int[] scores = { 82, 91, 76 };
                        int sum = 0;
                        for (int score : scores) {
                            sum += score;
                        }
                        System.out.println(sum);
                    }
                }
            """.trimIndent(),
            expectedOutput = "249",
            commonMistakes = listOf("Reading index length", "Assuming an array grows automatically"),
            exercise = "Find the largest value in an int array.",
            quizQuestion = "What is the last valid index of an array with length 5?",
            quizOptions = listOf("5", "4", "6"),
            correctOption = 1,
        ),
        Lesson(
            id = "strings",
            number = 10,
            title = "Strings",
            track = LearningTrack.Beginner,
            summary = "Work with immutable text values.",
            objectives = listOf("Use common String methods", "Compare strings correctly"),
            explanation = "String objects are immutable, so methods such as toUpperCase return a new value. Compare content with equals, not ==. Use StringBuilder when building text repeatedly.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        String name = "studio";
                        String title = name.substring(0, 1).toUpperCase() + name.substring(1);
                        System.out.println(title.length() + " " + title.equals("Studio"));
                    }
                }
            """.trimIndent(),
            expectedOutput = "6 true",
            commonMistakes = listOf("Using == to compare content", "Ignoring that String methods do not mutate the original"),
            exercise = "Reverse a string using a loop or StringBuilder.",
            quizQuestion = "Which method compares String content?",
            quizOptions = listOf("equals", "==", "compare"),
            correctOption = 0,
        ),
        Lesson(
            id = "methods",
            number = 11,
            title = "Methods",
            track = LearningTrack.Beginner,
            summary = "Break programs into reusable operations.",
            objectives = listOf("Define methods with parameters", "Return values"),
            explanation = "A method groups a focused task. Parameters pass data in and a return type sends a result out. Keep methods small and name them with verbs.",
            code = """
                public class Main {
                    static int square(int value) {
                        return value * value;
                    }

                    public static void main(String[] args) {
                        System.out.println(square(7));
                    }
                }
            """.trimIndent(),
            expectedOutput = "49",
            commonMistakes = listOf("Forgetting the return statement", "Calling a non-static method from a static context"),
            exercise = "Write a method that returns the larger of two integers.",
            quizQuestion = "What is the result type of a method declared with void?",
            quizOptions = listOf("int", "String", "No value"),
            correctOption = 2,
        ),
        Lesson(
            id = "classes",
            number = 12,
            title = "Classes and Objects",
            track = LearningTrack.Intermediate,
            summary = "Model data and behavior with objects.",
            objectives = listOf("Define a class", "Create and use objects"),
            explanation = "A class describes fields and methods, while an object is an instance. Objects keep related state together and methods define supported behavior.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        Player player = new Player("Ada", 12);
                        player.addScore(5);
                        System.out.println(player.name + " " + player.score);
                    }
                }

                class Player {
                    String name;
                    int score;

                    Player(String name, int score) {
                        this.name = name;
                        this.score = score;
                    }

                    void addScore(int amount) {
                        score += amount;
                    }
                }
            """.trimIndent(),
            expectedOutput = "Ada 17",
            commonMistakes = listOf("Trying to use an object before construction", "Confusing a class with an instance"),
            exercise = "Create a Book class with title and pages fields.",
            quizQuestion = "What creates an object from a class?",
            quizOptions = listOf("new with a constructor", "A comment", "A package statement"),
            correctOption = 0,
        ),
        Lesson(
            id = "encapsulation",
            number = 13,
            title = "Encapsulation",
            track = LearningTrack.Intermediate,
            summary = "Protect object state with private fields and methods.",
            objectives = listOf("Use private fields", "Expose controlled access"),
            explanation = "Encapsulation hides implementation details. Private fields prevent arbitrary changes, while public methods can validate inputs and preserve invariants.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        Account account = new Account();
                        account.deposit(25);
                        System.out.println(account.getBalance());
                    }
                }

                class Account {
                    private int balance;

                    void deposit(int amount) {
                        if (amount > 0) balance += amount;
                    }

                    int getBalance() {
                        return balance;
                    }
                }
            """.trimIndent(),
            expectedOutput = "25",
            commonMistakes = listOf("Making every field public", "Allowing invalid state through unchecked setters"),
            exercise = "Add a withdraw method that rejects amounts larger than the balance.",
            quizQuestion = "Which access modifier hides a field from other classes?",
            quizOptions = listOf("public", "private", "package"),
            correctOption = 1,
        ),
        Lesson(
            id = "inheritance",
            number = 14,
            title = "Inheritance",
            track = LearningTrack.Intermediate,
            summary = "Share behavior through a superclass.",
            objectives = listOf("Extend a class", "Override methods"),
            explanation = "Inheritance expresses an is-a relationship. A subclass inherits accessible members and can override behavior. Prefer composition when the relationship is not truly an is-a.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        Animal animal = new Dog();
                        System.out.println(animal.sound());
                    }
                }

                class Animal {
                    String sound() { return "Some sound"; }
                }

                class Dog extends Animal {
                    @Override
                    String sound() { return "Woof"; }
                }
            """.trimIndent(),
            expectedOutput = "Woof",
            commonMistakes = listOf("Using inheritance for unrelated types", "Forgetting @Override and hiding instead of overriding"),
            exercise = "Create a Cat subclass with a different sound.",
            quizQuestion = "Which keyword creates a subclass?",
            quizOptions = listOf("implements", "extends", "inherits"),
            correctOption = 1,
        ),
        Lesson(
            id = "polymorphism",
            number = 15,
            title = "Polymorphism",
            track = LearningTrack.Intermediate,
            summary = "Use one interface for multiple concrete behaviors.",
            objectives = listOf("Call overridden methods through a supertype", "Understand dynamic dispatch"),
            explanation = "Polymorphism lets code depend on a general type while objects provide specific behavior. Method calls dispatch to the actual object implementation at runtime.",
            code = """
                import java.util.List;

                public class Main {
                    public static void main(String[] args) {
                        List<Shape> shapes = List.of(new Circle(), new Square());
                        for (Shape shape : shapes) {
                            System.out.println(shape.area());
                        }
                    }
                }

                interface Shape { double area(); }
                class Circle implements Shape {
                    public double area() { return 3.14; }
                }
                class Square implements Shape {
                    public double area() { return 4.0; }
                }
            """.trimIndent(),
            expectedOutput = "3.14\n4.0",
            commonMistakes = listOf("Casting unnecessarily", "Expecting static methods to dispatch dynamically"),
            exercise = "Add another Shape implementation and print its area.",
            quizQuestion = "Which method runs when a supertype variable refers to a subtype object?",
            quizOptions = listOf("The supertype implementation", "The actual object's override", "Neither"),
            correctOption = 1,
        ),
        Lesson(
            id = "exceptions",
            number = 16,
            title = "Exception Handling",
            track = LearningTrack.Intermediate,
            summary = "Handle failures without hiding bugs.",
            objectives = listOf("Use try and catch", "Throw meaningful exceptions"),
            explanation = "Exceptions represent failures that interrupt normal flow. Catch only errors you can handle, use specific exception types, and preserve useful context when throwing.",
            code = """
                public class Main {
                    public static void main(String[] args) {
                        try {
                            int result = 10 / 0;
                            System.out.println(result);
                        } catch (ArithmeticException error) {
                            System.out.println("Cannot divide by zero");
                        }
                    }
                }
            """.trimIndent(),
            expectedOutput = "Cannot divide by zero",
            commonMistakes = listOf("Catching Exception and ignoring it", "Using exceptions for ordinary control flow"),
            exercise = "Validate a score and throw IllegalArgumentException for values below zero.",
            quizQuestion = "Which block always runs whether or not an exception occurs?",
            quizOptions = listOf("catch", "finally", "throw"),
            correctOption = 1,
        ),
        Lesson(
            id = "collections",
            number = 17,
            title = "Collections",
            track = LearningTrack.Intermediate,
            summary = "Choose the right collection for the task.",
            objectives = listOf("Use List and Map", "Iterate collections"),
            explanation = "Collections store groups of objects. List preserves order and permits duplicates, Set stores unique values, and Map associates keys with values. Choose based on lookup and ordering needs.",
            code = """
                import java.util.ArrayList;
                import java.util.List;

                public class Main {
                    public static void main(String[] args) {
                        List<String> tasks = new ArrayList<>();
                        tasks.add("Learn Java");
                        tasks.add("Build an app");
                        System.out.println(tasks.size() + " " + tasks.get(1));
                    }
                }
            """.trimIndent(),
            expectedOutput = "2 Build an app",
            commonMistakes = listOf("Using an array when the size must grow", "Assuming HashMap preserves insertion order"),
            exercise = "Store three names in a List and print them in reverse order.",
            quizQuestion = "Which collection maps keys to values?",
            quizOptions = listOf("List", "Map", "Set"),
            correctOption = 1,
        ),
        Lesson(
            id = "lambdas",
            number = 18,
            title = "Lambda Expressions",
            track = LearningTrack.Advanced,
            summary = "Pass behavior as concise functional values.",
            objectives = listOf("Write a lambda", "Use functional interfaces"),
            explanation = "A lambda implements a functional interface with one abstract method. Lambdas make callbacks and collection operations shorter, but keep complex logic in named methods.",
            code = """
                import java.util.List;

                public class Main {
                    public static void main(String[] args) {
                        List<Integer> values = List.of(2, 3, 4);
                        values.forEach(value -> System.out.println(value * value));
                    }
                }
            """.trimIndent(),
            expectedOutput = "4\n9\n16",
            commonMistakes = listOf("Trying to use statements without braces", "Capturing a mutable local variable"),
            exercise = "Use a lambda to print only even numbers from a list.",
            quizQuestion = "How many abstract methods does a functional interface have?",
            quizOptions = listOf("One", "Two", "Any number"),
            correctOption = 0,
        ),
    )

    val challenges: List<Challenge> = listOf(
        Challenge(
            id = "sum-two",
            title = "Sum Two Numbers",
            difficulty = Difficulty.Beginner,
            category = "Variables",
            description = "Read two integers from standard input and print their sum.",
            exampleInput = "4 7",
            expectedOutput = "11",
            constraints = listOf("Both values fit in a 32-bit signed integer."),
            starterCode = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        Scanner scanner = new Scanner(System.in);
                        // Read two integers and print the sum.
                    }
                }
            """.trimIndent(),
            hints = listOf("Use scanner.nextInt() twice.", "Print the sum with System.out.println."),
            testCases = listOf(ChallengeTestCase("4 7", "11"), ChallengeTestCase("-3 8", "5")),
            explanation = "Read both values before calculating. int addition is sufficient for the stated constraints.",
            solutionCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        Scanner s = new Scanner(System.in);
                        int a = s.nextInt();
                        int b = s.nextInt();
                        System.out.println(a + b);
                    }
                }
            """.trimIndent(),
        ),
        Challenge(
            id = "even-odd",
            title = "Even or Odd",
            difficulty = Difficulty.Beginner,
            category = "Conditions",
            description = "Read one integer and print Even when it is divisible by two, otherwise print Odd.",
            exampleInput = "10",
            expectedOutput = "Even",
            constraints = listOf("The input is a valid integer."),
            starterCode = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        Scanner scanner = new Scanner(System.in);
                        int value = scanner.nextInt();
                        // Print Even or Odd.
                    }
                }
            """.trimIndent(),
            hints = listOf("The remainder operator is %.", "A number is even when value % 2 == 0."),
            testCases = listOf(ChallengeTestCase("10", "Even"), ChallengeTestCase("7", "Odd")),
            explanation = "Checking the remainder by two distinguishes even and odd integers, including negative values.",
            solutionCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        int value = new Scanner(System.in).nextInt();
                        System.out.println(value % 2 == 0 ? "Even" : "Odd");
                    }
                }
            """.trimIndent(),
        ),
        Challenge(
            id = "reverse-string",
            title = "Reverse a String",
            difficulty = Difficulty.Beginner,
            category = "Strings",
            description = "Read a line of text and print it in reverse order.",
            exampleInput = "java",
            expectedOutput = "avaj",
            constraints = listOf("The line contains at most 1,000 characters."),
            starterCode = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        String text = new Scanner(System.in).nextLine();
                        // Print the reversed text.
                    }
                }
            """.trimIndent(),
            hints = listOf("A loop can read characters from the end.", "StringBuilder also has a reverse method."),
            testCases = listOf(ChallengeTestCase("java", "avaj"), ChallengeTestCase("Studio", "oidutS")),
            explanation = "Iterating from the final character to the first produces the reversed string.",
            solutionCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        String text = new Scanner(System.in).nextLine();
                        System.out.println(new StringBuilder(text).reverse());
                    }
                }
            """.trimIndent(),
        ),
        Challenge(
            id = "factorial",
            title = "Factorial",
            difficulty = Difficulty.Intermediate,
            category = "Loops",
            description = "Compute n factorial for a non-negative integer n.",
            exampleInput = "5",
            expectedOutput = "120",
            constraints = listOf("0 <= n <= 12"),
            starterCode = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        int n = new Scanner(System.in).nextInt();
                        // Print n factorial.
                    }
                }
            """.trimIndent(),
            hints = listOf("The factorial of zero is one.", "Multiply a running result from 2 through n."),
            testCases = listOf(ChallengeTestCase("5", "120"), ChallengeTestCase("0", "1")),
            explanation = "A loop accumulates the product. The constraint keeps the result within a long safely.",
            solutionCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        int n = new Scanner(System.in).nextInt();
                        long result = 1;
                        for (int i = 2; i <= n; i++) result *= i;
                        System.out.println(result);
                    }
                }
            """.trimIndent(),
        ),
        Challenge(
            id = "array-max",
            title = "Largest Array Value",
            difficulty = Difficulty.Intermediate,
            category = "Arrays",
            description = "Read five integers and print the largest value.",
            exampleInput = "3 9 2 7 5",
            expectedOutput = "9",
            constraints = listOf("Exactly five integers are provided."),
            starterCode = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        Scanner scanner = new Scanner(System.in);
                        int[] values = new int[5];
                        // Read five values and print the largest.
                    }
                }
            """.trimIndent(),
            hints = listOf("Initialize the maximum with the first value.", "Compare each remaining value."),
            testCases = listOf(ChallengeTestCase("3 9 2 7 5", "9"), ChallengeTestCase("-4 -1 -9 -2 -6", "-1")),
            explanation = "Tracking a running maximum works for positive and negative values when initialized from the array.",
            solutionCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        Scanner s = new Scanner(System.in);
                        int max = Integer.MIN_VALUE;
                        for (int i = 0; i < 5; i++) max = Math.max(max, s.nextInt());
                        System.out.println(max);
                    }
                }
            """.trimIndent(),
        ),
        Challenge(
            id = "palindrome",
            title = "Palindrome Checker",
            difficulty = Difficulty.Intermediate,
            category = "Strings",
            description = "Print true when the input line reads the same forwards and backwards, otherwise false.",
            exampleInput = "level",
            expectedOutput = "true",
            constraints = listOf("Comparison is case-sensitive.", "The line contains at most 1,000 characters."),
            starterCode = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        String text = new Scanner(System.in).nextLine();
                        // Print true or false.
                    }
                }
            """.trimIndent(),
            hints = listOf("Compare characters from both ends.", "Stop when the indexes cross."),
            testCases = listOf(ChallengeTestCase("level", "true"), ChallengeTestCase("Java", "false")),
            explanation = "Two indexes move inward while characters match; any mismatch makes the string not a palindrome.",
            solutionCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        String s = new Scanner(System.in).nextLine();
                        boolean ok = true;
                        for (int i = 0, j = s.length() - 1; i < j; i++, j--) {
                            if (s.charAt(i) != s.charAt(j)) { ok = false; break; }
                        }
                        System.out.println(ok);
                    }
                }
            """.trimIndent(),
        ),
        Challenge(
            id = "fibonacci",
            title = "Fibonacci Number",
            difficulty = Difficulty.Advanced,
            category = "Algorithms",
            description = "Read n and print the nth Fibonacci number, where F(0)=0 and F(1)=1.",
            exampleInput = "8",
            expectedOutput = "21",
            constraints = listOf("0 <= n <= 40"),
            starterCode = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        int n = new Scanner(System.in).nextInt();
                        // Print F(n).
                    }
                }
            """.trimIndent(),
            hints = listOf("Track the previous two values.", "Update both values on every iteration."),
            testCases = listOf(ChallengeTestCase("8", "21"), ChallengeTestCase("0", "0")),
            explanation = "Iterative Fibonacci uses constant memory and avoids repeated recursive work.",
            solutionCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        int n = new Scanner(System.in).nextInt();
                        long a = 0, b = 1;
                        for (int i = 0; i < n; i++) {
                            long next = a + b;
                            a = b;
                            b = next;
                        }
                        System.out.println(a);
                    }
                }
            """.trimIndent(),
        ),
        Challenge(
            id = "word-count",
            title = "Word Count",
            difficulty = Difficulty.Advanced,
            category = "Collections",
            description = "Read a line and print the number of unique words separated by spaces.",
            exampleInput = "java is fun java",
            expectedOutput = "3",
            constraints = listOf("Words are separated by one or more spaces.", "Comparison is case-sensitive."),
            starterCode = """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        String line = new Scanner(System.in).nextLine();
                        // Print the number of unique words.
                    }
                }
            """.trimIndent(),
            hints = listOf("Split on whitespace.", "A Set stores unique values."),
            testCases = listOf(ChallengeTestCase("java is fun java", "3"), ChallengeTestCase("one", "1")),
            explanation = "Splitting creates words and a HashSet removes duplicates before counting.",
            solutionCode = """
                import java.util.*;
                public class Main {
                    public static void main(String[] args) {
                        String line = new Scanner(System.in).nextLine().trim();
                        if (line.isEmpty()) { System.out.println(0); return; }
                        System.out.println(new HashSet<>(Arrays.asList(line.split("\\s+"))).size());
                    }
                }
            """.trimIndent(),
        ),
    )

    val examples: List<ExampleSnippet> = listOf(
        ExampleSnippet(
            "hello-world",
            "Hello World",
            "The smallest complete Java program.",
            "Beginner",
            """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("Hello from Java Studio!");
                    }
                }
            """.trimIndent(),
            "Hello from Java Studio!",
        ),
        ExampleSnippet(
            "calculator",
            "Calculator",
            "A method-based console calculator.",
            "Beginner",
            """
                public class Main {
                    static int add(int a, int b) { return a + b; }
                    static int multiply(int a, int b) { return a * b; }

                    public static void main(String[] args) {
                        System.out.println(add(8, 4));
                        System.out.println(multiply(8, 4));
                    }
                }
            """.trimIndent(),
            "12\n32",
        ),
        ExampleSnippet(
            "even-odd",
            "Even / Odd Checker",
            "Check a number with the remainder operator.",
            "Beginner",
            """
                public class Main {
                    public static void main(String[] args) {
                        int number = 17;
                        System.out.println(number % 2 == 0 ? "Even" : "Odd");
                    }
                }
            """.trimIndent(),
            "Odd",
        ),
        ExampleSnippet(
            "prime",
            "Prime Number Checker",
            "Test divisibility up to the square root.",
            "Intermediate",
            """
                public class Main {
                    static boolean isPrime(int n) {
                        if (n < 2) return false;
                        for (int i = 2; i * i <= n; i++) {
                            if (n % i == 0) return false;
                        }
                        return true;
                    }

                    public static void main(String[] args) {
                        System.out.println(isPrime(29));
                        System.out.println(isPrime(30));
                    }
                }
            """.trimIndent(),
            "true\nfalse",
        ),
        ExampleSnippet(
            "factorial",
            "Factorial",
            "An iterative factorial implementation.",
            "Beginner",
            """
                public class Main {
                    public static void main(String[] args) {
                        int n = 6;
                        long result = 1;
                        for (int i = 2; i <= n; i++) result *= i;
                        System.out.println(result);
                    }
                }
            """.trimIndent(),
            "720",
        ),
        ExampleSnippet(
            "fibonacci",
            "Fibonacci Sequence",
            "Generate the first ten Fibonacci numbers.",
            "Intermediate",
            """
                public class Main {
                    public static void main(String[] args) {
                        long a = 0;
                        long b = 1;
                        for (int i = 0; i < 10; i++) {
                            System.out.print(a + " ");
                            long next = a + b;
                            a = b;
                            b = next;
                        }
                    }
                }
            """.trimIndent(),
            "0 1 1 2 3 5 8 13 21 34",
        ),
        ExampleSnippet(
            "sorting",
            "Sorting Algorithms",
            "Sort an array with the standard library.",
            "Intermediate",
            """
                import java.util.Arrays;

                public class Main {
                    public static void main(String[] args) {
                        int[] values = { 9, 3, 7, 1, 5 };
                        Arrays.sort(values);
                        System.out.println(Arrays.toString(values));
                    }
                }
            """.trimIndent(),
            "[1, 3, 5, 7, 9]",
        ),
        ExampleSnippet(
            "inheritance",
            "Inheritance",
            "Override behavior in a subclass.",
            "Intermediate",
            """
                public class Main {
                    public static void main(String[] args) {
                        Animal animal = new Dog();
                        System.out.println(animal.sound());
                    }
                }

                class Animal {
                    String sound() { return "Some sound"; }
                }

                class Dog extends Animal {
                    @Override
                    String sound() { return "Woof"; }
                }
            """.trimIndent(),
            "Woof",
        ),
    )

    fun lesson(id: String): Lesson? = lessons.firstOrNull { it.id == id }
    fun challenge(id: String): Challenge? = challenges.firstOrNull { it.id == id }
    fun example(id: String): ExampleSnippet? = examples.firstOrNull { it.id == id }
}
