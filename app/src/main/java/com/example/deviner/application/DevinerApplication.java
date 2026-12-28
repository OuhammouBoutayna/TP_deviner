package com.example.deviner.application;

import android.app.Application;

import com.example.deviner.business.JeuService;
import com.example.deviner.business.JeuServiceImpl;

public final class DevinerApplication extends Application {
    private JeuService jeuService;

    @Override
    public void onCreate() {
        super.onCreate();
        AppContainer container = new AppContainer(this);
        JeuServiceImpl implementation = JeuServiceImpl.getInstance();
        implementation.initialize(container.getJoueurDao(), container.getNiveauDao(),
                container.getPartieDao());
        jeuService = implementation;
    }

    public JeuService getJeuService() {
        return jeuService;
    }
}
