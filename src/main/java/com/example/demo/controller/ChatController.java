package com.example.demo.controller;

import com.example.demo.dataobjects.ChatResponse;
import com.example.demo.service.ChatEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ChatController handles REST endpoints for the onboarding chatbot.
 * <p>
 * It provides endpoints to:
 * <ul>
 *     <li>Get the initial chatbot question.</li>
 *     <li>Submit user answers and receive the next chatbot question.</li>
 *     <li>Reset the conversation for a specific user.</li>
 * </ul>
 * <p>
 * This controller uses an in-memory map to store user answers temporarily.
 * Each user is identified by a unique userId, and their answers are tracked
 * by questionId.
 * </p>
 *
 * @author Vandana
 */
@RestController
@RequestMapping("/chat")
@CrossOrigin
public class ChatController {

    @Autowired
    private ChatEngine engine;

    /**
     * In-memory store for user answers.
     * <p>
     * Key: userId (String)
     * Value: Map of questionId -> answer (String)
     * </p>
     */
    private final Map<String, Map<Integer, String>> userAnswers = new HashMap<>();

    /**
     * Retrieves or initializes the answers map for a given user.
     *
     * @param userId The ID of the user.
     * @return A map of questionId -> answer for the given user.
     */
    private Map<Integer, String> getUserAnswers(String userId) {
        return userAnswers.computeIfAbsent(userId, k -> new HashMap<>());
    }

    /**
     * GET endpoint to load the first question for the chatbot.
     * <p>
     * Resets the user's previous conversation and returns the initial question.
     * </p>
     *
     * @param userId Optional user ID (default: "user123").
     * @return ChatResponse containing the first question.
     */
    @GetMapping("/current")
    public ChatResponse current(@RequestParam(defaultValue = "user123") String userId) {
        userAnswers.remove(userId); // reset for fresh conversation
        return engine.current(userId);
    }

    /**
     * POST endpoint to submit an answer for a question and receive the next question.
     * <p>
     * Supports single text answers or multi-choice answers as a List.
     * Converts all answers to a string before passing them to the ChatEngine.
     * </p>
     *
     * @param userId Optional user ID (default: "user123").
     * @param req    Request body containing:
     *               <ul>
     *                   <li>questionId (Integer)</li>
     *                   <li>answer (String or List)</li>
     *               </ul>
     * @return ChatResponse containing the next question or end message.
     */
    @PostMapping
    public ChatResponse answer(
            @RequestParam(defaultValue = "user123") String userId,
            @RequestBody Map<String, Object> req) {

        Integer questionId = (Integer) req.get("questionId");
        Object ans = req.get("answer");

        // Convert answer to String (handles multi-choice arrays)
        String answerStr;
        if (ans instanceof List<?> list) {
            answerStr = String.join(", ", list.stream().map(Object::toString).toList());
        } else {
            answerStr = ans == null ? "" : ans.toString();
        }

        // Pass user answers map to engine
        Map<Integer, String> answersMap = getUserAnswers(userId);
        return engine.next(userId, questionId, answerStr, answersMap);
    }

    /**
     * POST endpoint to reset the conversation for a user.
     * <p>
     * Clears all stored answers for the specified userId.
     * </p>
     *
     * @param userId Optional user ID (default: "user123").
     */
    @PostMapping("/reset")
    public void reset(@RequestParam(defaultValue = "user123") String userId) {
        userAnswers.remove(userId);
    }
}
