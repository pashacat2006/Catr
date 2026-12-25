package org.core.api.world;

public interface WorldView {
    long seed();
    int heightAt(int x, int z);
    SpawnPoint spawn();
}
