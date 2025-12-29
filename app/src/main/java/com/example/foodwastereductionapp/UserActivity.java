package com.example.foodwastereductionapp;

public class UserActivity {

    // Table and column names (replace with actual table and column names)
    public static final String TABLE_USER = "users";
    public static final String COLUMN_FIRST_NAME = "first_name";
    public static final String COLUMN_SECOND_NAME = "second_name";
    public static final String COLUMN_LAST_NAME = "last_name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_DATE_OF_BIRTH = "date_of_birth";
    public static final String COLUMN_GENDER = "gender";
    private final String firstName;
    private final String secondName;
    private final String lastName;
    private final String phone;
    private final String email;
    private final String dateOfBirth;
    private final String gender;

    // Constructor
    public UserActivity(String firstName, String secondName, String lastName, String phone, String email, String dateOfBirth, String gender) {
        this.firstName = firstName;
        this.secondName = secondName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
    }

    // Getters
    public String getFirstName() {
        return firstName;
    }

    public String getSecondName() {
        return secondName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    // Retrieve user by email
}

