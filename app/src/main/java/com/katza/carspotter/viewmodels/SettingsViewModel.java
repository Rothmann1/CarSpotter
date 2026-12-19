package com.katza.carspotter.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.katza.carspotter.repositories.CarRepository;
import com.katza.carspotter.repositories.SettingsRepository;

public class SettingsViewModel extends AndroidViewModel {
    private final SettingsRepository settingsRepository;
    private final CarRepository carRepository;
    private final MutableLiveData<Boolean> notificationsEnabled = new MutableLiveData<Boolean>();
    private final MutableLiveData<Boolean> resetInProgress = new MutableLiveData<Boolean>(false);
    private final MutableLiveData<String> toastMessage = new MutableLiveData<String>();

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        this.settingsRepository = new SettingsRepository(application);
        this.carRepository = new CarRepository();
        this.notificationsEnabled.setValue(settingsRepository.isNotificationsEnabled());
    }

    public LiveData<Boolean> getNotificationsEnabled() {
        return notificationsEnabled;
    }

    public LiveData<Boolean> getResetInProgress() {
        return resetInProgress;
    }

    public LiveData<String> getToastMessage() {
        return toastMessage;
    }

    public void updateNotificationsEnabled(boolean enabled) {
        settingsRepository.setNotificationsEnabled(enabled);
        notificationsEnabled.setValue(enabled);
        String status = enabled ? "enabled" : "disabled";
        toastMessage.setValue("Notifications " + status);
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
        // TODO: Add logout logic here
        toastMessage.setValue("Logging out...");
    }
}