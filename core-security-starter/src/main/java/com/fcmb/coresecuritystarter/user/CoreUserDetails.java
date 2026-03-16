package com.fcmb.coresecuritystarter.user;

import org.springframework.security.core.userdetails.UserDetails;

public interface CoreUserDetails extends UserDetails {
    String getUserId();
}

