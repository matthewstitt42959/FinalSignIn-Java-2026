package com.finalsignin.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.finalsignin.backend.Course;
import com.finalsignin.backend.SqlQuery;

/** Originally admin/Add_Course.java (and the "Select a Course to Remove" half of the admin window). */
@Controller
public class Add_Course {

    private final SqlQuery_admin admin;
    private final SqlQuery query;

    public Add_Course(SqlQuery_admin admin, SqlQuery query) {
        this.admin = admin;
        this.query = query;
    }

    @GetMapping("/admin/add-course")
    public String form(Model model) {
        model.addAttribute("courses", query.getCourses());
        return "admin/add-course";
    }

    @PostMapping("/admin/add-course")
    public String add(@RequestParam String course, @RequestParam(defaultValue = "") String description,
                      @RequestParam(defaultValue = "") String time, @RequestParam(defaultValue = "0") String fee,
                      RedirectAttributes flash) {
        double feeValue;
        try {
            feeValue = Double.parseDouble(fee.trim());
        } catch (NumberFormatException e) {
            feeValue = -1;
        }
        if (course.isBlank() || course.length() > 60 || description.length() > 200 || time.length() > 40
                || !(feeValue >= 0 && feeValue < 100000)) {
            flash.addFlashAttribute("error", "Enter a course name and a fee of 0 or more.");
            return "redirect:/admin/add-course";
        }
        Course c = new Course();
        c.setCourse(course.trim());
        c.setDescription(description.trim());
        c.setTime(time.trim());
        c.setFee(feeValue);
        if (admin.addCourse(c)) {
            flash.addFlashAttribute("message", "Course added.");
        } else {
            flash.addFlashAttribute("error", "That course already exists.");
        }
        return "redirect:/admin/add-course";
    }

    @PostMapping("/admin/remove-course")
    public String remove(@RequestParam String course, RedirectAttributes flash) {
        if (admin.removeCourse(course)) {
            flash.addFlashAttribute("message", "Course removed.");
        } else {
            flash.addFlashAttribute("error", "No such course.");
        }
        return "redirect:/admin/add-course";
    }
}
