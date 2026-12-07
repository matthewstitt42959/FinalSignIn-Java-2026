package com.finalsignin.report;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.finalsignin.admin.SqlQuery_admin;

/** Originally report/Printfrm.java: pick a Start Date and End Date, then print. Now /admin/reports. */
@Controller
public class Printfrm {

    private final SqlQuery_admin admin;
    private final PrinttoJasper jasper;

    public Printfrm(SqlQuery_admin admin, PrinttoJasper jasper) {
        this.admin = admin;
        this.jasper = jasper;
    }

    @GetMapping("/admin/reports")
    public String form(Model model) {
        model.addAttribute("start", LocalDate.now().minusDays(6));
        model.addAttribute("end", LocalDate.now());
        return "admin/reports";
    }

    @GetMapping("/admin/reports/pdf")
    public Object pdf(@RequestParam(defaultValue = "sessions") String type,
                      @RequestParam(defaultValue = "") String start,
                      @RequestParam(defaultValue = "") String end,
                      RedirectAttributes flash) {
        byte[] pdf;
        if ("users".equals(type)) {
            pdf = jasper.userReport(admin.listUsers());
        } else {
            Optional<LocalDate[]> range = parseRange(start, end);
            if (range.isEmpty()) {
                flash.addFlashAttribute("error", "Pick a start date that is on or before the end date.");
                return "redirect:/admin/reports";
            }
            pdf = jasper.sessionReport(admin.sessionLog(range.get()[0], range.get()[1]), range.get()[0], range.get()[1]);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + type + "-report.pdf\"")
                .body(pdf);
    }

    static Optional<LocalDate[]> parseRange(String start, String end) {
        try {
            LocalDate s = LocalDate.parse(start);
            LocalDate e = LocalDate.parse(end);
            return s.isAfter(e) ? Optional.empty() : Optional.of(new LocalDate[] { s, e });
        } catch (DateTimeParseException ex) {
            return Optional.empty();
        }
    }
}
