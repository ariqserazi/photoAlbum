package com.example.photosalbum.Controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.photosalbum.R;

public class LoginController extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button loginButton = findViewById(R.id.LoginButton);
        EditText usernameInput = findViewById(R.id.Username);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (usernameInput.getText().toString().trim().isEmpty()) {
                    usernameInput.setError("Enter a username");
                    return;
                }

                Intent intent = new Intent(LoginController.this, AlbumListController.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
