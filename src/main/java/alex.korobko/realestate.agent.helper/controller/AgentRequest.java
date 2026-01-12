package alex.korobko.realestate.agent.helper.controller;

public class AgentRequest {
    private String prompt;

    public AgentRequest() {
    }

    public AgentRequest(String prompt) {
        this.prompt = prompt;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}

