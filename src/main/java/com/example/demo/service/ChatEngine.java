package com.example.demo.service;

import com.example.demo.dataobjects.ChatResponse;
import com.example.demo.dataobjects.Question;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatEngine {

    private final Map<Integer, Question> mainQuestions = new HashMap<>();
    private final Map<Integer, Question> additionalQuestions = new HashMap<>();

    public ChatEngine() {
        loadQuestions();
    }

    private void loadQuestions() {
        ObjectMapper mapper = new ObjectMapper();

        try (InputStream mainIs = getClass().getResourceAsStream("/questions.json");
             InputStream addIs = getClass().getResourceAsStream("/additionalquestions.json")) {

            List<Question> mainList = mapper.readValue(mainIs, new TypeReference<>() {});
            for (Question q : mainList) {
                mainQuestions.put(q.getId(), q);
            }

            List<Question> addList = mapper.readValue(addIs, new TypeReference<>() {});
            for (Question q : addList) {
                additionalQuestions.put(q.getId(), q);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load questions JSON.", e);
        }
    }

    public ChatResponse current(String userId) {
        return build(mainQuestions.get(1));
    }

    public ChatResponse next(
            String userId,
            int currentQuestionId,
            String answer,
            Map<Integer, String> userAnswers
    ) {
        userAnswers.put(currentQuestionId, answer);

        // --------------------------------------------------
        // CONFIRMATION STEP (Virtual Question ID = 900)
        // --------------------------------------------------
        if (currentQuestionId == 900) {
            if ("yes".equalsIgnoreCase(answer)) {
                Question firstAdd = additionalQuestions.values()
                        .stream()
                        .sorted(Comparator.comparingInt(Question::getId))
                        .findFirst()
                        .orElse(null);

                if (firstAdd != null) {
                    return build(firstAdd);
                }
            }

            return end("You chose not to proceed. The onboarding process has been stopped.");
        }

        // --------------------------------------------------
        // MAIN QUESTIONS FLOW
        // --------------------------------------------------
        if (mainQuestions.containsKey(currentQuestionId)) {
            Question current = mainQuestions.get(currentQuestionId);

            // After last main question
            if (current.getId() == 9) {
                boolean eligible = isEligibleForC4U(userAnswers);
                boolean eligibleForAdditional =
                        isEligibleForAdditionalQuestions(userAnswers);

                if (eligibleForAdditional) {
                    ChatResponse confirm = new ChatResponse();
                    confirm.setQuestionId(900);
                    confirm.setQuestion(
                            "Based on your responses, you are eligible for onboarding this application " +
                                    "via self-service in non-production.<br/><br/>" +
                                    "Please confirm you wish to proceed."
                    );
                    confirm.setType("choice");
                    confirm.setOptions(List.of("Yes", "No"));
                    confirm.setCompleted(false);
                    return confirm;
                } else if (eligible) {
                    return end("Based on your responses, you are eligibleForAdditionalQuestions for C4E.");
                }

                return end(
                        "Based on your responses, this application is not eligible for C4E. " +
                                "Please contact ET_Onboarding@test.com."
                );
            }

            if (current.getNext() != null) {
                return build(mainQuestions.get(current.getNext()));
            }

            return end("Conversation completed.");
        }

        // --------------------------------------------------
        // ADDITIONAL QUESTIONS FLOW
        // --------------------------------------------------
        if (additionalQuestions.containsKey(currentQuestionId)) {
            Question current = additionalQuestions.get(currentQuestionId);

            if (current.getId() == 101) {
                switch (answer.toLowerCase()) {
                    case "metadata file - please upload metadata file":
                        return build(additionalQuestions.get(102));
                    case "sp entity id and acs url":
                        String protocol = userAnswers.getOrDefault(7, "").toLowerCase();
                        if ("saml".equals(protocol)) {
                            return build(additionalQuestions.get(105));
                        } else {
                            return end("SP Entity ID/ACS URL only applies for SAML protocol.");
                        }
                    case "metadata url":
                        return build(additionalQuestions.get(107));
                }
            }


            if (current.getNext() != null) {
                return build(additionalQuestions.get(current.getNext()));
            }

            return end("Thank you! Additional details completed.");
        }

        return end("Conversation completed.");
    }

    // --------------------------------------------------
    // ELIGIBILITY RULES
    // --------------------------------------------------

    private boolean isEligibleForC4U(Map<Integer, String> answers) {
        String hosted = answers.getOrDefault(5, "").toLowerCase();
        String users = answers.getOrDefault(6, "").toLowerCase();
        String protocol = answers.getOrDefault(7, "").toLowerCase();
        String internet = answers.getOrDefault(8, "").toLowerCase();
        String special = answers.getOrDefault(9, "").toLowerCase();

        boolean hostedOk = hosted.equals("hosted by vendor");
        boolean usersOk = users.contains("employees") || users.contains("consultants");
        boolean protocolOk = protocol.equals("saml") || protocol.equals("oauth/oidc");

        boolean hostedOthers = hosted.equals("nyl aws cloud") ||
                hosted.equals("on prem (nyl datacenter)");
        boolean protocolOthers = protocol.equals("header-based integration") ||
                protocol.equals("oauth/oidc");
        boolean notInternet = internet.equals("no");
        boolean notSpecial = special.equals("no");

        return (hostedOk && usersOk && protocolOk) ||
                (hostedOthers && protocolOthers && usersOk && notInternet && notSpecial);
    }

    private boolean isEligibleForAdditionalQuestions(Map<Integer, String> answers) {
        String hosted = answers.getOrDefault(5, "").toLowerCase();
        String users = answers.getOrDefault(6, "").toLowerCase();
        String protocol = answers.getOrDefault(7, "").toLowerCase();

        return hosted.equals("hosted by vendor")
                && (users.contains("employees") || users.contains("consultants"))
                && protocol.equals("saml");
    }

    // --------------------------------------------------
    // RESPONSE BUILDERS
    // --------------------------------------------------

    private ChatResponse build(Question q) {
        if (q == null) return end("Conversation completed.");

        ChatResponse res = new ChatResponse();
        res.setQuestionId(q.getId());
        res.setQuestion(q.getText());
        res.setType(q.getType());
        res.setOptions(q.getOptions());
        res.setNext(q.getNext());
        res.setCompleted(false);
        return res;
    }

    private ChatResponse end(String msg) {
        ChatResponse res = new ChatResponse();
        res.setQuestionId(0);
        res.setQuestion(msg);
        res.setType("end");
        res.setCompleted(true);
        return res;
    }
}
