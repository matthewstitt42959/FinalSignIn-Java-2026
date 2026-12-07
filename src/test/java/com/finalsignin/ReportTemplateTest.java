package com.finalsignin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;

/** Checks the .jrxml files against JasperReports' own schema, so a typo shows the exact line. */
class ReportTemplateTest {

    @Test
    void templatesMatchTheJasperSchema() throws Exception {
        Resource[] xsds = new PathMatchingResourcePatternResolver().getResources("classpath*:net/sf/jasperreports/engine/dtds/jasperreport.xsd");
        if (xsds.length == 0) {
            // list what the Jasper jar does contain, to find where the schema lives in this version
            var src = net.sf.jasperreports.engine.JasperCompileManager.class.getProtectionDomain().getCodeSource().getLocation();
            List<String> found = new ArrayList<>();
            try (var jar = new java.util.jar.JarFile(new java.io.File(src.toURI()))) {
                jar.stream().map(java.util.jar.JarEntry::getName).filter(n -> n.endsWith(".xsd") || n.endsWith(".dtd")).forEach(found::add);
            }
            assertFalse(true, "jasperreport.xsd not at the expected path. Schema files in " + src + ": " + found);
        }
        Schema schema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(xsds[0].getURL());

        List<String> problems = new ArrayList<>();
        for (String name : new String[] { "session_report", "user_report" }) {
            try (InputStream in = getClass().getResourceAsStream("/reports/" + name + ".jrxml")) {
                var validator = schema.newValidator();
                validator.setErrorHandler(new ErrorHandler() {
                    public void warning(SAXParseException e) { problems.add(name + " line " + e.getLineNumber() + ": " + e.getMessage()); }
                    public void error(SAXParseException e) { problems.add(name + " line " + e.getLineNumber() + ": " + e.getMessage()); }
                    public void fatalError(SAXParseException e) { problems.add(name + " line " + e.getLineNumber() + ": " + e.getMessage()); }
                });
                validator.validate(new StreamSource(in));
            }
        }
        assertEquals(List.of(), problems, "Schema problems: " + String.join(" | ", problems));
    }
}
