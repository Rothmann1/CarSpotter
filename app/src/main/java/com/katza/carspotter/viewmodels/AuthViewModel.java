package com.katza.carspotter.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.carspotter.repositories.UserRepository;

public class AuthViewModel extends ViewModel {

    public enum Destination {
        MAIN,
        COMPLETE_REGISTRATION
    }

    private final UserRepository userRepository = new UserRepository();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<Boolean>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<String>();
    private final MutableLiveData<Destination> navigationEvent = new MutableLiveData<Destination>();

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Destination> getNavigationEvent() {
        return navigationEvent;
    }

    public void checkCurrentUserProfile() {
        if (!userRepository.isLoggedIn()) {
            return;
        }
        isLoading.setValue(true);
        userRepository.checkUserProfile(new UserRepository.ProfileCheckCallback() {
            @Override
            public void onProfileExists() {
                isLoading.setValue(false);
                navigationEvent.setValue(Destination.MAIN);
            }

            @Override
            public void onProfileMissing() {
                isLoading.setValue(false);
                navigationEvent.setValue(Destination.COMPLETE_REGISTRATION);
            }

            @Override
            public void onError(String message) {
                isLoading.setValue(false);
                errorMessage.setValue(message);
            }
        });
    }

    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            errorMessage.setValue("Please enter email and password");
            return;
        }

        isLoading.setValue(true);
        userRepository.login(email, password, new UserRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                checkCurrentUserProfile();
            }

            @Override
            public void onError(String message) {
                isLoading.setValue(false);
                errorMessage.setValue(message);
            }
        });
    }

    public void register(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            errorMessage.setValue("Please enter email and password");
            return;
        }

        isLoading.setValue(true);
        userRepository.register(email, password, new UserRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                navigationEvent.setValue(Destination.COMPLETE_REGISTRATION);
            }

            @Override
            public void onError(String message) {
                isLoading.setValue(false);
                errorMessage.setValue(message);
            }
        });
    }
}