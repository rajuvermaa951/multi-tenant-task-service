package com.taskservice.multitenanttaskservice.service;

public interface CommonService {

    boolean isManagerOrTL(String loggedUserId, String loggedUserType);

//    String generateTaskId();
}
