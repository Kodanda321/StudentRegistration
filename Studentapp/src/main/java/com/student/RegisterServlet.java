package com.student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final List<Student> studentList = new ArrayList<>();
    private static int registrationCounter = 1001;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String view = request.getParameter("view");
        String filterBranch = request.getParameter("branch");
        String searchQuery = request.getParameter("search");

        if ("all".equals(view) || "branch".equals(view) || "search".equals(view)) {
            showStudentList(out, view, filterBranch, searchQuery);
            return;
        }

        showRegistrationForm(out);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String ownRegNo = request.getParameter("ownRegNo");
        String name = request.getParameter("name");
        String age = request.getParameter("age");
        String email = request.getParameter("email");
        String branch = request.getParameter("branch");

        // Trim inputs
        name = (name != null) ? name.trim() : "";
        age = (age != null) ? age.trim() : "";
        email = (email != null) ? email.trim() : "";
        branch = (branch != null) ? branch.trim() : "";

        // Basic field check
        if (name.isEmpty() || age.isEmpty() || email.isEmpty() || branch.isEmpty()) {
            out.println("<html><body><h2 style='color:red'>Error: All fields are required!</h2>");
            out.println("<a href='RegisterServlet'>Back to form</a></body></html>");
            return;
        }

        // Name validation
        if (!name.matches("[a-zA-Z ]+")) {
            out.println("<html><body><h2 style='color:red'>Error: Name should contain only letters and spaces!</h2>");
            out.println("<a href='RegisterServlet'>Back to form</a></body></html>");
            return;
        }

        // Duplicate email check
        for (Student s : studentList) {
            if (s.getEmail().equalsIgnoreCase(email)) {
                out.println("<html><body><h2 style='color:red'>Error: This email is already registered!</h2>");
                out.println("<a href='RegisterServlet'>Back to form</a></body></html>");
                return;
            }
        }

        // Duplicate manual reg. number check
        if (ownRegNo != null && !ownRegNo.trim().isEmpty()) {
            String trimmedReg = ownRegNo.trim();
            for (Student s : studentList) {
                if (s.getRegNo().equalsIgnoreCase(trimmedReg)) {
                    out.println("<html><body><h2 style='color:red'>Error: This registration number already exists!</h2>");
                    out.println("<a href='RegisterServlet'>Back to form</a></body></html>");
                    return;
                }
            }
        }

        // Auto-generate or use provided registration number
        String regNo = (ownRegNo != null && !ownRegNo.trim().isEmpty())
                ? ownRegNo.trim()
                : "REG" + (registrationCounter++);

        studentList.add(new Student(regNo, name, age, email, branch));

        // Confirmation
        out.println("<html><head><title>Success</title>");
        out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css'/>");
        out.println("</head><body><div class='container mt-5'>");
        out.println("<div class='card p-4 shadow'>");
        out.println("<h2 class='text-success'>Registration Successful</h2>");
        out.printf("<p><strong>Reg. No:</strong> %s</p>%n", escapeHtml(regNo));
        out.printf("<p><strong>Name:</strong> %s</p>%n", escapeHtml(name));
        out.printf("<p><strong>Age:</strong> %s</p>%n", escapeHtml(age));
        out.printf("<p><strong>Email:</strong> %s</p>%n", escapeHtml(email));
        out.printf("<p><strong>Branch:</strong> %s</p>%n", escapeHtml(branch));
        out.println("<a class='btn btn-primary mt-3' href='RegisterServlet'>Register Another Student</a>");
        out.println("<a class='btn btn-outline-success mt-3 ms-2' href='RegisterServlet?view=all'>View All Students</a>");
        out.println("</div></div></body></html>");
    }

    private void showRegistrationForm(PrintWriter out) {
        out.println("<html><head><title>Student Registration</title>");
        out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css'/>");
        out.println("</head><body><div class='container mt-5'>");
        out.println("<h2 class='text-center mb-4'>Student Registration Form</h2>");
        out.println("<div class='card p-4 shadow'>");
        out.println("<form method='post' action='RegisterServlet'>");

        out.println("<div class='mb-3'><label class='form-label'>Own Registration No (Optional):</label>");
        out.println("<input type='text' name='ownRegNo' class='form-control'></div>");

        out.println("<div class='mb-3'><label class='form-label'>Name: *</label>");
        out.println("<input type='text' name='name' class='form-control' required></div>");

        out.println("<div class='mb-3'><label class='form-label'>Age: *</label>");
        out.println("<input type='number' name='age' class='form-control' required></div>");

        out.println("<div class='mb-3'><label class='form-label'>Email: *</label>");
        out.println("<input type='email' name='email' class='form-control' required></div>");

        out.println("<div class='mb-3'><label class='form-label'>Branch: *</label>");
        out.println("<select name='branch' class='form-select' required>");
        out.println("<option value=''>--Select Branch--</option>");
        out.println("<option value='CSE'>Computer Science (CSE)</option>");
        out.println("<option value='ECE'>Electronics (ECE)</option>");
        out.println("<option value='EEE'>Electrical (EEE)</option>");
        out.println("<option value='ME'>Mechanical (ME)</option>");
        out.println("<option value='BCA'>BCA</option>");
        out.println("</select></div>");

        out.println("<div class='d-flex justify-content-between'>");
        out.println("<button type='submit' class='btn btn-success'>Register</button>");
        out.println("<button type='reset' class='btn btn-secondary'>Clear</button>");
        out.println("</div></form></div></div></body></html>");
    }

    private void showStudentList(PrintWriter out, String view, String filterBranch, String searchQuery) {
        out.println("<html><head><title>All Students</title>");
        out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css'/>");
        out.println("<style>table { width: 80%; margin: 20px auto; border-collapse: collapse; }" +
                "th, td { padding: 10px; border: 1px solid #ccc; text-align: left; }" +
                "h2 { color: green; text-align: center; }</style></head><body>");

        out.println("<div class='container mt-4'>");

        out.println("<form class='d-flex justify-content-center mb-4' method='get' action='RegisterServlet'>");
        out.println("<input type='hidden' name='view' value='search'/>");
        out.println("<input type='text' name='search' class='form-control w-50' placeholder='Search by Reg. No, Name, or Branch' required>");
        out.println("<button type='submit' class='btn btn-primary ms-2'>Search</button>");
        out.println("</form>");

        String heading = switch (view) {
            case "branch" -> "Students of " + filterBranch + " Branch";
            case "search" -> "Search Results";
            default -> "All Registered Students";
        };

        out.println("<h2>" + heading + "</h2>");
        out.println("<table>");
        out.println("<tr><th>Reg. No</th><th>Name</th><th>Age</th><th>Email</th><th>Branch</th></tr>");

        for (Student s : studentList) {
            boolean show = switch (view) {
                case "branch" -> s.getBranch().equalsIgnoreCase(filterBranch);
                case "search" -> {
                    if (searchQuery == null) yield false;
                    String query = searchQuery.trim().toLowerCase();
                    yield s.getRegNo().toLowerCase().contains(query)
                            || s.getName().toLowerCase().contains(query)
                            || s.getBranch().toLowerCase().contains(query);
                }
                default -> true;
            };

            if (show) {
                out.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>%n",
                        escapeHtml(s.getRegNo()), escapeHtml(s.getName()), escapeHtml(s.getAge()),
                        escapeHtml(s.getEmail()), escapeHtml(s.getBranch()));
            }
        }

        out.println("</table>");

        out.println("<div class='text-center mt-3'>");
        out.println("<a class='btn btn-outline-primary me-2' href='RegisterServlet'>Back to Form</a>");
        for (String br : new String[]{"CSE", "ECE", "EEE", "ME", "BCA"}) {
            out.printf("<a class='btn btn-success me-2' href='RegisterServlet?view=branch&branch=%s'>%s</a>", br, br);
        }
        out.println("<a class='btn btn-warning ms-2' href='RegisterServlet?view=all'>Show All</a>");
        out.println("</div></div></body></html>");
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    static class Student {
        private final String regNo, name, age, email, branch;

        public Student(String regNo, String name, String age, String email, String branch) {
            this.regNo = regNo;
            this.name = name;
            this.age = age;
            this.email = email;
            this.branch = branch;
        }

        public String getRegNo() { return regNo; }
        public String getName() { return name; }
        public String getAge() { return age; }
        public String getEmail() { return email; }
        public String getBranch() { return branch; }
    }

	public static List<com.student.Student> getStudentList() {
		// TODO Auto-generated method stub
		return null;
	}
}