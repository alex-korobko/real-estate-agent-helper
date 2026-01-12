package alex.korobko.realestate.agent.helper.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import alex.korobko.realestate.agent.helper.service.OllamaAgentService;
import alex.korobko.realestate.agent.helper.service.OllamaAgentService.EvaluatorOptimizerResult;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final OllamaAgentService service;

    public AgentController(OllamaAgentService service) {
        this.service = service;
    }

    @PostMapping("/ask")
    public String askAgent(@RequestBody AgentRequest request) {
        return service.askAgent(request.getPrompt());
    }

    @PostMapping("/evaluate-optimize")
    public EvaluatorOptimizerResult evaluateAndOptimize(@RequestBody EvaluatorOptimizerRequest request) {
        int maxIterations = request.getMaxIterations() != null ? request.getMaxIterations() : 5;
        return service.evaluateAndOptimize(request.getRequirement(), maxIterations);
    }
}

