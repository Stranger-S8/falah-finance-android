package com.falahfinance.falahfinance.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.falahfinance.falahfinance.data.models.UserProfile;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthViewModel extends ViewModel {

    public static class Result {
        public final boolean success;
        public final String message;

        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    private final MutableLiveData<Result> authResult = new MutableLiveData<>();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public LiveData<Result> getAuthResult() {
        return authResult;
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public void logout() {
        auth.signOut();
    }

    public void login(String email, String password) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(res -> {
                    FirebaseUser user = auth.getCurrentUser();
                    if (user == null) {
                        authResult.postValue(new Result(false, "Login failed. Try again."));
                        return;
                    }
                    if (!user.isEmailVerified()) {
                        auth.signOut();
                        authResult.postValue(new Result(false, "Please verify your email first."));
                        return;
                    }
                    authResult.postValue(new Result(true, "Login successful"));
                })
                .addOnFailureListener(e -> authResult.postValue(new Result(false, friendlyAuthMessage(e))));
    }

    public void registerWithProfile(String name, String email, String password) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(res -> {
                    FirebaseUser user = auth.getCurrentUser();
                    if (user == null) {
                        authResult.postValue(new Result(false, "Account created, but session not found. Please login again."));
                        return;
                    }

                    String uid = user.getUid();
                    db.collection("users")
                            .document(uid)
                            .set(new UserProfile(uid, name, email))
                            .addOnSuccessListener(v -> user.sendEmailVerification()
                                    .addOnSuccessListener(x -> {
                                        // IMPORTANT: enforce verification by ending session
                                        auth.signOut();
                                        authResult.postValue(new Result(true, "Account created. Verification email sent."));
                                    })
                                    .addOnFailureListener(e ->
                                            authResult.postValue(new Result(false, "Verification email failed: " + safeMsg(e)))))
                            .addOnFailureListener(e ->
                                    authResult.postValue(new Result(false, "Profile save failed: " + safeMsg(e))));
                })
                .addOnFailureListener(e -> authResult.postValue(new Result(false, friendlyAuthMessage(e))));
    }

    // Call this after the user logs in but is unverified, OR on verify screen after login.
    public void resendVerificationEmail() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            authResult.postValue(new Result(false, "Please login first to resend verification email."));
            return;
        }
        user.sendEmailVerification()
                .addOnSuccessListener(x -> authResult.postValue(new Result(true, "Verification email resent.")))
                .addOnFailureListener(e -> authResult.postValue(new Result(false, "Resend failed: " + safeMsg(e))));
    }

    // Refresh user state from server then check isEmailVerified.
    public void refreshEmailVerificationStatus() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            authResult.postValue(new Result(false, "No active session. Please login again."));
            return;
        }

        user.reload()
                .addOnSuccessListener(v -> {
                    FirebaseUser refreshed = auth.getCurrentUser();
                    boolean verified = refreshed != null && refreshed.isEmailVerified();
                    authResult.postValue(new Result(verified, verified ? "Email verified." : "Email not verified yet."));
                })
                .addOnFailureListener(e -> authResult.postValue(new Result(false, "Failed to refresh status: " + safeMsg(e))));
    }

    private String friendlyAuthMessage(Exception e) {
        if (e instanceof FirebaseAuthWeakPasswordException) {
            String reason = ((FirebaseAuthWeakPasswordException) e).getReason();
            return (reason != null && !reason.isEmpty()) ? reason : "Password is too weak.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account already exists with this email.";
        }
        return safeMsg(e);
    }

    private String safeMsg(Exception e) {
        return (e != null && e.getMessage() != null) ? e.getMessage() : "Unknown error.";
    }
}
