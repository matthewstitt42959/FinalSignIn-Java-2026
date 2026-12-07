package com.finalsignin.src;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.finalsignin.backend.RegisteredUser;

/** The fields of the old Register window, plus the checks it did (confirm password, confirm e-mail). */
public class RegisterForm {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.-]{3,40}$");

    private String uin = "";
    private String fname = "";
    private String lname = "";
    private String username = "";
    private String email = "";
    private String confirmEmail = "";
    private String password = "";
    private String confirmPassword = "";

    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (!uin.trim().matches("\\d{4,12}")) errors.add("UIN must be 4 to 12 digits.");
        if (fname.isBlank() || fname.length() > 60) errors.add("Enter a first name.");
        if (lname.isBlank() || lname.length() > 60) errors.add("Enter a last name.");
        if (!USERNAME.matcher(username.trim()).matches()) errors.add("Username must be 3 to 40 letters, numbers, dots, dashes or underscores.");
        if (!EMAIL.matcher(email.trim()).matches() || email.length() > 200) errors.add("Enter a valid e-mail address.");
        if (!email.trim().equalsIgnoreCase(confirmEmail.trim())) errors.add("The e-mail addresses do not match.");
        if (password.length() < 8) errors.add("Password must be at least 8 characters.");
        if (!password.equals(confirmPassword)) errors.add("The passwords do not match.");
        return errors;
    }

    public RegisteredUser toUser() {
        RegisteredUser u = new RegisteredUser();
        u.setUin(uin.trim());
        u.setFname(fname.trim());
        u.setLname(lname.trim());
        u.setUsername(username.trim());
        u.setEmail(email.trim());
        u.setAccess(RegisteredUser.ACCESS_STUDENT);
        return u;
    }

    public String getUin() { return uin; }
    public void setUin(String uin) { this.uin = uin == null ? "" : uin; }
    public String getFname() { return fname; }
    public void setFname(String fname) { this.fname = fname == null ? "" : fname; }
    public String getLname() { return lname; }
    public void setLname(String lname) { this.lname = lname == null ? "" : lname; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username == null ? "" : username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? "" : email; }
    public String getConfirmEmail() { return confirmEmail; }
    public void setConfirmEmail(String confirmEmail) { this.confirmEmail = confirmEmail == null ? "" : confirmEmail; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password == null ? "" : password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword == null ? "" : confirmPassword; }
}
