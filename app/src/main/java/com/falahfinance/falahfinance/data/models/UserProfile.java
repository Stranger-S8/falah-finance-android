package com.falahfinance.falahfinance.data.models;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class UserProfile {
    public String uid;
    public String name;
    public String email;

    @ServerTimestamp
    public Date createdAt;

    public UserProfile() { }

    public UserProfile(String uid, String name, String email) {
        this.uid = uid;
        this.name = name;
        this.email = email;
    }
}
