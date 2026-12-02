package dev.prosoft.checks;

import dev.prosoft.boundaries.BoundaryModel;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.Violations;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoundaryMatrixTest {

    private static final String ROOT_PACKAGE = "dev.prosoft.boundaries.";
    private static final List<String> TARGETS = List.of(
            "catalog.stock.StockReader", "catalog.admin.StockAdmin",
            "catalog.CatalogStatus", "catalog.internal.StockRepository");

    @Test
    void reportsTheExactAccessMatrix() throws IOException, ClassNotFoundException {
        var modules = ApplicationModules.of(BoundaryModel.class);
        var messages = modules.detectViolations().getMessages();

        var lines = new ArrayList<String>();
        lines.add("policy | stock | admin | base | internal");
        var denied = appendRow(lines, messages, "checkoutstock", "catalog :: stock")
                + appendRow(lines, messages, "checkoutnamed", "catalog :: *")
                + appendRow(lines, messages, "checkoutpublic", "catalog :: **");

        assertEquals(messages.size(), denied, () -> "Unaccounted violations: " + messages);
        Files.write(Path.of("target/access-matrix.txt"), lines);
        Files.writeString(Path.of("target/violations.txt"), String.join("\n\n", messages) + "\n");
        assertEquals(Files.readAllLines(Path.of("expected.txt")), lines,
                "Observed access matrix differs from expected.txt");
    }

    @Test
    void verificationRejectsTheFixture() {
        var modules = ApplicationModules.of(BoundaryModel.class);
        var failure = assertThrows(Violations.class, modules::verify);
        assertEquals(modules.detectViolations().getMessages().stream().sorted().toList(),
                failure.getMessages().stream().sorted().toList());
    }

    private static int appendRow(List<String> lines, List<String> messages, String consumer, String policy)
            throws ClassNotFoundException {
        String source = ROOT_PACKAGE + consumer + ".CheckoutProbe";
        var actualTargets = Arrays.stream(Class.forName(source).getDeclaredFields())
                .map(field -> field.getType().getName())
                .collect(Collectors.toSet());
        var expectedTargets = TARGETS.stream()
                .map(target -> ROOT_PACKAGE + target)
                .collect(Collectors.toSet());
        assertEquals(expectedTargets, actualTargets, source);

        var cells = new ArrayList<String>();
        cells.add(policy);

        int denied = 0;
        for (String target : TARGETS) {
            String destination = ROOT_PACKAGE + target;
            long matching = messages.stream()
                    .filter(message -> message.contains("Module '" + consumer + "'"))
                    .filter(message -> message.contains(source) && message.contains(destination))
                    .count();

            if (matching > 0) {
                cells.add("deny");
                denied++;
            } else {
                cells.add("allow");
            }
        }

        lines.add(String.join(" | ", cells));
        return denied;
    }
}
