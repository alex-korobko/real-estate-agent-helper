package alex.korobko.realestate.agent.helper.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

@Service
public class OllamaAgentService {
    private final ChatClient codeGeneratorClient;
    private final ChatClient codeEvaluatorClient;
    private final ChatMemory generatorMemory;
    private final ChatMemory evaluatorMemory;

    public OllamaAgentService(OllamaChatModel chatModel) {
        // Create separate memories for generator and evaluator
        this.generatorMemory = MessageWindowChatMemory.builder()
                .maxMessages(20)
                .build();
        
        this.evaluatorMemory = MessageWindowChatMemory.builder()
                .maxMessages(20)
                .build();
        
        // Create advisors for each agent
        MessageChatMemoryAdvisor generatorAdvisor = MessageChatMemoryAdvisor.builder(generatorMemory)
                .build();
        
        MessageChatMemoryAdvisor evaluatorAdvisor = MessageChatMemoryAdvisor.builder(evaluatorMemory)
                .build();
        
        // Build code generator client with system prompt for code generation
        this.codeGeneratorClient = ChatClient.builder(chatModel)
                .defaultSystem("You are an expert code generator. Your role is to generate high-quality, " +
                        "well-structured code based on requirements. Focus on best practices, clean code principles, " +
                        "and proper error handling. Always provide complete, working code solutions.")
                .defaultAdvisors(generatorAdvisor)
                .build();
        
        // Build code evaluator client with system prompt for code validation
        this.codeEvaluatorClient = ChatClient.builder(chatModel)
                .defaultSystem("You are an expert code reviewer and validator. Your role is to evaluate code quality, " +
                        "identify bugs, security issues, performance problems, and suggest improvements. " +
                        "Provide specific, actionable feedback. If the code is acceptable, respond with 'APPROVED'. " +
                        "Otherwise, provide detailed feedback on what needs to be fixed.")
                .defaultAdvisors(evaluatorAdvisor)
                .build();
    }

    public String askAgent(String prompt) {
        return codeGeneratorClient.prompt(prompt).call().content();
    }

    /**
     * Implements the evaluator-optimizer pattern:
     * 1. Generator creates code
     * 2. Evaluator reviews it
     * 3. If not approved, generator improves based on feedback
     * 4. Repeat until approved or max iterations reached
     */
    public EvaluatorOptimizerResult evaluateAndOptimize(String requirement, int maxIterations) {
        String currentCode = null;
        String feedback = null;
        
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            // Step 1: Generate or improve code
            String generationPrompt;
            if (iteration == 1) {
                generationPrompt = String.format(
                    "Generate code based on the following requirement:\n\n%s",
                    requirement
                );
            } else {
                generationPrompt = String.format(
                    "Improve the following code based on the feedback:\n\n" +
                    "Original Requirement: %s\n\n" +
                    "Current Code:\n%s\n\n" +
                    "Feedback:\n%s\n\n" +
                    "Please provide an improved version addressing all the feedback.",
                    requirement, currentCode, feedback
                );
            }
            
            currentCode = codeGeneratorClient.prompt(generationPrompt).call().content();
            
            // Step 2: Evaluate the code
            String evaluationPrompt = String.format(
                "Evaluate the following code:\n\n%s\n\n" +
                "Check for: correctness, security, performance, maintainability, and adherence to best practices.",
                currentCode
            );
            
            feedback = codeEvaluatorClient.prompt(evaluationPrompt).call().content();
            
            // Step 3: Check if approved
            if (feedback.toUpperCase().contains("APPROVED") || 
                feedback.toUpperCase().contains("ACCEPTABLE") ||
                feedback.toUpperCase().contains("GOOD")) {
                return new EvaluatorOptimizerResult(currentCode, feedback, iteration, true);
            }
        }
        
        // Max iterations reached
        return new EvaluatorOptimizerResult(currentCode, feedback, maxIterations, false);
    }

    /**
     * Result class for evaluator-optimizer pattern
     */
    public static class EvaluatorOptimizerResult {
        private final String finalCode;
        private final String finalFeedback;
        private final int iterations;
        private final boolean approved;

        public EvaluatorOptimizerResult(String finalCode, String finalFeedback, int iterations, boolean approved) {
            this.finalCode = finalCode;
            this.finalFeedback = finalFeedback;
            this.iterations = iterations;
            this.approved = approved;
        }

        public String getFinalCode() {
            return finalCode;
        }

        public String getFinalFeedback() {
            return finalFeedback;
        }

        public int getIterations() {
            return iterations;
        }

        public boolean isApproved() {
            return approved;
        }
    }
}

