package com.bugbounty.app.controller;

import com.bugbounty.app.model.FeedbackEntity;
import com.bugbounty.app.model.UserEntity;
import com.bugbounty.app.repository.FeedbackRepository;
import com.bugbounty.app.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.*;
import java.util.Base64;
import java.util.List;

@Controller
@RequestMapping("/vuln")
public class VulnerableController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // ==========================================
    // 1. Broken Access Control (Admin)
    // ==========================================
    @GetMapping("/admin")
    public String adminPage(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "vuln/admin";
    }

    @PostMapping("/admin/delete")
    public String adminDeleteUser(@RequestParam Long id) {
        // VULNERABLE: No authorization check! Any user can delete another user.
        userRepository.deleteById(id);
        return "redirect:/vuln/admin?deleted=true";
    }

    // ==========================================
    // 2. CSRF (Cross-Site Request Forgery)
    // ==========================================
    @GetMapping("/csrf")
    public String csrfPage() {
        return "vuln/csrf";
    }

    @PostMapping("/csrf/change-email")
    public String csrfChangeEmail(@RequestParam String email, Model model) {
        // VULNERABLE: No CSRF token check.
        // In a real attack, we would get the logged-in user. For this demo, we'll
        // simulating updating 'user1'
        // or finding the user by some context. Let's assume we update 'user1' for the
        // demo if no principle.
        // BUT ideally, we should use the logged-in user.
        // For simplicity in this vulnerable app without complex session management for
        // the attacker:
        // We will update the user with ID 5 (user1) to show the effect.

        UserEntity user = userRepository.findById(5L).orElse(null);
        if (user != null) {
            user.setEmail(email);
            userRepository.save(user);
            model.addAttribute("msg", "Successfully changed email for " + user.getUsername() + " to " + email);
        } else {
            model.addAttribute("error", "User not found (Demo purposes: checking ID 5)");
        }
        return "vuln/csrf";
    }

    // ==========================================
    // 3. SQL Injection
    // ==========================================
    @GetMapping("/sqli")
    public String sqliPage(Model model) {
        return "vuln/sqli";
    }

    @PostMapping("/sqli")
    public String sqliSearch(@RequestParam String username, Model model) {
        // VULNERABLE: Direct concatenation
        String sql = "SELECT * FROM users WHERE username = '" + username + "'";
        try {
            List<UserEntity> users = entityManager.createNativeQuery(sql, UserEntity.class).getResultList();
            model.addAttribute("users", users);
            model.addAttribute("query", sql);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "vuln/sqli";
    }

    // ==========================================
    // 4. Stored XSS
    // ==========================================
    @GetMapping("/xss")
    public String xssPage(Model model) {
        model.addAttribute("feedbackList", feedbackRepository.findAll());
        return "vuln/xss";
    }

    @PostMapping("/xss")
    public String xssSubmit(@RequestParam String content, @RequestParam(defaultValue = "Anonymous") String author) {
        // VULNERABLE: Saving unsanitized content
        feedbackRepository.save(new FeedbackEntity(author, content));
        return "redirect:/vuln/xss";
    }

    // ==========================================
    // 5. Insecure Direct Object Reference (IDOR)
    // ==========================================
    @GetMapping("/idor")
    public String idorPage(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "vuln/idor";
    }

    @GetMapping("/idor/profile")
    public String idorProfile(@RequestParam Long id, Model model) {
        // VULNERABLE: No check if the logged-in user owns this ID
        UserEntity user = userRepository.findById(id).orElse(null);
        model.addAttribute("userProfile", user);
        return "vuln/idor";
    }

    // ==========================================
    // 6. Sensitive Data Exposure
    // ==========================================
    @GetMapping("/leaked-users")
    @ResponseBody
    public List<UserEntity> leakUsers() {
        // VULNERABLE: Returning Entity with password field
        return userRepository.findAll();
    }

    // ==========================================
    // 7. OS Command Injection
    // ==========================================
    @GetMapping("/command")
    public String commandPage() {
        return "vuln/command";
    }

    @PostMapping("/command")
    public String executeCommand(@RequestParam String ip, Model model) {
        StringBuilder output = new StringBuilder();
        try {
            // VULNERABLE: Direct execution
            String cmd = "ping -n 1 " + ip;
            if (System.getProperty("os.name").toLowerCase().contains("nix") ||
                    System.getProperty("os.name").toLowerCase().contains("nux")) {
                cmd = "ping -c 1 " + ip;
            }

            Process p = Runtime.getRuntime().exec(cmd);
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        } catch (Exception e) {
            output.append("Error: ").append(e.getMessage());
        }
        model.addAttribute("output", output.toString());
        return "vuln/command";
    }

    // ==========================================
    // 8. Path Traversal
    // ==========================================
    @GetMapping("/path-traversal")
    public String pathTraversalPage() {
        return "vuln/path-traversal";
    }

    @GetMapping("/path-traversal/view")
    public void pathTraversalView(@RequestParam String filename, HttpServletResponse response) {
        // VULNERABLE: No validation on filename
        File file = new File("src/main/resources/static/files/" + filename);

        // Demo purpose: allow reading root files if configured correctly
        // Ideally we should serve it.
        try {
            if (!file.exists()) {
                // Try relative to project root for demo
                file = new File(filename);
            }

            if (!file.exists()) {
                response.sendError(404, "File not found: " + file.getAbsolutePath());
                return;
            }

            try (InputStream is = new FileInputStream(file);
                    OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // 9. Insecure Deserialization
    // ==========================================
    @GetMapping("/deserialize")
    public String deserializePage() {
        return "vuln/deserialize";
    }

    @PostMapping("/deserialize")
    public String deserializeObj(@RequestParam("file") String base64Data, Model model) {
        try {
            byte[] data = Base64.getDecoder().decode(base64Data);
            ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data));
            Object obj = ois.readObject();
            model.addAttribute("msg", "Deserialized object: " + obj.toString());
        } catch (Exception e) {
            model.addAttribute("error", "Deserialization failed: " + e.getMessage());
        }
        return "vuln/deserialize";
    }

    // ==========================================
    // 10. Improper Input Validation (Logic Flaw)
    // ==========================================
    @GetMapping("/validation")
    public String validationPage(Model model) {
        // Show user1's balance for demo
        UserEntity user = userRepository.findById(5L).orElse(new UserEntity());
        model.addAttribute("balance", user.getBalance());
        return "vuln/validation";
    }

    @PostMapping("/validation/transfer")
    public String validationTransfer(@RequestParam Double amount, Model model) {
        // VULNERABLE: No check for negative amount!
        // We will "transfer" (deduct) from user1
        UserEntity user = userRepository.findById(5L).orElse(null);
        if (user != null) {
            user.setBalance(user.getBalance() - amount);
            userRepository.save(user);
            model.addAttribute("msg", "Transferred " + amount + ". New Balance: " + user.getBalance());
            model.addAttribute("balance", user.getBalance());
        }
        return "vuln/validation";
    }

    // ==========================================
    // 11. Open Redirect
    // ==========================================
    @GetMapping("/redirect")
    public void redirect(@RequestParam String url, HttpServletResponse response) throws IOException {
        // VULNERABLE: Unvalidated redirect
        response.sendRedirect(url);
    }

    // ==========================================
    // 12. Header Manipulation
    // ==========================================
    @GetMapping("/header")
    public String headerPage() {
        return "vuln/header";
    }

    @PostMapping("/header")
    public String headerManip(@RequestParam String customValue, HttpServletResponse response, Model model) {
        // VULNERABLE: Adding user input to header
        response.addHeader("X-Custom-Header", customValue);
        model.addAttribute("msg", "Header set with value: " + customValue);
        return "vuln/header";
    }
}
