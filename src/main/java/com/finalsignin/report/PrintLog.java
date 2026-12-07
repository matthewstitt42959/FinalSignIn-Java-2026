package com.finalsignin.report;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.finalsignin.admin.SqlQuery_admin;
import com.finalsignin.backend.SessionLogEntry;

/** Originally src/PrintLog.java: shows the session log on screen. Now an HTML table with a link to the PDF. */
@Controller
public class PrintLog {

    private final SqlQuery_admin admin;

    public PrintLog(SqlQuery_admin admin) {
        this.admin = admin;
    }

    @GetMapping("/admin/reports/log")
    public String log(@RequestParam(defaultValue = "") String start, @RequestParam(defaultValue = "") String end,
                      Model model, RedirectAttributes flash) {
        Optional<LocalDate[]> range = Printfrm.parseRange(start, end);
        if (range.isEmpty()) {
            flash.addFlashAttribute("error", "Pick a start date that is on or before the end date.");
            return "redirect:/admin/reports";
        }
        var rows = admin.sessionLog(range.get()[0], range.get()[1]);
        model.addAttribute("rows", rows);
        model.addAttribute("start", range.get()[0]);
        model.addAttribute("end", range.get()[1]);
        model.addAttribute("totalMinutes", rows.stream().mapToInt(SessionLogEntry::getTotalTime).sum());
        return "admin/report-log";
    }
}
