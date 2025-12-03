package org.example.backend;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SolveResponse {
    private int[][] solution;
    private boolean solvable;
    private String message;
    private List<String> arcConsistencySteps;
    private DomainInfo[][] domains;
}