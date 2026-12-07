package com.finalsignin;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.InputStream;

import org.junit.jupiter.api.Test;

import net.sf.jasperreports.engine.JasperCompileManager;

/** Compiles each .jrxml on its own, so a typo in a template shows up here with its real message. */
class ReportTemplateTest {

    @Test
    void templatesCompile() throws Exception {
        for (String name : new String[] { "session_report", "user_report" }) {
            try (InputStream in = getClass().getResourceAsStream("/reports/" + name + ".jrxml")) {
                assertNotNull(JasperCompileManager.compileReport(in), name);
            } catch (Throwable t) {
                StringBuilder chain = new StringBuilder(name + " failed to compile:");
                for (Throwable c = t; c != null; c = c.getCause()) {
                    chain.append("\n  ").append(c.getClass().getName()).append(": ").append(c.getMessage());
                    for (Throwable s : c.getSuppressed()) {
                        chain.append("\n    suppressed ").append(s.getClass().getName()).append(": ").append(s.getMessage());
                    }
                }
                throw new AssertionError(chain.toString(), t);
            }
        }
    }
}
