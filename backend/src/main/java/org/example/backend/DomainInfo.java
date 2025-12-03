package org.example.backend;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
public class DomainInfo {
    private int row;
    private int col;
    private Set<Integer> domain;
}
