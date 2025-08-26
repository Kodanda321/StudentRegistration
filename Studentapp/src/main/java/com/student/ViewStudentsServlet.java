package com.student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/ViewStudentsServlet")
public class ViewStudentsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<Student> students = RegisterServlet.getStudentList();

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>All Students</title>");
        out.println("<style>table{width:80%;margin:auto;border-collapse:collapse;} th,td{border:1px solid #ccc;padding:10px;text-align:left;} th{background:#eee;}</style>");
        out.println("</head><body>");
        out.println("<h2 style='text-align:center;'>Registered Students</h2>");

        if (students.isEmpty()) {
            out.println("<p style='text-align:center;color:red;'>No students registered yet.</p>");
        } else {
            out.println("<table><tr><th>Reg. No</th><th>Name</th><th>Age</th><th>Email</th><th>Branch</th></tr>");
            for (Student s : students) {
                out.println("<tr><td>" + s.getRegNo() + "</td><td>" + s.getName() + "</td><td>" + s.getAge() + "</td><td>" + s.getEmail() + "</td><td>" + s.getBranch() + "</td></tr>");
            }
            out.println("</table>");
        }

        out.println("<br><div style='text-align:center;'><a href='RegisterServlet'>Register New Student</a></div>");
        out.println("</body></html>");
    }
}