package com.clean.onesecurity.listener.ObserverPartener.eventModel;

import com.clean.onesecurity.utils.Config;

public class EvbOpenFunc extends ObserverAction {
    public Config.FUNCTION mFunction;

    public EvbOpenFunc(Config.FUNCTION mFunction) {
        this.mFunction = mFunction;
    }
}
