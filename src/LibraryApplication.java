package com.library;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.*;
import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.*;

// ══════════════════════════════════════════════════════════════════════════════
// TASK 5 — Digital Library Management System
// Stack  : Spring Boot 3 + H2 (in-memory) + REST API + HTML/CSS frontend
// Run    : mvn spring-boot:run  OR  java -jar library.jar
// UI     : http://localhost:8080
// ══════════════════════════════════════════════════════════════════════════════

@SpringBootApplication
public class LibraryApplication {
    public static void main(String[] args) {
        SpringApplication.run(LibraryApplication.class, args);
    }
}

// ── Security: permit all for demo ─────────────────────────────────────────────
@Configuration
class SecurityConfig {
    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http.csrf(c -> c.disable())
            .authorizeHttpRequests(a -> a.anyRequest().permitAll());
        return http.build();
    }
}

// ── Schema + seed ─────────────────────────────────────────────────────────────
@Configuration
class DbInit {
    @Bean
    org.springframework.boot.ApplicationRunner init(JdbcTemplate db) {
        return args -> {
            db.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id       INTEGER PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL,
                    role     VARCHAR(10) DEFAULT 'USER'
                )""");
            db.execute("""
                CREATE TABLE IF NOT EXISTS books (
                    id        INTEGER PRIMARY KEY AUTO_INCREMENT,
                    title     VARCHAR(200) NOT NULL,
                    author    VARCHAR(100) NOT NULL,
                    isbn      VARCHAR(20) UNIQUE NOT NULL,
                    category  VARCHAR(50),
                    quantity  INT DEFAULT 1,
                    available INT DEFAULT 1
                )""");
            db.execute("""
                CREATE TABLE IF NOT EXISTS issues (
                    id         INTEGER PRIMARY KEY AUTO_INCREMENT,
                    book_id    INT NOT NULL,
                    user_id    INT NOT NULL,
                    issue_date DATE NOT NULL,
                    due_date   DATE NOT NULL,
                    return_date DATE,
                    fine       DECIMAL(8,2) DEFAULT 0
                )""");
            db.execute("""
                CREATE TABLE IF NOT EXISTS bookings (
                    id         INTEGER PRIMARY KEY AUTO_INCREMENT,
                    book_id    INT NOT NULL,
                    user_id    INT NOT NULL,
                    booked_on  DATE NOT NULL
                )""");
            db.execute("""
                CREATE TABLE IF NOT EXISTS queries (
                    id        INTEGER PRIMARY KEY AUTO_INCREMENT,
                    user_id   INT,
                    name      VARCHAR(100),
                    email     VARCHAR(100),
                    message   TEXT,
                    submitted DATE
                )""");

            // Seed admin + demo user
            db.update("MERGE INTO users (username,password,role) KEY(username) VALUES(?,?,?)",
                "admin","admin123","ADMIN");
            db.update("MERGE INTO users (username,password,role) KEY(username) VALUES(?,?,?)",
                "alice","alice123","USER");

            // Seed books
            Object[][] books = {
                {"Clean Code","Robert C. Martin","978-0132350884","Programming",5,5},
                {"The Pragmatic Programmer","Andrew Hunt","978-0201616224","Programming",3,3},
                {"Design Patterns","GoF","978-0201633610","Programming",2,2},
                {"To Kill a Mockingbird","Harper Lee","978-0061935466","Fiction",4,4},
                {"1984","George Orwell","978-0451524935","Fiction",6,6},
                {"Sapiens","Yuval Noah Harari","978-0062316097","History",3,3},
            };
            for (Object[] b : books)
                db.update("""
                    MERGE INTO books (title,author,isbn,category,quantity,available)
                    KEY(isbn) VALUES(?,?,?,?,?,?)""", b);
        };
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// REST CONTROLLERS
// ══════════════════════════════════════════════════════════════════════════════

@RestController
@RequestMapping("/api/auth")
class AuthController {
    private final JdbcTemplate db;
    AuthController(JdbcTemplate db) { this.db = db; }

    @PostMapping("/login")
    ResponseEntity<?> login(@RequestBody Map<String,String> body) {
        String u = body.get("username"), p = body.get("password");
        List<Map<String,Object>> rows = db.queryForList(
            "SELECT * FROM users WHERE username=? AND password=?", u, p);
        if (rows.isEmpty()) return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
        Map<String,Object> user = rows.get(0);
        return ResponseEntity.ok(Map.of(
            "id",   user.get("ID"),
            "username", user.get("USERNAME"),
            "role", user.get("ROLE")
        ));
    }

    @PostMapping("/register")
    ResponseEntity<?> register(@RequestBody Map<String,String> body) {
        try {
            db.update("INSERT INTO users(username,password,role) VALUES(?,?,'USER')",
                body.get("username"), body.get("password"));
            return ResponseEntity.ok(Map.of("message","Registered successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error","Username taken"));
        }
    }
}

@RestController
@RequestMapping("/api/books")
class BookController {
    private final JdbcTemplate db;
    BookController(JdbcTemplate db) { this.db = db; }

    @GetMapping
    List<Map<String,Object>> all(
            @RequestParam(required=false) String category,
            @RequestParam(required=false) String q) {
        if (q != null && !q.isBlank())
            return db.queryForList("SELECT * FROM books WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ?",
                "%"+q.toLowerCase()+"%", "%"+q.toLowerCase()+"%");
        if (category != null && !category.isBlank())
            return db.queryForList("SELECT * FROM books WHERE category=?", category);
        return db.queryForList("SELECT * FROM books ORDER BY title");
    }

    @PostMapping
    ResponseEntity<?> add(@RequestBody Map<String,Object> b) {
        db.update("INSERT INTO books(title,author,isbn,category,quantity,available) VALUES(?,?,?,?,?,?)",
            b.get("title"),b.get("author"),b.get("isbn"),b.get("category"),
            b.get("quantity"),b.get("quantity"));
        return ResponseEntity.ok(Map.of("message","Book added"));
    }

    @PutMapping("/{id}")
    ResponseEntity<?> update(@PathVariable int id, @RequestBody Map<String,Object> b) {
        db.update("UPDATE books SET title=?,author=?,isbn=?,category=?,quantity=? WHERE id=?",
            b.get("title"),b.get("author"),b.get("isbn"),b.get("category"),b.get("quantity"),id);
        return ResponseEntity.ok(Map.of("message","Updated"));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<?> delete(@PathVariable int id) {
        db.update("DELETE FROM books WHERE id=?", id);
        return ResponseEntity.ok(Map.of("message","Deleted"));
    }
}

@RestController
@RequestMapping("/api/issues")
class IssueController {
    private final JdbcTemplate db;
    IssueController(JdbcTemplate db) { this.db = db; }

    @PostMapping("/issue")
    ResponseEntity<?> issue(@RequestBody Map<String,Object> body) {
        int bookId = (int) body.get("bookId"), userId = (int) body.get("userId");
        List<Map<String,Object>> book = db.queryForList("SELECT available FROM books WHERE id=?", bookId);
        if (book.isEmpty() || (int)book.get(0).get("AVAILABLE") < 1)
            return ResponseEntity.badRequest().body(Map.of("error","Not available"));
        LocalDate today = LocalDate.now();
        db.update("INSERT INTO issues(book_id,user_id,issue_date,due_date) VALUES(?,?,?,?)",
            bookId, userId, today, today.plusDays(14));
        db.update("UPDATE books SET available=available-1 WHERE id=?", bookId);
        return ResponseEntity.ok(Map.of("message","Book issued. Due: " + today.plusDays(14)));
    }

    @PostMapping("/return")
    ResponseEntity<?> returnBook(@RequestBody Map<String,Object> body) {
        int issueId = (int) body.get("issueId");
        List<Map<String,Object>> rows = db.queryForList(
            "SELECT * FROM issues WHERE id=? AND return_date IS NULL", issueId);
        if (rows.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error","Not found or already returned"));
        Map<String,Object> issue = rows.get(0);
        LocalDate due   = LocalDate.parse(issue.get("DUE_DATE").toString());
        LocalDate today = LocalDate.now();
        double fine = today.isAfter(due) ? due.until(today).getDays() * 5.0 : 0;
        db.update("UPDATE issues SET return_date=?, fine=? WHERE id=?", today, fine, issueId);
        db.update("UPDATE books SET available=available+1 WHERE id=?", issue.get("BOOK_ID"));
        return ResponseEntity.ok(Map.of("message","Returned","fine", fine));
    }

    @GetMapping
    List<Map<String,Object>> all() {
        return db.queryForList("""
            SELECT i.*,b.title,b.author,u.username
            FROM issues i JOIN books b ON b.id=i.book_id JOIN users u ON u.id=i.user_id
            ORDER BY i.issue_date DESC""");
    }

    @GetMapping("/user/{userId}")
    List<Map<String,Object>> byUser(@PathVariable int userId) {
        return db.queryForList("""
            SELECT i.*,b.title,b.author FROM issues i JOIN books b ON b.id=i.book_id
            WHERE i.user_id=? ORDER BY i.issue_date DESC""", userId);
    }
}

@RestController
@RequestMapping("/api/bookings")
class BookingController {
    private final JdbcTemplate db;
    BookingController(JdbcTemplate db) { this.db = db; }

    @PostMapping
    ResponseEntity<?> book(@RequestBody Map<String,Object> body) {
        int bookId = (int) body.get("bookId"), userId = (int) body.get("userId");
        db.update("INSERT INTO bookings(book_id,user_id,booked_on) VALUES(?,?,?)",
            bookId, userId, LocalDate.now());
        return ResponseEntity.ok(Map.of("message","Advance booking placed"));
    }

    @GetMapping
    List<Map<String,Object>> all() {
        return db.queryForList("""
            SELECT bk.*,b.title,u.username FROM bookings bk
            JOIN books b ON b.id=bk.book_id JOIN users u ON u.id=bk.user_id""");
    }
}

@RestController
@RequestMapping("/api/queries")
class QueryController {
    private final JdbcTemplate db;
    QueryController(JdbcTemplate db) { this.db = db; }

    @PostMapping
    ResponseEntity<?> submit(@RequestBody Map<String,Object> body) {
        db.update("INSERT INTO queries(name,email,message,submitted) VALUES(?,?,?,?)",
            body.get("name"), body.get("email"), body.get("message"), LocalDate.now());
        return ResponseEntity.ok(Map.of("message","Query submitted"));
    }

    @GetMapping
    List<Map<String,Object>> all() {
        return db.queryForList("SELECT * FROM queries ORDER BY submitted DESC");
    }
}

@RestController
@RequestMapping("/api/fines")
class FineController {
    private final JdbcTemplate db;
    FineController(JdbcTemplate db) { this.db = db; }

    @PostMapping("/pay/{issueId}")
    ResponseEntity<?> pay(@PathVariable int issueId) {
        db.update("UPDATE issues SET fine=0 WHERE id=?", issueId);
        return ResponseEntity.ok(Map.of("message","Fine cleared"));
    }
}
