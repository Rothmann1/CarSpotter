package com.katza.carspotter.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.carspotter.repositories.UserRepository;

public class CompleteRegistrationViewModel extends ViewModel {

    private final UserRepository userRepository = new UserRepository();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<Boolean>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<String>();
    private final MutableLiveData<Boolean> isSaved = new MutableLiveData<Boolean>(false);

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsSaved() {
        return isSaved;
    }

    public boolean isUserLoggedIn() {
        return userRepository.isLoggedIn();
    }

    public void saveUserProfile(String firstName, String lastName, String birthDate) {
        if (firstName.isEmpty() || lastName.isEmpty() || birthDate.isEmpty()) {
            errorMessage.setValue("Please fill in all details");
            return;
        }

        if (!isUserLoggedIn()) {
            errorMessage.setValue("User is not logged in");
            return;
        }

        isLoading.setValue(true);
        userRepository.saveUserProfile(firstName, lastName, birthDate, new UserRepository.SaveProfileCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                isSaved.setValue(true);
            }

            @Override
            public void onError(String message) {
                isLoading.setValue(false);
                errorMessage.setValue(message);
            }
        });
    }
}