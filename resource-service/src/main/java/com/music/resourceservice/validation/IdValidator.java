package com.music.resourceservice.validation;

import com.music.resourceservice.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class IdValidator {

    private static final int MAX_CSV_LENGTH = 200;

    private static final String INVALID_SINGLE_ID_MESSAGE =
            "Invalid value '%s' for ID. Must be a positive integer";

    private static final String INVALID_CSV_ID_MESSAGE =
            "Invalid ID format: '%s'. Only positive integers are allowed";

    public Long validateId(String id) {
        return parsePositiveId(id, INVALID_SINGLE_ID_MESSAGE);
    }

    public List<Long> validateIds(String ids) {

        if (ids == null || ids.isBlank()) {
            throw new InvalidRequestException(
                    "IDs must not be empty"
            );
        }

        if (ids.length() > MAX_CSV_LENGTH) {
            throw new InvalidRequestException(
                    "CSV string is too long: received %d characters, maximum allowed is %d"
                            .formatted(ids.length(), MAX_CSV_LENGTH)
            );
        }

        Set<Long> validatedIds = new LinkedHashSet<>();

        for (String id : ids.split(",", -1)) {
            validatedIds.add(
                    parsePositiveId(id, INVALID_CSV_ID_MESSAGE)
            );
        }

        return List.copyOf(validatedIds);
    }

    private Long parsePositiveId(
            String id,
            String messageTemplate) {

        String errorMessage = messageTemplate.formatted(id);

        if (id == null || !id.matches("[0-9]+")) {
            throw new InvalidRequestException(errorMessage);
        }

        try {
            long parsedId = Long.parseLong(id);

            if (parsedId <= 0) {
                throw new InvalidRequestException(errorMessage);
            }

            return parsedId;

        } catch (NumberFormatException exception) {
            throw new InvalidRequestException(errorMessage);
        }
    }
}