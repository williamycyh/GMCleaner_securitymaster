package com.clean.securitymaster.observer.ObserverPartener.eventModel;

import com.clean.securitymaster.utils.Config;

public class EvbOpenFunc extends ObserverAction {
    public Config.FUNCTION mFunction;

    public EvbOpenFunc(Config.FUNCTION mFunction) {
        this.mFunction = mFunction;
    }
}
