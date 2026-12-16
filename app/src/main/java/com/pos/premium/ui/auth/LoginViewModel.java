package com.pos.premium.ui.auth;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.pos.premium.utils.CrashLogger;
import com.pos.premium.utils.Event;

import com.pos.premium.data.model.User;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.data.db.POSDatabase;

public class LoginViewModel extends AndroidViewModel {

    private final POSRepository repository;
    private final MutableLiveData<LoginState> loginState = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<User>> navigateToDashboard = new MutableLiveData<>();

    public LoginViewModel(@NonNull Application application) {
        super(application);
        repository = new POSRepository(application);
    }

    public LiveData<LoginState> getLoginState() {
        return loginState;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Event<User>> getNavigateToDashboard() {
        return navigateToDashboard;
    }

    
    public void login(String username, String password) {
        
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            Log.e("LoginViewModel", "login: Empty username or password");
            loginState.setValue(LoginState.error("Please fill in all fields"));
            return;
        }

        Log.d("LoginViewModel", "login: Attempting authentication for username=" + username);
        isLoading.setValue(true);

        POSDatabase.databaseWriteExecutor.execute(() -> {
            try {
                
                Thread.sleep(800);

                User user = repository.authenticate(username.trim(), password.trim());

                if (user != null) {
                    Log.d("LoginViewModel", "login: Authentication successful, user role=" + user.getRole());
                    navigateToDashboard.postValue(new Event<>(user));
                } else {
                    Log.e("LoginViewModel", "login: Authentication failed - user not found");
                    loginState.postValue(LoginState.error("Invalid username or password"));
                }
            } catch (Exception e) {
                Log.e("LoginViewModel", "login: Exception during authentication", e);
                CrashLogger.logError("LoginViewModel", "Login exception", e);
                loginState.postValue(LoginState.error("An error occurred. Please try again."));
            } finally {
                isLoading.postValue(false);
            }
        });
    }

    
    public static class LoginState {
        private final User user;
        private final String error;
        private final boolean isSuccess;

        private LoginState(User user, String error, boolean isSuccess) {
            this.user = user;
            this.error = error;
            this.isSuccess = isSuccess;
        }

        public static LoginState success(User user) {
            return new LoginState(user, null, true);
        }

        public static LoginState error(String message) {
            return new LoginState(null, message, false);
        }

        public User getUser() { return user; }
        public String getError() { return error; }
        public boolean isSuccess() { return isSuccess; }
    }
}
