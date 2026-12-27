package com.playernine.justchat.config;

import org.jetbrains.annotations.Nullable;

public class Config {
    private boolean creativeLobbyChatEnabled = true;
    private @Nullable String donatersChatShortCut = null;

    public boolean isCreativeLobbyChatEnabled() {
        return creativeLobbyChatEnabled;
    }

    public void setCreativeLobbyChatEnabled(boolean creativeLobbyChatEnabled) {
        this.creativeLobbyChatEnabled = creativeLobbyChatEnabled;
    }

    public @Nullable String getDonatersChatShortCut() {
        return donatersChatShortCut;
    }

    public void setDonatersChatShortCut(@Nullable String donatersChatShortCut) {
        this.donatersChatShortCut = donatersChatShortCut;
    }
}
