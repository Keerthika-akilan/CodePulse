
package com.codepulse.service;

import com.codepulse.model.AnalysisReport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CodeAnalysisServiceTest {

    private final CodeAnalysisService service =
            new CodeAnalysisService();

    @Test
    void shouldDetectSystemOutStatement() {

        String source = """
                public class Demo {
                    public void display() {
                        System.out.println("Hello");
                    }
                }
                """;

        AnalysisReport report = service.analyze("Demo.java", source);

        assertTrue(report.issueCount() > 0);
        assertTrue(report.issues().stream()
                .anyMatch(issue -> issue.rule().equals("SYSTEM_OUT")));
    }

    @Test
    void shouldCountClassesAndMethods() {

        String source = """
                public class Demo {
                    public void first() {
                    }

                    public void second() {
                    }
                }
                """;

        AnalysisReport report = service.analyze("Demo.java", source);

        assertEquals(1, report.classCount());
        assertEquals(2, report.methodCount());
    }

    @Test
    void qualityScoreShouldNotBeNegative() {

        String source = """
                public class Demo {
                    public void display() {
                        System.out.println("Hello");
                    }
                }
                """;

        AnalysisReport report = service.analyze("Demo.java", source);

        assertTrue(report.qualityScore() >= 0);
    }
}
