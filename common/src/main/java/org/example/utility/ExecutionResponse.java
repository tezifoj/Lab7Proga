package org.example.utility;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ExecutionResponse {
    private boolean exitCode;
    private String massage;

    @JsonCreator
    public ExecutionResponse(
            @JsonProperty("exitCode") boolean code,
            @JsonProperty("massage") String s) {
        this.exitCode = code;
        this.massage = s;
    }

    public boolean getExitCode() { return exitCode; }
    public String getMassage() { return massage; }
    public String toString() { return String.valueOf(exitCode) + ";" + massage; }
}