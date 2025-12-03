package org.example.backend;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ArcConsistencyResponse {
    private DomainInfo[][] domains;
    private List<String> steps;
    private boolean consistent;
}