package com.example.firebase2.model;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

/**
 * The ONLY class that knows FirebaseAuth - exactly like TaskRepository is the only
 * class that knows Firestore.
 *
 * It does NOT show messages and does NOT open screens. It reports the result, and
 * whoever asked decides what to do about it. That is what AuthCallback is for.
 */
public class AuthRepository {

    /**
     * "Call me back when you know."
     * Whoever asks to log in implements this interface - today LoginActivity,
     * and later (if we move to MVVM) a ViewModel. The repository does not care which.
     */
    public interface AuthCallback {
        void onSuccess();                  // logged in - the screen decides where to go
        void onError(String message);      // failed - the screen decides what to say
    }
    public interface ResetCallback {
        void onMailSent();
        void onMailError(String message);
    }
    public void resetPassword(String email, ResetCallback callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        callback.onMailSent();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onMailError(e.getMessage());
                    }
                });
    }
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    // Log in an existing user. The answer comes later - like add() in Firestore.
    public void login(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult result) {
                        callback.onSuccess();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // We pass the fact, in English, as Firebase gave it to us.
                        // The screen is the one that writes the sentence to the user.
                        callback.onError(e.getMessage());
                    }
                });
    }

    // Create a new user. Firebase also logs them in - that is why onSuccess is the same.
    public void register(String email, String password, AuthCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult result) {
                        callback.onSuccess();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(e.getMessage());
                    }
                });
    }

    // Is someone already logged in on this phone? (Firebase remembers until signOut.)
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    // The unique ID Authentication gives every user. TaskRepository builds the path from it.
    public String getUid() {
        return auth.getCurrentUser().getUid();
    }
    public String getEmail(){
            return auth.getCurrentUser().getEmail();
    }
    public void logout() {
        auth.signOut();
    }
}