package itmo.is.lab2.service;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class IsolationConfig {
    private volatile IsolationLevel currentLevel = IsolationLevel.SERIALIZABLE;

    public IsolationLevel getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(IsolationLevel currentLevel) { this.currentLevel = currentLevel; }
}