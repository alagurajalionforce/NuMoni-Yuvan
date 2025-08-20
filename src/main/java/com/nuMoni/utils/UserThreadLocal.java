package com.nuMoni.utils;

public class UserThreadLocal {

    public static final ThreadLocal<UserThreadDetails> tempUserThreadLocal = new ThreadLocal<UserThreadDetails>();

    public static void set(UserThreadDetails tracker) {
        if (null == tracker)
            tempUserThreadLocal.remove();
        else
            tempUserThreadLocal.set(tracker);
    }

    public static UserThreadDetails get() {
        if(tempUserThreadLocal.get() == null){
            set(new UserThreadDetails());
        }
        return tempUserThreadLocal.get();
    }
}
