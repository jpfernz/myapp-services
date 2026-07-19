package com.workbox.myapp.employee.web;

import java.time.LocalDate;
import org.springframework.boot.jackson.JacksonComponent;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/**
 * The UI sends hireDate either as "yyyy-MM-dd" or as a full ISO timestamp
 * ("2025-11-01T20:31:57.371Z"), which the default LocalDate parsing rejects.
 */
@JacksonComponent
public class LenientLocalDateDeserializer extends ValueDeserializer<LocalDate> {

    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext context) {
        String value = parser.getValueAsString();
        if (value == null || value.isBlank()) {
            return null;
        }
        String datePart = value.length() > 10 ? value.substring(0, 10) : value;
        return LocalDate.parse(datePart);
    }

    @Override
    public Class<?> handledType() {
        return LocalDate.class;
    }
}
