
package com.codepulse.model;

import java.util.List;

public record AnalysisReport(
        String fileName,
        int linesOfCode,
        int classCount,
        int methodCount,
        int issueCount,
        int qualityScore,
        List<Issue> issues,
        String note
) {
}
