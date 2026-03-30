package com.codebuddy.rules.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class RuleProfile {
    private String id;
    private String name;
    private String clientId;
    private List<RuleDataRecord> rules = new ArrayList<>();
}
