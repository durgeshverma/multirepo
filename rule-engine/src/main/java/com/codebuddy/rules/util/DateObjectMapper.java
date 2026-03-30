package com.codebuddy.rules.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.Getter;

@Getter
public class DateObjectMapper {
    private ObjectMapper mapper = new ObjectMapper();
    public DateObjectMapper() {
        this.mapper.registerModule(new JavaTimeModule());
    }
}
