
package com.exam;

import java.util.*;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ExamController {

    private final List<Question> questions =
        new ArrayList<>();

    public ExamController() {

        questions.add(new Question(1,
            "Which language is used for Android development?",
            new String[]{"Java", "HTML", "CSS", "SQL"}, 0));

        questions.add(new Question(2,
            "Which company developed Java?",
            new String[]{"Microsoft", "Sun Microsystems",
                         "Google", "IBM"}, 1));

        questions.add(new Question(3,
            "Which keyword creates an object in Java?",
            new String[]{"class", "static", "new", "void"}, 2));

        questions.add(new Question(4,
            "Which method is the entry point in Java?",
            new String[]{"start()", "main()",
                         "run()", "execute()"}, 1));

        questions.add(new Question(5,
            "Which is not a Java primitive type?",
            new String[]{"int", "float", "String", "char"}, 2));
    }

    @GetMapping("/")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String authenticate(
        @RequestParam String username,
        @RequestParam String password,
        HttpSession session,
        Model model) {

        if (username.equals("student") &&
            password.equals("1234")) {

            session.setAttribute("username", username);
            return "redirect:/home";
        }

        model.addAttribute("error",
            "Invalid username or password");

        return "login";
    }

    @GetMapping("/home")
    public String home(HttpSession session) {

        if (session.getAttribute("username") == null) {
            return "redirect:/";
        }

        return "home";
    }

    @GetMapping("/exam")
    public String exam(HttpSession session, Model model) {

        if (session.getAttribute("username") == null) {
            return "redirect:/";
        }

        List<Map<String, Object>> safeQuestions =
            new ArrayList<>();

        for (Question q : questions) {
            Map<String, Object> item = new HashMap<>();

            item.put("id", q.getId());
            item.put("question", q.getQuestion());
            item.put("options", q.getOptions());

            safeQuestions.add(item);
        }

        session.setAttribute("examStart",
            System.currentTimeMillis());

        model.addAttribute("questions", safeQuestions);

        return "exam";
    }

    @PostMapping("/submit")
    public String submit(
        @RequestParam Map<String, String> answers,
        HttpSession session,
        Model model) {

        if (session.getAttribute("username") == null) {
            return "redirect:/";
        }

        Long start = (Long) session.getAttribute("examStart");

        if (start == null) {
            return "redirect:/home";
        }

        long elapsed =
            System.currentTimeMillis() - start;

        // Examination duration: 15 minutes
        if (elapsed > 15 * 60 * 1000) {
            session.removeAttribute("examStart");
            model.addAttribute("score", 0);
            model.addAttribute("total", questions.size());
            model.addAttribute("message", "Time expired");
            return "result";
        }

        int score = 0;

        for (Question q : questions) {

            String selected =
                answers.get("q" + q.getId());

            if (selected != null) {
                try {
                    int selectedAnswer =
                        Integer.parseInt(selected);

                    if (selectedAnswer == q.getAnswer()) {
                        score++;
                    }
                } catch (NumberFormatException ignored) {
                    // Invalid answer is not counted.
                }
            }
        }

        session.removeAttribute("examStart");

        model.addAttribute("score", score);
        model.addAttribute("total", questions.size());
        model.addAttribute("message", "Exam completed");

        return "result";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
