package com.katza.carspotter.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.katza.carspotter.repositories.CarRepository;
import com.katza.carspotter.repositories.SettingsRepository;
import com.katza.carspotter.repositories.UserRepository;

public class SettingsViewModel extends AndroidViewModel {
    private final SettingsRepository settingsRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final MutableLiveData<Boolean> notificationsEnabled = new MutableLiveData<Boolean>();
    private final MutableLiveData<Boolean> darkModeEnabled = new MutableLiveData<Boolean>();
    private final MutableLiveData<Boolean> resetInProgress = new MutableLiveData<Boolean>(false);
    private final MutableLiveData<String> toastMessage = new MutableLiveData<String>();

    private final MutableLiveData<String> userName = new MutableLiveData<String>();
    private final MutableLiveData<Boolean> loggedOut = new MutableLiveData<Boolean>(false);

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        this.settingsRepository = new SettingsRepository(application);
        this.carRepository = new CarRepository();
        this.userRepository = new UserRepository();
        this.notificationsEnabled.setValue(settingsRepository.isNotificationsEnabled());
        this.darkModeEnabled.setValue(settingsRepository.isDarkModeEnabled());
        loadUserProfile();
    }

    public LiveData<Boolean> getNotificationsEnabled() {
        return notificationsEnabled;
    }

    public LiveData<Boolean> getDarkModeEnabled() {
        return darkModeEnabled;
    }

    public LiveData<Boolean> getResetInProgress() {
        return resetInProgress;
    }

    public LiveData<String> getToastMessage() {
        return toastMessage;
    }

    public LiveData<String> getUserName() {
        return userName;
    }

    public LiveData<Boolean> getLoggedOut() {
        return loggedOut;
    }

    private void loadUserProfile() {
        userRepository.getUserName(new UserRepository.UserNameCallback() {
            @Override
            public void onResult(String name) {
                userName.setValue(name);
            }
        });
    }

    public void updateNotificationsEnabled(boolean enabled) {
        settingsRepository.setNotificationsEnabled(enabled);
        notificationsEnabled.setValue(enabled);
        String status = enabled ? "enabled" : "disabled";
        toastMessage.setValue("Notifications " + status);
    }

    public void updateDarkModeEnabled(boolean enabled) {
        settingsRepository.setDarkModeEnabled(enabled);
        darkModeEnabled.setValue(enabled);
        if (enabled) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        }
        toastMessage.setValue("Dark mode " + (enabled ? "enabled" : "disabled"));
    }

    public void resetProgress() {
        Boolean inProgress = resetInProgress.getValue();
        if (inProgress != null && inProgress) {
            return;
        }

        resetInProgress.setValue(true);
        carRepository.deleteAllCarScans(new CarRepository.OnResetCallback() {
            @Override
            public void onSuccess() {
                resetInProgress.setValue(false);
                toastMessage.setValue("Progress reset successfully");
            }

            @Override
            public void onError(Exception e) {
                resetInProgress.setValue(false);
                toastMessage.setValue("Failed to reset progress");
            }
        });
    }

    public void logout() {
        userRepository.logout();
        loggedOut.setValue(true);
    }
}