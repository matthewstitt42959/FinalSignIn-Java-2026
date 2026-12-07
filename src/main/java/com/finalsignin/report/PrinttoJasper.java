package com.finalsignin.report;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.finalsignin.backend.RegisteredUser;
import com.finalsignin.backend.SessionLogEntry;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

/**
 * Originally report/PrinttoJasper.java: compiled a .jrxml template (report1.jrxml, User_report.jrxml),
 * filled it with rows from SQL and showed the result. Same idea here, but the rows come from the JSON
 * data, and the result is a PDF the browser can open or download.
 */
@Service
public class PrinttoJasper {

    private final Map<String, JasperReport> compiled = new ConcurrentHashMap<>();

    /** The usage report: one line per finished visit (old report1.jrxml). */
    public byte[] sessionReport(List<SessionLogEntry> rows, LocalDate start, LocalDate end) {
        Map<String, Object> params = new HashMap<>();
        params.put("reportTitle", "Learning Center Usage " + start + " to " + end);
        params.put("totalVisits", rows.size());
        params.put("totalMinutes", rows.stream().mapToInt(SessionLogEntry::getTotalTime).sum());
        return fill("session_report", rows, params);
    }

    /** The student list (old User_report.jrxml). The old one printed passwords; this one does not. */
    public byte[] userReport(List<RegisteredUser> rows) {
        Map<String, Object> params = new HashMap<>();
        params.put("reportTitle", "Registered Users");
        return fill("user_report", rows, params);
    }

    private byte[] fill(String template, Collection<?> rows, Map<String, Object> params) {
        try {
            JasperReport report = compiled.computeIfAbsent(template, this::compile);
            JasperPrint print = JasperFillManager.fillReport(report, params, new JRBeanCollectionDataSource(rows));
            return JasperExportManager.exportReportToPdf(print);
        } catch (JRException e) {
            throw new IllegalStateException("Could not build the " + template + " report", e);
        }
    }

    private JasperReport compile(String template) {
        try (InputStream in = PrinttoJasper.class.getResourceAsStream("/reports/" + template + ".jrxml")) {
            if (in == null) {
                throw new IllegalStateException("Missing report template " + template);
            }
            return JasperCompileManager.compileReport(in);
        } catch (java.io.IOException | JRException e) {
            throw new IllegalStateException("Could not compile the " + template + " template", e);
        }
    }
}
