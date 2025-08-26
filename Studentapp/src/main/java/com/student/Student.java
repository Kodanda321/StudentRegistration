package com.student;

public class Student {
    private String regNo;
    private String name;
    private int age;
    private String email;
    private String branch;

    public Student(String regNo, String name, int age, String email, String branch) {
        this.regNo = regNo;
        this.name = name;
        this.age = age;
        this.email = email;
        this.branch = branch;
    }

    public String getRegNo() { return regNo; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getEmail() { return email; }
    public String getBranch() { return branch; }
}