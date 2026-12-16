package com.pos.premium.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import com.pos.premium.R;
import com.pos.premium.ui.main.MainActivity;
import com.pos.premium.data.model.User;
import com.pos.premium.utils.Event;
import com.pos.premium.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private LoginViewModel viewModel;
    private SessionManager sessionManager;

    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private MaterialButton loginButton;
    private CircularProgressIndicator loginProgress;
    private TextView errorText;
    private TabLayout roleTabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Log.d("LoginActivity", "onCreate: LoginActivity created");

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        sessionManager = new SessionManager(this);

        initViews();
        setupListeners();
        observeViewModel();
        animateEntrance();
    }

    private void initViews() {
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        loginProgress = findViewById(R.id.loginProgress);
        errorText = findViewById(R.id.errorText);
        roleTabLayout = findViewById(R.id.roleTabLayout);
        Log.d("LoginActivity", "initViews: All views initialized");
    }

    private void setupListeners() {
        loginButton.setOnClickListener(v -> {
            Log.d("LoginActivity", "Login button clicked");
            attemptLogin();
        });

        
        
        
        roleTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                Log.d("LoginActivity", "Tab selected: " + tab.getPosition());
                usernameInput.setText("");
                passwordInput.setText("");
                errorText.setVisibility(View.GONE);
                usernameInput.requestFocus();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void observeViewModel() {
        viewModel.getLoginState().observe(this, state -> {
            if (state.isSuccess()) {
                
                
                Log.w("LoginActivity", "LoginState success event (should be handled by navigateToDashboard)");
            } else {
                Log.e("LoginActivity", "Login failed: " + state.getError());
                showError(state.getError());
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            Log.d("LoginActivity", "IsLoading: " + isLoading);
            loginButton.setEnabled(!isLoading);
            loginButton.setText(isLoading ? "" : getString(R.string.btn_login));
            loginProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getNavigateToDashboard().observe(this, event -> {
            User user = event.getContentIfNotHandled();
            if (user != null) {
                Log.d("LoginActivity", "Navigate to dashboard event received");
                sessionManager.createSession(user);
                navigateToDashboard();
            }
        });
    }

    private void attemptLogin() {
        String username = usernameInput.getText() != null ? usernameInput.getText().toString() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";
        Log.d("LoginActivity", "attemptLogin: username=" + username + ", password length=" + password.length());
        errorText.setVisibility(View.GONE);
        viewModel.login(username, password);
    }

    private void showError(String message) {
        Log.e("LoginActivity", "showError: " + message);
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
        
        errorText.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left));
    }

    private void navigateToDashboard() {
        Log.d("LoginActivity", "navigateToDashboard: Starting MainActivity");
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void animateEntrance() {
        View loginCard = findViewById(R.id.loginCard);
        loginCard.setTranslationY(100f);
        loginCard.setAlpha(0f);
        loginCard.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(200)
                .start();

    }
}