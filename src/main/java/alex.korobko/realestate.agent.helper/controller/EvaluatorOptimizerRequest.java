package alex.korobko.realestate.agent.helper.controller;

public class EvaluatorOptimizerRequest {
    private String requirement;
    private Integer maxIterations;

    public EvaluatorOptimizerRequest() {
    }

    public EvaluatorOptimizerRequest(String requirement, Integer maxIterations) {
        this.requirement = requirement;
        this.maxIterations = maxIterations;
    }

    public String getRequirement() {
        return requirement;
    }

    public void setRequirement(String requirement) {
        this.requirement = requirement;
    }

    public Integer getMaxIterations() {
        return maxIterations;
    }

    public void setMaxIterations(Integer maxIterations) {
        this.maxIterations = maxIterations;
    }
}

