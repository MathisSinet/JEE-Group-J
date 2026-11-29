package fr.cytech.web;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SidebarTest {
    private static final Path LAYOUT = Path.of("src/main/webapp/WEB-INF/views/layout");

    @Test
    void clientSidebarContainsItsNavigationAndActiveState() throws IOException {
        assertSidebar("sidebar-client.jspf", "client", List.of(
                "dashboard", "contrats", "garanties", "paiements", "sinistres", "assistant", "profil"));
    }

    @Test
    void agentSidebarContainsItsNavigationAndActiveState() throws IOException {
        assertSidebar("sidebar-agent.jspf", "agent", List.of(
                "clients", "contrats", "sinistres", "garanties", "paiements", "statistiques"));
    }

    @Test
    void adminSidebarContainsItsNavigationAndActiveState() throws IOException {
        assertSidebar("sidebar-admin.jspf", "admin", List.of(
                "dashboard", "utilisateurs", "types-assurance", "contrats", "sinistres"));
    }

    private void assertSidebar(String fileName, String role, List<String> items) throws IOException {
        String markup = Files.readString(LAYOUT.resolve(fileName), StandardCharsets.UTF_8);

        assertTrue(markup.contains("aria-label=\"Navigation " + role + "\""),
                fileName + " should identify the " + role + " navigation");
        for (String item : items) {
            String route = item;
            if (role.equals("client")) {
                if (item.equals("paiements")) {
                    route = "payments";
                } else if (item.equals("sinistres")) {
                    route = "claims";
                } else if (item.equals("garanties")) {
                    route = "coverages";
                } else if (item.equals("profil")) {
                    route = "profile";
                }
            }
            assertTrue(markup.contains("href=\"${ctx}/" + role + "/" + route + "\""),
                fileName + " should link to /" + role + "/" + route);
            assertTrue(markup.contains("${activeMenu eq '" + item + "' ? 'is-active' : ''}"),
                    fileName + " should mark " + item + " active when selected");
            assertTrue(markup.contains("${activeMenu eq '" + item + "' ? 'aria-current=\"page\"' : ''}"),
                    fileName + " should expose the current " + item + " page accessibly");
        }
        assertTrue(markup.contains("<c:out value=\"${sessionScope.userFirstName} ${sessionScope.userLastName}\"/>"),
            fileName + " should escape the signed-in user's name");
    }
}
