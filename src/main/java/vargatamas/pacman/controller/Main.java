package vargatamas.pacman.controller;

import vargatamas.pacman.view.GameFrame;
import vargatamas.pacman.model.SaveManager;

public class Main {
    public static void main(String[] args) {
        SaveManager.cleanupSaves();
        new GameFrame();
    }
}