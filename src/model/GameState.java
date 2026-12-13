package model;

public enum GameState {
    READY,     // поле ещё не сгенерировано (ждём первый клик)
    PLAYING,   // игра идёт
    WON,       // победа
    LOST       // поражение
}