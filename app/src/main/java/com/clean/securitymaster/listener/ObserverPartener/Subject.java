package com.clean.securitymaster.listener.ObserverPartener;

public interface Subject<T, K> {
    void registerObserver(T observer);

    void removeObserver(T observer);

    void notifyObservers(K notify);
}