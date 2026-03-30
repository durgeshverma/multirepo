package com.codebuddy.rules.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;


@Data
@NoArgsConstructor
public class RuleDataRecord {
    @NotNull
    private String id;
    @NotNull
    private String ruleId;
    private RuleStatus status = RuleStatus.ACTIVE;
    @NotNull
    private String title;
    private String description;
    private int version = 1;
    private List<RuleDataCell> conditions;
    private RuleAction action;
    private int auditCounter = 1;
    private String createdUser;
    private Date createdTime;
    private String lastModifiedUser;
    private Date lastModifiedTime;
    private String clientId;
}
