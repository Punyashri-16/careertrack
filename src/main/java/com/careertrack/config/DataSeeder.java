package com.careertrack.config;

import com.careertrack.entity.AptitudeCategory;
import com.careertrack.entity.AptitudeQuestion;
import com.careertrack.entity.DifficultyLevel;
import com.careertrack.entity.InterviewCategory;
import com.careertrack.entity.InterviewQuestion;
import com.careertrack.repository.AptitudeQuestionRepository;
import com.careertrack.repository.InterviewQuestionRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds the shared Interview and Aptitude question banks on startup when tables are empty.
 * Does not create hardcoded user credentials so student accounts remain explicitly user-created.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final InterviewQuestionRepository interviewQuestionRepository;
    private final AptitudeQuestionRepository aptitudeQuestionRepository;

    public DataSeeder(InterviewQuestionRepository interviewQuestionRepository,
                      AptitudeQuestionRepository aptitudeQuestionRepository) {
        this.interviewQuestionRepository = interviewQuestionRepository;
        this.aptitudeQuestionRepository = aptitudeQuestionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (interviewQuestionRepository.count() == 0) {
            List<InterviewQuestion> interviewQuestions = buildInterviewQuestions();
            interviewQuestionRepository.saveAll(interviewQuestions);
            log.info("Seeded {} interview preparation questions.", interviewQuestions.size());
        }

        if (aptitudeQuestionRepository.count() == 0) {
            List<AptitudeQuestion> aptitudeQuestions = buildAptitudeQuestions();
            aptitudeQuestionRepository.saveAll(aptitudeQuestions);
            log.info("Seeded {} aptitude practice questions.", aptitudeQuestions.size());
        }
    }

    private InterviewQuestion iq(InterviewCategory category,
                                 DifficultyLevel difficulty,
                                 String question,
                                 String answer,
                                 String explanation,
                                 String tags) {
        InterviewQuestion q = new InterviewQuestion();
        q.setCategory(category);
        q.setDifficulty(difficulty);
        q.setQuestionText(question);
        q.setAnswer(answer);
        q.setExplanation(explanation);
        q.setTags(tags);
        return q;
    }

    private AptitudeQuestion aq(AptitudeCategory category,
                                DifficultyLevel difficulty,
                                String question,
                                String a,
                                String b,
                                String c,
                                String d,
                                String correct,
                                String explanation) {
        AptitudeQuestion q = new AptitudeQuestion();
        q.setCategory(category);
        q.setDifficulty(difficulty);
        q.setQuestionText(question);
        q.setOptionA(a);
        q.setOptionB(b);
        q.setOptionC(c);
        q.setOptionD(d);
        q.setCorrectOption(correct);
        q.setExplanation(explanation);
        return q;
    }

    private List<InterviewQuestion> buildInterviewQuestions() {
        return List.of(
                // JAVA
                iq(InterviewCategory.JAVA, DifficultyLevel.MEDIUM,
                        "How does HashMap work internally in Java 17?",
                        "HashMap stores entries in an array of buckets indexed by hash(key) & (n - 1). Collisions form a linked list, and once a bucket exceeds TREEIFY_THRESHOLD (8) with capacity >= 64, it converts to a balanced Red-Black tree.",
                        "Hashing reduces average lookup/insert time to O(1). Treeification introduced in Java 8 bounds worst-case collision lookup from O(n) to O(log n). Load factor (default 0.75) triggers resizing by 2x.",
                        "Collections, HashMap, Hashing"),
                iq(InterviewCategory.JAVA, DifficultyLevel.EASY,
                        "What is the difference between String, StringBuilder, and StringBuffer?",
                        "String is immutable. StringBuilder and StringBuffer are mutable; StringBuffer is synchronized (thread-safe) whereas StringBuilder is unsynchronized and faster for single-threaded use.",
                        "Every modification on String allocates a new object in heap/string pool. Use StringBuilder inside loops to avoid O(n^2) memory churn.",
                        "Strings, Memory, Concurrency"),
                iq(InterviewCategory.JAVA, DifficultyLevel.HARD,
                        "Explain the difference between checked and unchecked exceptions and best practices for handling them.",
                        "Checked exceptions extend Exception (excluding RuntimeException) and must be declared or caught at compile time. Unchecked exceptions extend RuntimeException and represent programming or domain logic faults.",
                        "In layered Spring applications, translate low-level checked exceptions (e.g., IOException) into meaningful domain RuntimeExceptions and handle them centrally via @ControllerAdvice.",
                        "Exceptions, Clean Code, Spring"),

                // PYTHON
                iq(InterviewCategory.PYTHON, DifficultyLevel.MEDIUM,
                        "What is the Global Interpreter Lock (GIL) in CPython and how does it affect concurrency?",
                        "The GIL is a mutex allowing only one thread to execute Python bytecode at a time per process. It simplifies memory management (reference counting) but limits CPU-bound multithreading.",
                        "For I/O-bound workloads, threading and asyncio work well because threads release the GIL while waiting on I/O. For CPU-bound tasks, use multiprocessing or C extensions.",
                        "Concurrency, CPython, GIL"),
                iq(InterviewCategory.PYTHON, DifficultyLevel.EASY,
                        "How do lists and tuples differ in Python?",
                        "Lists are mutable sequences ([1, 2]) with dynamic resizing, while tuples are immutable sequences ((1, 2)) that can be hashed if their elements are hashable.",
                        "Because tuples are immutable, they have smaller memory overhead and can serve as dictionary keys or set elements.",
                        "Data Structures, Mutability"),

                // C and C++
                iq(InterviewCategory.C_CPP, DifficultyLevel.MEDIUM,
                        "What is a virtual function and how does dynamic dispatch work in C++?",
                        "A virtual function is a member function declared with the virtual keyword in a base class that can be overridden in derived classes, resolved at runtime via a vtable (virtual method table) and vptr.",
                        "Each polymorphic object stores a hidden vptr pointing to its class's vtable, enabling runtime polymorphism through base pointers or references.",
                        "Polymorphism, vtable, C++"),
                iq(InterviewCategory.C_CPP, DifficultyLevel.EASY,
                        "Compare pointers and references in C++.",
                        "A pointer holds a memory address, can be null, and can be reassigned. A reference is an alias to an existing variable, cannot be null, and cannot be rebound after initialization.",
                        "Prefer references for mandatory non-null parameters and pointers when nullability or pointer arithmetic is required.",
                        "Memory, Pointers, References"),

                // DSA
                iq(InterviewCategory.DSA, DifficultyLevel.MEDIUM,
                        "How do you detect a cycle in a singly linked list in O(1) extra space?",
                        "Use Floyd's Tortoise and Hare algorithm with two pointers: slow moves 1 step and fast moves 2 steps. If they meet, a cycle exists; if fast reaches null, there is no cycle.",
                        "Time complexity is O(n) and auxiliary space is O(1). To find the cycle's entry node, reset one pointer to head and advance both 1 step at a time until they meet.",
                        "Linked List, Two Pointers"),
                iq(InterviewCategory.DSA, DifficultyLevel.MEDIUM,
                        "Compare BFS and DFS graph traversals and their ideal use cases.",
                        "BFS explores level-by-level using a queue and guarantees the shortest path in unweighted graphs. DFS explores deeply using recursion/stack and suits cycle detection, topological sorting, and connected components.",
                        "Both run in O(V + E) time. BFS uses O(V) queue width while DFS uses O(V) recursion/stack depth.",
                        "Graphs, BFS, DFS"),
                iq(InterviewCategory.DSA, DifficultyLevel.HARD,
                        "Explain how QuickSort works and why randomized pivot selection matters.",
                        "QuickSort partitions an array around a pivot so smaller elements lie left and larger lie right, then recursively sorts both halves. Choosing a random pivot avoids O(n^2) worst-case on sorted inputs.",
                        "Average time complexity is O(n log n) with O(log n) stack space in-place.",
                        "Sorting, Divide and Conquer"),

                // DBMS
                iq(InterviewCategory.DBMS, DifficultyLevel.MEDIUM,
                        "What are the ACID properties in relational databases?",
                        "Atomicity (all-or-nothing transaction), Consistency (valid state transitions), Isolation (concurrent transactions do not corrupt each other), and Durability (committed changes survive crashes).",
                        "Databases implement ACID using write-ahead logging (WAL), locks, and MVCC (Multi-Version Concurrency Control).",
                        "Transactions, ACID, SQL"),
                iq(InterviewCategory.DBMS, DifficultyLevel.MEDIUM,
                        "Explain 1NF, 2NF, 3NF, and BCNF normalization.",
                        "1NF removes repeating groups (atomic values); 2NF removes partial dependencies on composite keys; 3NF removes transitive dependencies; BCNF ensures every determinant is a candidate key.",
                        "Normalization minimizes redundancy and update anomalies, though controlled denormalization is sometimes used for read-heavy analytics.",
                        "Normalization, Schema Design"),

                // OS
                iq(InterviewCategory.OS, DifficultyLevel.MEDIUM,
                        "What are the four Coffman conditions required for a deadlock?",
                        "Mutual Exclusion, Hold and Wait, No Preemption, and Circular Wait. Breaking any one condition prevents deadlocks.",
                        "For example, enforcing a strict global ordering on resource acquisition eliminates Circular Wait.",
                        "Deadlock, Concurrency, OS"),
                iq(InterviewCategory.OS, DifficultyLevel.EASY,
                        "What is the difference between a process and a thread?",
                        "A process is an independent execution unit with its own isolated virtual memory space. A thread is a lightweight execution unit within a process sharing heap, code, and file descriptors while keeping its own stack and registers.",
                        "Context switching between threads is faster than between processes because address space mappings do not need to be flushed.",
                        "Processes, Threads, Memory"),

                // COMPUTER NETWORKS
                iq(InterviewCategory.COMPUTER_NETWORKS, DifficultyLevel.MEDIUM,
                        "Compare TCP and UDP protocols.",
                        "TCP is connection-oriented, reliable, ordered, and provides congestion/flow control via a 3-way handshake. UDP is connectionless, lightweight, and faster with no delivery guarantees.",
                        "HTTP/HTTPS and database connections use TCP; live video streaming, DNS lookups, and online gaming often prefer UDP.",
                        "TCP, UDP, Transport Layer"),
                iq(InterviewCategory.COMPUTER_NETWORKS, DifficultyLevel.EASY,
                        "What happens when you type a URL into a browser and press Enter?",
                        "The browser checks cache, resolves the domain via DNS, establishes a TCP connection (and TLS handshake for HTTPS), sends an HTTP request, receives the response, and parses HTML/CSS/JS to render the page.",
                        "Understanding each hop helps diagnose latency, DNS failures, TLS errors, and HTTP status codes.",
                        "HTTP, DNS, TLS"),

                // OOP
                iq(InterviewCategory.OOP, DifficultyLevel.EASY,
                        "Explain the four pillars of Object-Oriented Programming with Java examples.",
                        "Encapsulation (private fields + public methods), Inheritance (extends keyword for shared behavior), Polymorphism (method overloading and overriding), and Abstraction (interfaces and abstract classes hiding implementation details).",
                        "In Spring Boot, service interfaces paired with @Service implementations cleanly demonstrate abstraction and polymorphism.",
                        "OOP, Java, Design"),
                iq(InterviewCategory.OOP, DifficultyLevel.MEDIUM,
                        "When should you prefer composition over inheritance?",
                        "Prefer composition ('has-a') when behavior needs to be mixed flexibly at runtime or when subclasses do not genuinely satisfy an 'is-a' relationship.",
                        "Deep inheritance hierarchies create tight coupling; composition keeps classes modular and easier to test.",
                        "Design Principles, OOP"),

                // HR QUESTIONS
                iq(InterviewCategory.HR, DifficultyLevel.EASY,
                        "How do you answer 'Tell me about yourself' effectively in a placement interview?",
                        "Follow a Present–Past–Future structure: highlight your current degree/key project, mention past technical internships or achievements, and connect your skills to why you are excited about this role.",
                        "Keep your response crisp (60–90 seconds) and tailored to the job description.",
                        "Introduction, HR, Career Pitch"),
                iq(InterviewCategory.HR, DifficultyLevel.MEDIUM,
                        "What is your biggest weakness and how are you improving it?",
                        "Choose a genuine, non-fatal skill gap (e.g., over-polishing details before shipping) and emphasize concrete corrective habits such as time-boxing tasks and seeking early feedback.",
                        "Avoid disguised strengths ('I work too hard')—interviewers value self-awareness and measurable growth.",
                        "Self-Awareness, HR"),

                // COMMUNICATION
                iq(InterviewCategory.COMMUNICATION, DifficultyLevel.EASY,
                        "How should you communicate while solving a live coding problem?",
                        "Clarify constraints and edge cases first, outline a brute-force baseline, explain your optimized approach before coding, narrate key steps cleanly, and walk through a test case.",
                        "Clear thinking out loud lets interviewers collaborate with you and evaluate your engineering clarity.",
                        "Technical Communication, Coding Rounds"),
                iq(InterviewCategory.COMMUNICATION, DifficultyLevel.MEDIUM,
                        "How do you explain a complex technical project to a non-technical stakeholder?",
                        "Start with the user problem and measurable impact, avoid jargon, use relatable analogies, and summarize trade-offs (cost, speed, reliability) clearly.",
                        "Translating technical depth into business outcomes is essential for cross-functional roles.",
                        "Stakeholder Communication"),

                // PROBLEM SOLVING
                iq(InterviewCategory.PROBLEM_SOLVING, DifficultyLevel.MEDIUM,
                        "How do you debug a production bug you cannot immediately reproduce locally?",
                        "Gather logs, error traces, timestamps, and environment differences; isolate inputs; form a hypothesis; write a targeted reproduction test; and verify the fix with regression coverage.",
                        "Structured root-cause analysis prevents guesswork and recurring regressions.",
                        "Debugging, Root Cause Analysis"),
                iq(InterviewCategory.PROBLEM_SOLVING, DifficultyLevel.MEDIUM,
                        "How do you approach an unfamiliar system design or estimation problem?",
                        "Clarify functional and non-functional requirements, estimate scale, sketch high-level components (API, service, DB, cache), identify bottlenecks, and discuss trade-offs.",
                        "Iterative top-down decomposition keeps complex problems manageable.",
                        "System Design, Analytical Thinking"),

                // BEHAVIOURAL
                iq(InterviewCategory.BEHAVIOURAL, DifficultyLevel.MEDIUM,
                        "Tell me about a time you resolved a disagreement in a team project.",
                        "Use the STAR method (Situation, Task, Action, Result): describe the technical disagreement objectively, explain how you listened and benchmarked both options using data, and share the positive outcome.",
                        "Focus on shared goals and objective evidence rather than blaming teammates.",
                        "STAR Method, Teamwork"),
                iq(InterviewCategory.BEHAVIOURAL, DifficultyLevel.MEDIUM,
                        "Describe a situation where you had to learn a new technology quickly under a tight deadline.",
                        "Outline the deadline context, how you broke the learning into core fundamentals and a small prototype, shipped the milestone on time, and documented lessons learned.",
                        "Demonstrates adaptability, ownership, and structured self-learning.",
                        "STAR Method, Adaptability")
        );
    }

    private List<AptitudeQuestion> buildAptitudeQuestions() {
        return List.of(
                // ================= QUANTITATIVE APTITUDE (10) =================
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.EASY,
                        "A student scores 72 out of 90 in a test. What is the percentage score?",
                        "75%", "80%", "82%", "85%", "B",
                        "Percentage = (72 / 90) × 100 = 0.8 × 100 = 80%."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.EASY,
                        "A train 180 m long passes a pole in 9 seconds. What is its speed in km/h?",
                        "60 km/h", "68 km/h", "72 km/h", "80 km/h", "C",
                        "Speed = 180 / 9 = 20 m/s. Converting to km/h: 20 × (18/5) = 72 km/h."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.MEDIUM,
                        "A can complete a project in 12 days and B can complete it in 18 days. Working together, in how many days will they finish?",
                        "6.5 days", "7.2 days", "7.5 days", "8.0 days", "B",
                        "Combined 1-day work = 1/12 + 1/18 = 5/36. Total days = 36/5 = 7.2 days."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.MEDIUM,
                        "If the price of a laptop is increased by 20% and then decreased by 20%, what is the net change?",
                        "No change", "2% decrease", "4% decrease", "4% increase", "C",
                        "Net change = +20 - 20 + (20 × -20)/100 = -4%, i.e., a 4% decrease."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.MEDIUM,
                        "The ratio of ages of Aarav and Meera is 4:5. After 6 years, the ratio becomes 5:6. What is Aarav's current age?",
                        "18 years", "20 years", "24 years", "30 years", "C",
                        "Let ages be 4x and 5x. (4x + 6)/(5x + 6) = 5/6 → 24x + 36 = 25x + 30 → x = 6. Aarav = 4×6 = 24."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.EASY,
                        "What is the simple interest on ₹15,000 at 8% per annum for 3 years?",
                        "₹3,200", "₹3,600", "₹3,800", "₹4,000", "B",
                        "SI = (P × R × T) / 100 = (15000 × 8 × 3) / 100 = ₹3,600."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.MEDIUM,
                        "Two dice are thrown simultaneously. What is the probability of getting a sum equal to 9?",
                        "1/6", "1/9", "1/12", "5/36", "B",
                        "Favorable outcomes for sum 9: (3,6), (4,5), (5,4), (6,3) = 4 out of 36. Probability = 4/36 = 1/9."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.HARD,
                        "A shopkeeper marks an item 40% above cost price and offers a 25% discount. What is the profit percentage?",
                        "5%", "10%", "12%", "15%", "A",
                        "Let CP = 100. MP = 140. SP = 140 × 0.75 = 105. Profit = 5%."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.MEDIUM,
                        "The average of 5 consecutive even numbers is 28. What is the largest of these numbers?",
                        "30", "32", "34", "36", "B",
                        "For consecutive even numbers, average is the middle term (28). The numbers are 24, 26, 28, 30, 32."),
                aq(AptitudeCategory.QUANTITATIVE, DifficultyLevel.HARD,
                        "A pipe fills a tank in 6 hours and an outlet pipe empties it in 10 hours. If both are open, how long to fill the tank?",
                        "12 hours", "15 hours", "16 hours", "18 hours", "B",
                        "Net rate = 1/6 - 1/10 = (5 - 3)/30 = 2/30 = 1/15 per hour. Time = 15 hours."),

                // ================= LOGICAL REASONING (10) =================
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.EASY,
                        "Find the next number in the series: 3, 7, 15, 31, 63, ?",
                        "95", "115", "127", "131", "C",
                        "Pattern: (previous × 2) + 1. Thus (63 × 2) + 1 = 127."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.EASY,
                        "If JAVA is coded as KBWB, how is CODE coded in the same pattern?",
                        "DPEF", "DPDF", "BNCD", "CPEF", "A",
                        "Each letter shifts +1 forward in the alphabet: C→D, O→P, D→E, E→F = DPEF."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.MEDIUM,
                        "Pointing to a photograph, Riya said, 'He is the only son of my grandfather's only son.' How is the person related to Riya?",
                        "Cousin", "Uncle", "Brother", "Father", "C",
                        "Grandfather's only son is Riya's father. Father's only son is Riya's brother."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.MEDIUM,
                        "Statements: All developers are problem-solvers. Some problem-solvers are mentors. Conclusions: I. Some developers are mentors. II. All mentors are problem-solvers.",
                        "Only I follows", "Only II follows", "Both follow", "Neither follows", "D",
                        "There is no definite overlap required between developers and mentors, nor are all mentors necessarily problem-solvers."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.EASY,
                        "Find the odd one out: 16, 25, 36, 48, 64",
                        "16", "25", "48", "64", "C",
                        "16 (4²), 25 (5²), 36 (6²), and 64 (8²) are perfect squares; 48 is not."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.MEDIUM,
                        "A person walks 5 km North, turns right and walks 4 km, then turns right and walks 5 km. How far and in which direction is he from the start?",
                        "4 km East", "4 km West", "5 km North", "9 km East", "A",
                        "North 5 km and South 5 km cancel vertically, leaving 4 km East of the starting point."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.MEDIUM,
                        "Five students A, B, C, D, E sit in a row facing North. D is to the immediate right of C. B is between A and C. E is at the right end. Who sits in the middle?",
                        "A", "B", "C", "D", "C",
                        "Order from left to right is A, B, C, D, E. The middle student is C."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.HARD,
                        "Complete the analogy: Compiler : Code :: Architect : ?",
                        "Brick", "Blueprint", "Cement", "Hammer", "B",
                        "A compiler processes and translates code; an architect designs a blueprint."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.MEDIUM,
                        "In a certain clock, the minute hand and hour hand overlap every how many minutes (approx.)?",
                        "60 minutes", "65.45 minutes", "62.5 minutes", "70 minutes", "B",
                        "Relative speed = 5.5°/min. 360 / 5.5 = 720/11 ≈ 65.45 minutes."),
                aq(AptitudeCategory.LOGICAL, DifficultyLevel.HARD,
                        "If 1st January 2024 was a Monday, what day of the week was 1st January 2025?",
                        "Tuesday", "Wednesday", "Thursday", "Friday", "B",
                        "2024 is a leap year (366 days = 52 weeks + 2 odd days). Monday + 2 days = Wednesday."),

                // ================= VERBAL ABILITY (10) =================
                aq(AptitudeCategory.VERBAL, DifficultyLevel.EASY,
                        "Choose the synonym closest in meaning to 'PRAGMATIC':",
                        "Idealistic", "Practical", "Hesitant", "Verbose", "B",
                        "'Pragmatic' means dealing with things sensibly and realistically in a practical way."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.EASY,
                        "Choose the antonym of 'MITIGATE':",
                        "Alleviate", "Aggravate", "Soften", "Stabilize", "B",
                        "'Mitigate' means to make less severe; its opposite is 'aggravate' (worsen)."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.MEDIUM,
                        "Identify the grammatically correct sentence:",
                        "Neither the manager nor the engineers was notified.",
                        "Neither the manager nor the engineers were notified.",
                        "Neither the manager or the engineers were notified.",
                        "Neither the manager nor the engineers is notified.", "B",
                        "With 'neither...nor', the verb agrees with the nearer subject ('engineers', plural → 'were')."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.EASY,
                        "Fill in the blank: She was commended ____ her analytical clarity during the presentation.",
                        "to", "for", "with", "over", "B",
                        "The standard idiomatic preposition is 'commended for' an achievement or quality."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.MEDIUM,
                        "Choose the one-word substitution for 'capable of being interpreted in more than one way':",
                        "Unanimous", "Ambiguous", "Ephemeral", "Lucid", "B",
                        "'Ambiguous' means open to more than one interpretation."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.MEDIUM,
                        "Select the correctly spelled word:",
                        "Accomodate", "Accommodate", "Acommodate", "Acomodate", "B",
                        "'Accommodate' contains double 'c' and double 'm'."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.HARD,
                        "Choose the best improvement for the underlined part: 'Scarcely had the server restarted than requests surged.'",
                        "when requests surged", "then requests surged", "while requests surged", "No improvement", "A",
                        "'Scarcely...when' and 'Hardly...when' are correct correlative conjunctions (not 'than')."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.MEDIUM,
                        "What does the idiom 'to hit the ground running' mean?",
                        "To postpone a difficult project",
                        "To start something immediately and energetically with full effectiveness",
                        "To abandon a strategy mid-way",
                        "To evaluate risks slowly", "B",
                        "'Hit the ground running' describes starting a new role or task smoothly and energetically."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.EASY,
                        "Choose the synonym of 'CONCISE':",
                        "Lengthy", "Succinct", "Ambiguous", "Redundant", "B",
                        "'Concise' and 'succinct' both mean brief and clearly expressed."),
                aq(AptitudeCategory.VERBAL, DifficultyLevel.HARD,
                        "Read the premise: 'Although automated tests catch regressions early, they cannot replace thoughtful architecture reviews.' The author implies that:",
                        "Automated tests are unnecessary if reviews exist.",
                        "Both automated testing and architectural review serve distinct, complementary purposes.",
                        "Architecture reviews find all runtime bugs.",
                        "Regression bugs only occur without code reviews.", "B",
                        "The sentence contrasts both practices to highlight that automated tests do not substitute for design reviews."),

                // ================= DATA INTERPRETATION (10) =================
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.EASY,
                        "A college placed 120 students in 2024 and 150 students in 2025. What is the percentage increase in placements?",
                        "20%", "25%", "30%", "35%", "B",
                        "Increase = 30. Percentage increase = (30 / 120) × 100 = 25%."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.EASY,
                        "In a campus drive, 400 students took the test. 60% cleared Aptitude, and 50% of those cleared Technical Round. How many cleared Technical Round?",
                        "100", "120", "150", "200", "B",
                        "Aptitude qualifiers = 60% of 400 = 240. Technical qualifiers = 50% of 240 = 120."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.MEDIUM,
                        "Monthly expenses of a student are: Rent ₹8,000, Food ₹5,000, Travel ₹2,000, Books ₹1,000, Savings ₹4,000. What angle does Food represent on a pie chart?",
                        "72°", "90°", "108°", "120°", "B",
                        "Total = ₹20,000. Food share = 5000/20000 = 1/4. Pie angle = (1/4) × 360° = 90°."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.MEDIUM,
                        "Quarterly revenue (in ₹ Lakh) of a startup was Q1: 40, Q2: 52, Q3: 48, Q4: 60. What is the average quarterly revenue?",
                        "₹48 Lakh", "₹50 Lakh", "₹52 Lakh", "₹54 Lakh", "B",
                        "Sum = 40 + 52 + 48 + 60 = 200. Average = 200 / 4 = ₹50 Lakh."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.MEDIUM,
                        "Department offers: CSE 90, ECE 60, IT 50, ME 40. What is the ratio of CSE+IT offers to ECE+ME offers?",
                        "7:5", "5:4", "3:2", "9:5", "A",
                        "CSE + IT = 90 + 50 = 140. ECE + ME = 60 + 40 = 100. Ratio = 140:100 = 7:5."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.HARD,
                        "A company's applications rose from 2,000 in 2023 to 2,500 in 2024 and 3,000 in 2025. What was the percentage growth from 2024 to 2025?",
                        "15%", "20%", "25%", "50%", "B",
                        "Growth from 2024 to 2025 = (3000 - 2500) / 2500 × 100 = 500/2500 × 100 = 20%."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.MEDIUM,
                        "If 35% of 800 job applicants are internships and the rest are full-time roles, how many full-time applications are there?",
                        "280", "480", "520", "560", "C",
                        "Full-time share = 65% of 800 = 0.65 × 800 = 520."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.HARD,
                        "Test scores across 4 mock assessments are 64, 72, 80, and 84. By what percentage is the highest score greater than the lowest score?",
                        "20%", "25%", "31.25%", "35%", "C",
                        "Difference = 84 - 64 = 20. Percentage = (20 / 64) × 100 = 31.25%."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.EASY,
                        "Out of 250 coding submissions, 175 passed all test cases. What fraction of submissions failed at least one test case?",
                        "3/10", "7/10", "1/4", "2/5", "A",
                        "Failed = 250 - 175 = 75. Fraction = 75/250 = 3/10."),
                aq(AptitudeCategory.DATA_INTERPRETATION, DifficultyLevel.HARD,
                        "In a bar chart, Server A handled 1,200 req/min at 80% capacity and Server B handled 900 req/min at 60% capacity. Which server has higher maximum capacity?",
                        "Server A (1,500 req/min)", "Server B (1,500 req/min)", "Both have equal maximum capacity (1,500 req/min)", "Cannot be determined", "C",
                        "Server A max = 1200 / 0.8 = 1,500 req/min. Server B max = 900 / 0.6 = 1,500 req/min. Both are equal.")
        );
    }
}
