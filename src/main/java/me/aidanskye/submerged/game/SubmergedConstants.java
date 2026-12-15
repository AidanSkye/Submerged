package me.aidanskye.submerged.game;

import dev.doctor4t.wathe.game.GameConstants;

public interface SubmergedConstants {
    //modifiers TODO: turn these into config values, also make a config you bum
    float MULTITASKER_TASK_COOLDOWN_MULTIPLIER = 1f; //felt like the decreased task cooldown was a bit hard to keep up with
    int MULTITASKER_TASK_LIMIT = 3;

    //task variables
    int SWIM_TASK_DURATION = ticks(15);

    int SHOWER_TASK_DURATION = ticks(20);

    int WORDLE_TASK_DURATION = ticks(3, 10);
    int WORDLE_TASK_GRACETIME = ticks(0, 5); //the length of time before the wordle task starts checking if the timer is 0, might not be needed
    int WORDLE_TASK_SOLVE_DELAY = ticks(0, 5); //the length of time before the wordle task is removed after solving the wordle
    int WORDLE_TASK_FAIL_DELAY = ticks(0, 5); //the length of time before the player receives punishment after failing the wordle
    float WORDLE_TASK_MOOD_DRAIN = GameConstants.MOOD_DRAIN/2;
    float WORDLE_TASK_FAIL_MOOD_LOSS = 1f;

    static int ticks(int minutes, int seconds) {
        return (minutes * 60 + seconds) * 20;
    }
    static int ticks(int seconds) {
        return seconds * 20;
    }
}
