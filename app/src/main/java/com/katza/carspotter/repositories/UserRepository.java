package com.katza.carspotter.repositories;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {

    private final FirebaseAuth mAuth;
    private final FirebaseFirestore db;

    public interface AuthCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    public interface ProfileCheckCallback {
        void onProfileExists();
        void onProfileMissing();
        void onError(String errorMessage);
    }

    public interface SaveProfileCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    public interface UserNameCallback {
        void onResult(String name);
    }

    public UserRepository() {
        this.mAuth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
    }

    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    public void login(String email, String password, final AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            if (callback != null) callback.onSuccess();
                        } else {
                            String msg = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Login failed";
                            if (callback != null) callback.onError(msg);
                        }
                    }
                });
    }

    public void register(String email, String password, final AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            if (callback != null) callback.onSuccess();
                        } else {
                            String msg = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Registration failed";
                            if (callback != null) callback.onError(msg);
                        }
                    }
                });
    }

    public void checkUserProfile(final ProfileCheckCallback callback) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            if (callback != null) callback.onProfileMissing();
            return;
        }

        db.collection("Users")
                .document(user.getUid())
                .get(Source.SERVER)
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot doc = task.getResult();
                            if (doc != null && doc.exists()) {
                                if (callback != null) callback.onProfileExists();
                            } else {
                                if (callback != null) callback.onProfileMissing();
                            }
                        } else {
                            if (callback != null) callback.onError("Error checking user profile");
                        }
                    }
                });
    }

    public void saveUserProfile(String firstName, String lastName, String birthDate, final SaveProfileCallback callback) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            if (callback != null) callback.onError("User is not logged in");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("firstName", firstName);
        data.put("lastName", lastName);
        data.put("birthDate", birthDate);
        data.put("email", user.getEmail());

        db.collection("Users").document(user.getUid()).set(data)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            if (callback != null) callback.onSuccess();
                        } else {
                            if (callback != null) callback.onError("Failed to save profile details");
                        }
                    }
                });
    }

    public void getUserName(final UserNameCallback callback) {
        final FirebaseUser user = getCurrentUser();
        if (user == null) {
            if (callback != null) callback.onResult("");
            return;
        }

        db.collection("Users")
                .document(user.getUid())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot doc = task.getResult();
                            if (doc != null && doc.exists()) {
                                String first = doc.getString("firstName");
                                String last = doc.getString("lastName");
                                String fullName = (first != null ? first : "") + " " + (last != null ? last : "");
                                String result = fullName.trim().isEmpty() ? user.getEmail() : fullName.trim();
                                if (callback != null) callback.onResult(result);
                            } else {
                                if (callback != null) callback.onResult(user.getEmail());
                            }
                        } else {
                            if (callback != null) callback.onResult(user.getEmail());
                        }
                    }
                });
    }

    public void logout() {
        mAuth.signOut();
    }
}