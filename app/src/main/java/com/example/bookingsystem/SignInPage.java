package com.example.bookingsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.common.SignInButton;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class SignInPage extends AppCompatActivity {
    FirebaseAuth mAuth;
    EditText emailInput, passwordInput;
    Button signInButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.sign_in_ui);
        mAuth = FirebaseAuth.getInstance();
        signInButton = findViewById(R.id.signInButton);
        emailInput = findViewById(R.id.editTextEmailAddress);
        passwordInput = findViewById(R.id.editTextPassword);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        /** Opens sign up page */
        TextView signUp= findViewById(R.id.signUpLink);
        signUp.setOnClickListener(view -> {
                Intent signUpPage = new Intent(SignInPage.this, SignUpPage.class); //sets the page that will be opened upon clicking
                startActivity(signUpPage); //opens page once text is pressed by the user
        });

        /** Opens forgot password and email page */
        TextView forgotPassEmail = findViewById(R.id.forgotPassEmailLink);
        forgotPassEmail.setOnClickListener(view -> {
            Intent forgot = new Intent(getApplicationContext(), ForgotPassEmail.class); //sets the page that will be opened upon clicking
            startActivity(forgot); //opens page once text is pressed by the user
        });

        signInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*
                 * Gets the string value of each input in the text box
                 */
                String email, password;
                email = String.valueOf(emailInput.getText());
                password = String.valueOf(passwordInput.getText());

                /*
                 * IF condition for when the input texts are empty
                 * Checks if all requirements are satisfied by the user
                 */
                if (TextUtils.isEmpty(email)) {
                    emailInput.setError("Email cannot be empty");
                    emailInput.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    passwordInput.setError("Password cannot be empty");
                    passwordInput.requestFocus();
                    return;
                }

                mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(SignInPage.this, "Successfully Logged In", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(getApplicationContext(), HomePage.class));
                        } else {
                            Toast.makeText(getApplicationContext(), "Log In Failed" + " " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }
}