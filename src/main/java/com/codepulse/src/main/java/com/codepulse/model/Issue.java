
package com.codepulse.model;

public record Issue(
        String severity,
        String rule,
        int line,
        String message,
        String suggestion
) {
}
