package com.example.bookingsapi.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;

/** Reads path, query and body values and collects every problem before failing, as the original did. */
public class Input {
    private static final Pattern INTEGER = Pattern.compile("[+-]?\\d+(\\.0*)?");
    private final List<Map<String, Object>> errors = new ArrayList<>();
    private JsonNode body;

    public Input body(JsonNode node) {
        if (node == null) {
            fail("missing", "Field required", "body");
        } else if (!node.isObject()) {
            fail("model_attributes_type", "Input should be a valid dictionary or object to extract fields from", "body");
        } else {
            body = node;
        }
        return this;
    }

    public void check() {
        if (!errors.isEmpty()) {
            throw new InvalidInput(errors);
        }
    }

    public boolean has(String name) {
        return body != null && body.has(name);
    }

    public Integer pathId(String name, String raw) {
        return integer(raw, null, null, "path", name);
    }

    public Integer query(String name, String raw, Integer fallback, Integer min, Integer max) {
        return raw == null ? fallback : integer(raw, min, max, "query", name);
    }

    public Integer integer(String name, Integer fallback, Integer min, Integer max) {
        JsonNode value = field(name, fallback == null);
        if (value == null) {
            return fallback;
        }
        if (value.isNumber() && value.decimalValue().stripTrailingZeros().scale() > 0) {
            fail("int_from_float", "Input should be a valid integer, got a number with a fractional part", "body", name);
            return null;
        }
        if (!value.isNumber() && !value.isString()) {
            fail("int_type", "Input should be a valid integer", "body", name);
            return null;
        }
        return integer(value.isNumber() ? value.decimalValue().toPlainString() : value.stringValue(), min, max, "body", name);
    }

    public String text(String name, boolean required, int min, int max, Pattern pattern) {
        JsonNode value = field(name, required);
        if (value == null || (value.isNull() && !required)) {
            return null;
        }
        if (!value.isString()) {
            fail("string_type", "Input should be a valid string", "body", name);
            return null;
        }
        String text = value.stringValue();
        int length = text.codePointCount(0, text.length());
        if (length < min) {
            fail("string_too_short", "String should have at least " + min + " character" + (min == 1 ? "" : "s"), "body", name);
        } else if (length > max) {
            fail("string_too_long", "String should have at most " + max + " characters", "body", name);
        } else if (pattern != null && !pattern.matcher(text).find()) {
            fail("string_pattern_mismatch", "String should match pattern '" + pattern + "'", "body", name);
        }
        return text;
    }

    /** A positive amount with up to 10 digits, 2 of them after the point. */
    public BigDecimal money(String name, boolean required) {
        JsonNode value = field(name, required);
        if (value == null || (value.isNull() && !required)) {
            return null;
        }
        BigDecimal amount;
        try {
            if (!value.isNumber() && !value.isString()) {
                throw new NumberFormatException();
            }
            amount = new BigDecimal(value.isNumber() ? value.asString() : value.stringValue().strip());
        } catch (NumberFormatException e) {
            fail("decimal_parsing", "Input should be a valid decimal", "body", name);
            return null;
        }
        if (amount.signum() <= 0) {
            fail("greater_than", "Input should be greater than 0", "body", name);
        } else if (amount.stripTrailingZeros().scale() > 2) {
            fail("decimal_max_places", "Decimal input should have no more than 2 decimal places", "body", name);
        } else if (amount.precision() - amount.scale() > 8) {
            fail("decimal_whole_digits", "Decimal input should have no more than 8 digits before the decimal point", "body", name);
        }
        return amount;
    }

    public LocalDate date(String name) {
        JsonNode value = field(name, true);
        if (value == null) {
            return null;
        }
        try {
            if (value.isString()) {
                return LocalDate.parse(value.stringValue());
            }
        } catch (DateTimeParseException e) {
            // reported below
        }
        fail("date_from_datetime_parsing", "Input should be a valid date or datetime", "body", name);
        return null;
    }

    public <E extends Enum<E>> E choice(String name, String raw, Class<E> type) {
        if (raw == null) {
            return null;
        }
        for (E value : type.getEnumConstants()) {
            if (value.name().equals(raw)) {
                return value;
            }
        }
        fail("enum", "Input should be a valid choice", "query", name);
        return null;
    }

    private JsonNode field(String name, boolean required) {
        if (body == null) {
            return null;
        }
        JsonNode value = body.get(name);
        if (value == null && required) {
            fail("missing", "Field required", "body", name);
        }
        return value;
    }

    private Integer integer(String raw, Integer min, Integer max, Object... place) {
        String text = raw.strip();
        if (!INTEGER.matcher(text).matches()) {
            fail("int_parsing", "Input should be a valid integer, unable to parse string as an integer", place);
            return null;
        }
        BigDecimal value = new BigDecimal(text);
        if (min != null && value.compareTo(BigDecimal.valueOf(min)) < 0) {
            fail("greater_than_equal", "Input should be greater than or equal to " + min, place);
        } else if (max != null && value.compareTo(BigDecimal.valueOf(max)) > 0) {
            fail("less_than_equal", "Input should be less than or equal to " + max, place);
        }
        // no row can have an id this large, so -1 finds nothing, as in the original
        return value.abs().compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0 ? -1 : value.intValue();
    }

    private void fail(String type, String message, Object... place) {
        errors.add(Map.of("type", type, "loc", List.of(place), "msg", message));
    }
}
