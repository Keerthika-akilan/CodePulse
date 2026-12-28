
package com.codepulse.service;

import com.codepulse.model.AnalysisReport;
import com.codepulse.model.Issue;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.CatchClause;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CodeAnalysisService {

    public AnalysisReport analyze(String fileName, String source) {

        List<Issue> issues = new ArrayList<>();
        String[] lines = source.split("\\R", -1);

        int linesOfCode = 0;
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                linesOfCode++;
            }
        }

        // Check for common code issues
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];

            if (line.contains("System.out.print")) {
                issues.add(new Issue(
                        "LOW", "SYSTEM_OUT", i + 1,
                        "System.out statement found.",
                        "Consider using a logging framework."
                ));
            }

            if (line.contains("TODO") || line.contains("FIXME")) {
                issues.add(new Issue(
                        "LOW", "TODO_COMMENT", i + 1,
                        "TODO or FIXME comment found.",
                        "Review and complete the pending task."
                ));
            }
        }

        // Detect repeated lines
        Map<String, Integer> seenLines = new HashMap<>();

        for (int i = 0; i < lines.length; i++) {
            String trimmed = lines[i].trim();

            if (trimmed.length() >= 12
                    && !trimmed.startsWith("//")
                    && !trimmed.startsWith("*")) {

                if (seenLines.containsKey(trimmed)) {
                    issues.add(new Issue(
                            "LOW", "DUPLICATE_LINE", i + 1,
                            "Repeated code line detected.",
                            "Consider reusing the code instead of repeating it."
                    ));
                } else {
                    seenLines.put(trimmed, i + 1);
                }
            }
        }

        int classCount = 0;
        int methodCount = 0;

        // Parse Java source code
        JavaParser parser = new JavaParser();
        ParseResult<CompilationUnit> result = parser.parse(source);

        if (result.getResult().isPresent()) {

            CompilationUnit unit = result.getResult().get();

            classCount = unit.findAll(
                    com.github.javaparser.ast.body.ClassOrInterfaceDeclaration.class
            ).size();

            List<MethodDeclaration> methods =
                    unit.findAll(MethodDeclaration.class);

            methodCount = methods.size();

            // Detect long methods
            for (MethodDeclaration method : methods) {
                if (method.getRange().isPresent()) {
                    int start = method.getRange().get().begin.line;
                    int end = method.getRange().get().end.line;

                    if (end - start + 1 > 40) {
                        issues.add(new Issue(
                                "MEDIUM", "LONG_METHOD", start,
                                "Method contains more than 40 lines.",
                                "Consider breaking it into smaller methods."
                        ));
                    }
                }
            }

            // Detect empty catch blocks
            for (CatchClause catchClause :
                    unit.findAll(CatchClause.class)) {

                if (catchClause.getBody().getStatements().isEmpty()) {
                    int line = catchClause.getBegin()
                            .map(position -> position.line)
                            .orElse(1);

                    issues.add(new Issue(
                            "HIGH", "EMPTY_CATCH", line,
                            "Empty catch block detected.",
                            "Handle the exception or log the error."
                    ));
                }
            }

        } else {
            issues.add(new Issue(
                    "HIGH", "SYNTAX_WARNING", 1,
                    "Java source could not be fully parsed.",
                    "Check the Java syntax and try again."
            ));
        }

        // Calculate quality score
        int qualityScore = 100;

        for (Issue issue : issues) {
            switch (issue.severity()) {
                case "HIGH" -> qualityScore -= 15;
                case "MEDIUM" -> qualityScore -= 8;
                default -> qualityScore -= 3;
            }
        }

        qualityScore = Math.max(0, qualityScore);

        return new AnalysisReport(
                fileName,
                linesOfCode,
                classCount,
                methodCount,
                issues.size(),
                qualityScore,
                issues,
                "Static analysis only. The uploaded code is not executed."
        );
    }
}
