package com.clean.securitymaster.observer.ObserverPartener.eventModel;

import com.clean.securitymaster.model.NotifiModel;

import java.util.List;

public class EvbAddListNoti extends ObserverAction {
    public List<NotifiModel> lst;

    public EvbAddListNoti(List<NotifiModel> lst) {
        this.lst = lst;
    }

}
