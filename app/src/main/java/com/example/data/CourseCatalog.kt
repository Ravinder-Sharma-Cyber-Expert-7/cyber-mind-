package com.example.data

object CourseCatalog {

    val defaultCourses: List<CourseEntity> = listOf(
        CourseEntity(
            id = "ai_course",
            title = "AI Course",
            subtitle = "Foundations of Modern Artificial Intelligence & Prompt Engineering",
            description = "Master machine learning foundations, neural networks, large language models, and practical automation workflows with guided labs.",
            category = "Artificial Intelligence",
            paidCourse = false,
            priceInr = 0,
            level = "Beginner",
            durationLabel = "4 Weeks",
            published = true,
            syllabus = listOf(
                "How Neural Networks & Transformers Think",
                "Structured Prompt Engineering & Reasoning Chains",
                "Building Practical AI Workflows & Agents",
                "AI Safety, Hallucination Guards & Ethics"
            )
        ),
        CourseEntity(
            id = "cyber_security",
            title = "Cyber Security",
            subtitle = "Defensive Security, Networking, CIA Triad & Threat Hunting",
            description = "Learn real-world defense fundamentals: TCP/IP packet inspection, firewall hardening, password cryptography, phishing defense, and incident triage.",
            category = "Cyber Security",
            paidCourse = false,
            priceInr = 0,
            level = "Beginner",
            durationLabel = "4 Weeks",
            published = true,
            syllabus = listOf(
                "CIA Triad, Attack Surfaces & Threat Modeling",
                "Network Protocols, Ports & Firewall Rules",
                "Hashing, Encryption & Zero-Trust Auth",
                "SOC Log Analysis & Incident Response Drill"
            )
        ),
        CourseEntity(
            id = "ethical_hacking_fundamentals",
            title = "Ethical Hacking Fundamentals",
            subtitle = "CEH-Aligned Reconnaissance, Scanning & Controlled Lab Assessment",
            description = "Hands-on ethical hacking blueprint covering Kali Linux setup, passive/active reconnaissance, Nmap enumeration, and vulnerability reporting.",
            category = "Ethical Hacking",
            paidCourse = true,
            priceInr = 4999,
            level = "Intermediate",
            durationLabel = "8 Weeks",
            published = true,
            syllabus = listOf(
                "Legal Scope, Lab Virtualization & Kali Essentials",
                "OSINT Footprint & Active Port Enumeration",
                "Web App OWASP Top 10 Fundamentals",
                "Professional Vulnerability Reporting"
            )
        ),
        CourseEntity(
            id = "advanced_ethical_hacking",
            title = "Advanced Ethical Hacking",
            subtitle = "Red Teaming, Exploit Analysis, Privilege Escalation & Defense",
            description = "Deep-dive offensive security training for advanced learners: Active Directory defense, API penetration testing, binary hardening, and blue-team mitigation.",
            category = "Ethical Hacking",
            paidCourse = true,
            priceInr = 4999,
            level = "Advanced",
            durationLabel = "10 Weeks",
            published = true,
            syllabus = listOf(
                "Advanced Network Pivoting & Tunneling",
                "Web & REST API Security Auditing",
                "Linux & Windows Privilege Escalation Defense",
                "Full Red-Blue Engagement Capstone"
            )
        ),
        CourseEntity(
            id = "python_3",
            title = "Python 3",
            subtitle = "Complete Python 3 Programming for Automation & Security Tools",
            description = "Write clean production Python 3 from variables and OOP to socket scripting, JSON APIs, file forensics, and security automation scripts.",
            category = "Programming",
            paidCourse = true,
            priceInr = 4999,
            level = "Beginner to Pro",
            durationLabel = "8 Weeks",
            published = true,
            syllabus = listOf(
                "Python 3 Core Syntax, Data Structures & Functions",
                "Object-Oriented Design & Modules",
                "Networking, Sockets & HTTP Automation",
                "Building Custom Cyber Utility Scripts"
            )
        ),
        CourseEntity(
            id = "java",
            title = "Java",
            subtitle = "Core Java, OOP Architecture, Collections & Backend Engineering",
            description = "Master enterprise Java programming including JVM internals, strong OOP design patterns, multithreading, JDBC, and secure API fundamentals.",
            category = "Programming",
            paidCourse = true,
            priceInr = 4999,
            level = "Beginner to Pro",
            durationLabel = "8 Weeks",
            published = true,
            syllabus = listOf(
                "JVM Architecture, Types & Control Flow",
                "Classes, Interfaces, Polymorphism & Generics",
                "Collections Framework & Concurrency",
                "Secure File I/O & Backend Service Design"
            )
        ),
        CourseEntity(
            id = "ai_development",
            title = "AI Development",
            subtitle = "Build Custom AI Assistants like Radha AI, Mayra AI & CYBER-REVO AI",
            description = "End-to-end engineering of custom AI assistants, voice pipelines, RAG knowledge systems, WhatsApp AI auto-reply bots, and mobile/web AI deployment.",
            category = "Artificial Intelligence",
            paidCourse = true,
            priceInr = 4999,
            level = "Intermediate",
            durationLabel = "8 Weeks",
            published = true,
            syllabus = listOf(
                "LLM Architecture, Context Windows & System Prompts",
                "Structured JSON Tool Calling & Memory",
                "Voice & Multimodal Assistant Pipelines",
                "Deploying Production AI Apps Securely"
            )
        ),
        CourseEntity(
            id = "web_development",
            title = "Web Development",
            subtitle = "Modern Full-Stack Web Engineering & Secure App Deployment",
            description = "Build responsive, high-speed, OWASP-hardened web apps using HTML5, CSS3, JavaScript, REST APIs, authentication, and cloud hosting.",
            category = "Web Development",
            paidCourse = true,
            priceInr = 4999,
            level = "Beginner to Pro",
            durationLabel = "8 Weeks",
            published = true,
            syllabus = listOf(
                "Semantic HTML5 & Responsive Modern CSS",
                "Modern JavaScript ES6+ & Async Fetch",
                "Authentication, Databases & REST APIs",
                "XSS/CSRF Hardening & Production Deployment"
            )
        ),
        CourseEntity(
            id = "bug_bounty_web_pentesting",
            title = "Bug Bounty & Web Pentesting",
            subtitle = "OWASP Top 10, Burp Suite Workflows & Responsible Disclosure",
            description = "Learn professional bug bounty methodology: subdomain discovery, IDOR & broken access control testing, SQLi/XSS auditing, and high-impact HackerOne/Bugcrowd reports.",
            category = "Ethical Hacking",
            paidCourse = true,
            priceInr = 4999,
            level = "Intermediate to Pro",
            durationLabel = "10 Weeks",
            published = true,
            syllabus = listOf(
                "Reconnaissance, Subdomain Enumeration & Asset Mapping",
                "Burp Suite Proxy, Repeater & Auth Testing",
                "IDOR, SSRF, XSS & SQL Injection Mitigation",
                "Writing Winning Bug Bounty PoC Reports"
            )
        ),
        CourseEntity(
            id = "android_app_dev_kotlin",
            title = "Android App Development (Kotlin)",
            subtitle = "Jetpack Compose, Firebase Real-Time Apps & Mobile Security",
            description = "Build real production Android applications with Kotlin, Material 3 Jetpack Compose, Firebase Auth/Firestore, AI integration, and APK security hardening.",
            category = "Mobile Development",
            paidCourse = true,
            priceInr = 4999,
            level = "Beginner to Pro",
            durationLabel = "10 Weeks",
            published = true,
            syllabus = listOf(
                "Kotlin Fundamentals, Coroutines & StateFlow",
                "Jetpack Compose Material 3 Dark Cyber UI",
                "Firebase Firestore, Auth & AI Logic Integration",
                "Android Security Hardening & Play Store Release"
            )
        ),
        CourseEntity(
            id = "linux_network_security",
            title = "Linux & Network Security Mastery",
            subtitle = "Kali/Ubuntu Administration, Bash Automation & Packet Analysis",
            description = "Master Linux command line, SSH key hardening, iptables/ufw firewalls, Wireshark packet inspection, and Bash scripting for cyber defenders.",
            category = "Cyber Security",
            paidCourse = true,
            priceInr = 4999,
            level = "Intermediate",
            durationLabel = "6 Weeks",
            published = true,
            syllabus = listOf(
                "Linux Filesystem, Permissions & Process Control",
                "Bash Scripting & Automated Security Audits",
                "SSH Hardening, UFW Firewall & Fail2Ban",
                "Wireshark Packet Capture & Anomaly Hunting"
            )
        ),
        CourseEntity(
            id = "cyber_forensics_ir",
            title = "Cyber Forensics & Anti-RAT Defense",
            subtitle = "Spyware Detection, Scam Recovery & Digital Evidence Triage",
            description = "Practical digital forensics and incident response: identifying persistence mechanisms, detecting RAT/spyware indicators, preserving artifacts, and hardening endpoints.",
            category = "Cyber Security",
            paidCourse = true,
            priceInr = 4999,
            level = "Advanced",
            durationLabel = "8 Weeks",
            published = true,
            syllabus = listOf(
                "Digital Evidence Acquisition & Chain of Custody",
                "Detecting RATs, Spyware & Suspicious Network Beacons",
                "Memory & Log Forensics Triage",
                "Account Recovery & Post-Incident Hardening"
            )
        )
    )

    val dailyTips: List<String> = listOf(
        "Never reuse passwords across admin panels; combine a passphrase with hardware or TOTP 2FA.",
        "Always validate user input server-side — client validation only improves UX, never security.",
        "Inspect open listening ports on your lab machine regularly using ss -tulnp or netstat.",
        "Keep TLS certificates valid and enforce HTTPS HSTS headers on every web deployment.",
        "Use parameterized queries in SQL and strict schema validation in NoSQL to prevent injection.",
        "Practice ethical hacking strictly inside authorized local virtual labs or bug bounty scopes."
    )

    fun lessonsForCourse(course: CourseEntity): List<LessonModule> {
        val topics = if (course.syllabus.isNotEmpty()) {
            course.syllabus
        } else {
            listOf(
                "Core Architecture & Foundations",
                "Hands-On Security & Code Lab",
                "Real-World Project Implementation",
                "Audit, Hardening & Deployment"
            )
        }
        return topics.mapIndexed { idx, topic ->
            LessonModule(
                id = "${course.id}_lesson_${idx + 1}",
                title = "Module ${idx + 1}: $topic",
                summary = buildLessonSummary(course.id, idx, topic),
                labCommandOrCode = buildLabSnippet(course.id, idx),
                practiceTask = "Complete the guided exercise above in your local lab, verify the output, and mark this module completed to advance toward your verified certificate."
            )
        }
    }

    private fun buildLessonSummary(courseId: String, index: Int, topic: String): String = when (courseId) {
        "ai_course" -> when (index) {
            0 -> "Understand tokens, embeddings, attention mechanisms, and why modern transformer models excel at reasoning and code synthesis."
            1 -> "Learn system instructions, few-shot framing, and structured JSON output schemas to make AI deterministic and reliable."
            2 -> "Chain retrieval, verification, and memory layers together to build real-world productivity and study assistants."
            else -> "Audit AI prompts for prompt injection, data leakage, and factual verification before shipping to users."
        }
        "cyber_security" -> when (index) {
            0 -> "Master Confidentiality, Integrity, and Availability (CIA Triad) and map real attack vectors across endpoints and networks."
            1 -> "Analyze TCP 3-way handshakes, common service ports (22, 80, 443, 53), and stateful firewall deny-by-default rules."
            2 -> "Compare SHA-256 hashing, salted password storage (Argon2/bcrypt), AES-256 encryption, and TLS key exchange."
            else -> "Read authentication logs to spot brute-force bursts, anomalous IPs, and execute clean containment steps."
        }
        "python_3" -> "Hands-on Python 3 drill for $topic: write clean, typed, modular code and test edge cases in your local interpreter."
        "java" -> "Hands-on Java module for $topic: build type-safe classes, handle exceptions cleanly, and verify memory-safe collections."
        "android_app_dev_kotlin" -> "Hands-on Kotlin & Jetpack Compose lab for $topic: architect reactive StateFlow ViewModels and secure Android builds."
        "bug_bounty_web_pentesting" -> "Structured OWASP bug bounty lab for $topic: identify root causes safely in local target containers and write reproducible PoCs."
        "linux_network_security" -> "Terminal & networking drill for $topic: lock down Linux services, audit active sockets, and automate checks with Bash."
        "cyber_forensics_ir" -> "Defensive forensics walkthrough for $topic: inspect process trees, startup persistence, and network sockets to isolate threats."
        else -> "Structured Cyber Mind lab covering $topic. Study the technical concept, practice the terminal/code snippet below in a safe local environment, and verify your mastery in the quiz."
    }

    private fun buildLabSnippet(courseId: String, index: Int): String = when (courseId) {
        "ai_course", "ai_development" -> when (index % 2) {
            0 -> """# Structured System Prompt Pattern
role: "Cyber Security Mentor"
rules:
  - Explain concepts step-by-step
  - Verify defensive best practices
output_format: JSON { topic, steps[], key_takeaway }"""
            else -> """# Python AI Pipeline Check
def build_prompt(topic: str, level: str) -> dict:
    return {"topic": topic, "level": level, "verified": True}
print(build_prompt("Zero Trust", "Pro"))"""
        }
        "cyber_security", "ethical_hacking_fundamentals", "advanced_ethical_hacking", "bug_bounty_web_pentesting", "linux_network_security", "cyber_forensics_ir" -> when (index % 2) {
            0 -> """# Local Authorized Lab Network Check
$ ss -tulnp
$ nmap -sV -Pn 127.0.0.1
# Verify only required ports are exposed"""
            else -> """# SHA-256 File Integrity Verification
$ sha256sum lab_payload.bin
# Compare digest against trusted checksum"""
        }
        "python_3" -> """# Python 3 Port Status Lab (Localhost Only)
import socket
for port in (80, 443, 8080):
    with socket.socket() as s:
        s.settimeout(0.3)
        open_flag = s.connect_ex(("127.0.0.1", port)) == 0
        print(f"Port {port}: {'OPEN' if open_flag else 'CLOSED'}")"""
        "java" -> """// Java 17+ Secure Record & Validation
public record Student(String name, String track) {
    public Student {
        if (name == null || name.isBlank()) throw new IllegalArgumentException();
    }
}"""
        "android_app_dev_kotlin" -> """// Jetpack Compose Reactive UI State
data class LessonUiState(val title: String, val completed: Boolean)
val progressPercent = (completedCount * 100) / totalLessons.coerceAtLeast(1)"""
        else -> """// Secure Web Response Headers
Content-Security-Policy: default-src 'self'
Strict-Transport-Security: max-age=31536000; includeSubDomains
X-Content-Type-Options: nosniff"""
    }

    fun quizForCourse(course: CourseEntity): List<QuizQuestion> = when (course.id) {
        "ai_course", "ai_development" -> listOf(
            QuizQuestion(
                id = "q1",
                question = "What is the primary purpose of a System Instruction in an LLM?",
                options = listOf(
                    "To guide the model's role, tone, and safety rules",
                    "To compress JPEG files",
                    "To replace network firewalls",
                    "To disable encryption"
                ),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q2",
                question = "Why use structured JSON schemas for AI responses in apps?",
                options = listOf(
                    "To guarantee predictable, machine-parseable fields",
                    "To slow down response speed",
                    "To hide UI buttons",
                    "To bypass authentication"
                ),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q3",
                question = "Which practice prevents prompt injection risks?",
                options = listOf(
                    "Separating untrusted user input and validating outputs server-side",
                    "Hardcoding admin passwords in prompts",
                    "Trusting all model output blindly",
                    "Disabling HTTPS"
                ),
                correctIndex = 0
            )
        )
        "python_3" -> listOf(
            QuizQuestion(
                id = "q1",
                question = "Which Python construct automatically closes a file or socket?",
                options = listOf("with statement (context manager)", "goto loop", "global keyword", "pass block"),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q2",
                question = "What is the time complexity of looking up a key in a Python dict on average?",
                options = listOf("O(1)", "O(n^2)", "O(n log n)", "O(2^n)"),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q3",
                question = "Which standard library module encodes/decodes JSON in Python 3?",
                options = listOf("json", "csv_only", "xmlrpc_raw", "turtle"),
                correctIndex = 0
            )
        )
        "java" -> listOf(
            QuizQuestion(
                id = "q1",
                question = "Which OOP principle lets one interface support multiple concrete implementations?",
                options = listOf("Polymorphism", "Fragmentation", "Shadowing", "Polling"),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q2",
                question = "Which Java collection guarantees unique elements with fast lookup?",
                options = listOf("HashSet", "ArrayList", "LinkedList", "Stack"),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q3",
                question = "Why use PreparedStatement in Java database queries?",
                options = listOf("Prevents SQL injection via parameterized queries", "Disables transactions", "Skips compilation", "Stores plain-text passwords"),
                correctIndex = 0
            )
        )
        "android_app_dev_kotlin" -> listOf(
            QuizQuestion(
                id = "q1",
                question = "Why should StateFlow be collected with collectAsStateWithLifecycle() in Compose?",
                options = listOf("Stops collecting when UI goes to background, preventing leaks", "Disables recomposition", "Bypasses ViewModel", "Forces blocking I/O on main thread"),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q2",
                question = "What is the Google Play compliant way to let users pick a photo on modern Android?",
                options = listOf("Android Photo Picker (PickVisualMedia)", "Requesting broad READ_EXTERNAL_STORAGE", "Scanning /sdcard manually", "Hardcoding file paths"),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q3",
                question = "Where should API keys or sensitive credentials never be stored?",
                options = listOf("Hardcoded in Kotlin source files", "Encrypted server-side environment", "Backend proxy", "App Check attested endpoints"),
                correctIndex = 0
            )
        )
        else -> listOf(
            QuizQuestion(
                id = "q1",
                question = "What do the three letters of the CIA Triad stand for in Cyber Security?",
                options = listOf(
                    "Confidentiality, Integrity, Availability",
                    "Coding, Indexing, Automation",
                    "Control, Inspection, Auditing",
                    "Cloud, Internet, Access"
                ),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q2",
                question = "Which principle grants a user only the minimum permissions needed?",
                options = listOf(
                    "Principle of Least Privilege",
                    "Security through Obscurity",
                    "Open Relay Access",
                    "Default Admin Escalation"
                ),
                correctIndex = 0
            ),
            QuizQuestion(
                id = "q3",
                question = "Before conducting any penetration test, what is strictly mandatory?",
                options = listOf(
                    "Explicit written authorization and defined scope",
                    "Turning off all logging",
                    "Testing random public servers",
                    "Sharing credentials publicly"
                ),
                correctIndex = 0
            )
        )
    }
}
