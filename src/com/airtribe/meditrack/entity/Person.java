package com.airtribe.meditrack.entity;

import java.time.LocalDateTime;

public class Person extends MedicalEntity {
    private String name;
    private String mobileNo;
    private String email;
    private int age;

    public Person(String idPrefix, String name, String mobileNo, String email, int age) {
        super(idPrefix);
        this.name = name;
        this.mobileNo = mobileNo;
        this.email = email;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String getSummary() {
        return super.getSummary() + String.format(", Name=%s, Age=%d, Phone=%s, Email=%s", name, age, mobileNo, email);
    }

    @Override
    public Person clone() {
        return (Person) super.clone();
    }
}
