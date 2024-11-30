package com.example.bookingsystem;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.SignInMethodQueryResult;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.security.Provider;
import java.util.Calendar;

public class SignUpPage extends AppCompatActivity {

    EditText emailInput, passwordInput, firstNameInput, lastNameInput, dateOfBirth;
    Button signUpButton;
    FirebaseAuth mAuth;
    FirebaseDatabase database;
    DatabaseReference reference;
    private int month, date, year, i = 0;
    RadioGroup radioGroup;
    RadioButton male, female, others;
    UserInformation userInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.sign_up_ui);
        mAuth = FirebaseAuth.getInstance();

        /* Goes back to sign in page when button is toggled*/
        Button back = findViewById(R.id.backButton1);
        back.setOnClickListener(view -> {
            Intent backPage = new Intent(SignUpPage.this, SignInPage.class); //Current page to Sign in page
            startActivity(backPage);
        });

        /*
         * Leads user back to Sign In page for when they already have a registered account
         */
        TextView logInLink = findViewById(R.id.logInLink);
        logInLink.setOnClickListener(view -> {
            Intent signIpPage = new Intent(SignUpPage.this, SignInPage.class); //Current page to Sign in page
            startActivity(signIpPage);
        });

        /*
         * Declaration of id for each variable
         */
        emailInput = findViewById(R.id.inputEmailAddress);
        passwordInput = findViewById(R.id.inputPassword);
        firstNameInput = findViewById(R.id.inputFirstName);
        lastNameInput = findViewById(R.id.inputLastName);
        signUpButton = findViewById(R.id.signUpButton);
        dateOfBirth = findViewById(R.id.datePicker);
        radioGroup = findViewById(R.id.genderPick);
        male = findViewById(R.id.maleSelect);
        female = findViewById(R.id.femaleSelect);
        others = findViewById(R.id.othersSelect);


        /* Calendar pops up when user clicks on button
         * Creates a calendar pop up
         * Makes user select date, month, and year
         */
        dateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar calendar = Calendar.getInstance();
                date = calendar.get(Calendar.DAY_OF_MONTH);
                month = calendar.get(Calendar.MONTH);
                year = calendar.get(Calendar.YEAR);

                DatePickerDialog datePickerDialog = new DatePickerDialog(SignUpPage.this, android.R.style.Theme_DeviceDefault_Dialog, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        month = month + 1;
                        dateOfBirth.setText(getMonth(month) + "/" + dayOfMonth + "/" + year);
                    }
                }, date, year, month);
                datePickerDialog.show();
            }
        });

        userInfo = new UserInformation();
        reference = database.getInstance().getReference().child("User");

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    i = (int)snapshot.getChildrenCount();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        /*
         * Registers the user's information and creates an account inside the data base when button is toggled
         */
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*
                 * Gets the string value of each input in the text box
                 */
                String name, email, password, firstName, lastName, birthdate, maleGender, femaleGender, othersGender, gender = "";
                email = String.valueOf(emailInput.getText());
                password = String.valueOf(passwordInput.getText());
                firstName = String.valueOf(firstNameInput.getText());
                lastName = String.valueOf(lastNameInput.getText());
                birthdate = String.valueOf(dateOfBirth.getText());
                maleGender = String.valueOf(male.getText());
                femaleGender = String.valueOf(female.getText());
                othersGender = String.valueOf(others.getText());
                name = firstName + " " + lastName;

                /* Validates user input
                 * Continues to log in page if all user input is validated
                 * Creates account if all information is validated
                 */
                if (TextUtils.isEmpty(birthdate)) {
                    dateOfBirth.setError("Birthdate cannot be Empty");
                    dateOfBirth.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(firstName)) {
                    firstNameInput.setError("First name cannot be Empty");
                    firstNameInput.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(lastName)) {
                    lastNameInput.setError("Last name cannot be Empty");
                    lastNameInput.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(email)) {
                    emailInput.setError("Email cannot be Empty");
                    emailInput.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    passwordInput.setError("Password cannot be Empty");
                    passwordInput.requestFocus();
                    return;
                }

                if (password.length() < 8) {
                    passwordInput.setError("Password should be a minimum of 8 characters");
                    passwordInput.requestFocus();
                    return;
                }

                if (!male.isChecked() && !female.isChecked() && !others.isChecked()) {
                    others.setError("Select Gender");
                    others.requestFocus();
                    return;
                }

                else {

                    /*
                     * Sets the values for user information
                     * Saves information inside realtime database
                     */
                    userInfo.setName(name);
                    userInfo.setFirstName(firstName);
                    userInfo.setLastName(lastName);
                    userInfo.setBirthdate(birthdate);
                    userInfo.setEmail(email);
                    userInfo.setPassword(password);
                    reference.child(name).setValue(userInfo);

                    if (male.isChecked()) {
                        gender = maleGender;
                        userInfo.setGender(gender);
                        reference.child(name).setValue(userInfo);
                    } else if (female.isChecked()) {
                        gender = femaleGender;
                        userInfo.setGender(gender);
                        reference.child(name).setValue(userInfo);
                    } else if (others.isChecked()) {
                        gender = othersGender;
                        userInfo.setGender(gender);
                        reference.child(name).setValue(userInfo);
                    }

                    mAuth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if (task.isSuccessful()) {
                                        //Sign up success, display message to the user
                                        Toast.makeText(SignUpPage.this, "Account Successfully Created", Toast.LENGTH_SHORT).show(); //Shows a message when registration is successful
                                        startActivity(new Intent(SignUpPage.this, SignInPage.class));
                                    } else {
                                        // If sign in fails, display a message to the user.
                                        Toast.makeText(SignUpPage.this, "Account Already Exists" + " " + task.getException().getMessage(), Toast.LENGTH_SHORT).show(); //Shows error message if registration failed
                                    }
                                }
                            });
                }
            }
        });
    }

    private String getMonth(int month) {
        if (month == 1)
            return "JAN";

        if (month == 2)
            return "FEB";

        if (month == 3)
            return "MAR";

        if (month == 4)
            return "APR";

        if (month == 5)
            return "MAY";

        if (month == 6)
            return "JUN";

        if (month == 7)
            return "JUL";

        if (month == 8)
            return "AUG";

        if (month == 9)
            return "SEP";

        if (month == 10)
            return "OCT";

        if (month == 11)
            return "NOV";

        if (month == 12)
            return "DEC";

        //Default
        return "JAN";
    }
}
