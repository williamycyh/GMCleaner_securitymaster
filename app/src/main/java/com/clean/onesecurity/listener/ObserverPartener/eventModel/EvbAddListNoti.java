package com.clean.onesecurity.listener.ObserverPartener.eventModel;

import com.clean.onesecurity.model.NotifiModel;

import java.util.List;

public class EvbAddListNoti extends ObserverAction {
    public List<NotifiModel> lst;

    public EvbAddListNoti(List<NotifiModel> lst) {
        this.lst = lst;
    }

}
