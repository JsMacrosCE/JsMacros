package com.jsmacrosce.jsmacros.client.api.helper.social;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.access.IPlayerSocialManager;
import com.jsmacrosce.jsmacros.client.access.ISocialInteractionsScreen;
import com.jsmacrosce.jsmacros.client.mixin.access.MixinMinecraftSocial;
import com.jsmacrosce.jsmacros.client.util.GuiCompat;
import com.mojang.authlib.GameProfile;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

//? if >=26.2 {
/*import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.access.IFriendsOverlayScreen;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import net.minecraft.client.gui.screens.friends.FriendsOverlayScreen;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.gui.screens.friends.FriendsListActions;
import net.minecraft.client.gui.screens.social.PlayerOptionsScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsPlayerList;
*///?} else if >=1.21.10 {
/*import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
*///?}

/**
 * Reads the client's social state and opens vanilla social screens.
 * <p>
 * Snapshots are copies: they do not update when friends or players change, so call the getter
 * again for fresh data. All read methods inspect live client-owned collections, so they throw
 * {@link IllegalStateException} unless called on the client thread. Use
 * {@code Client.runOnMainThread(...)} when reading from a background script thread. Methods that
 * open screens or change state queue work on the client thread when called elsewhere.
 * <pre>
 * const social = Client.getSocial();
 * Client.runOnMainThread(JavaWrapper.methodToJava(function () {
 *   for (const player of social.getOnlinePlayers()) {
 *     Chat.log(`${player.name}${player.muted ? " (muted)" : ""}`);
 *   }
 * }));
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Misc Helpers")
@SuppressWarnings("unused")
public final class SocialHelper {

    //? if >=26.2 {
    /*/^*
     * Stable identity returned by {@link #getOpenScreen()} while the Friends List is open.
     ^/
    public static final String SCREEN_FRIENDS_LIST = "friends_list";
    *///?}
    /**
     * Stable identity returned by {@link #getOpenScreen()} while the Other Players screen is open.
     */
    public static final String SCREEN_OTHER_PLAYERS = "other_players";
    //? if >=26.4 {
    /*/^*
     * Stable identity returned by {@link #getOpenScreen()} while player options are open.
     ^/
    public static final String SCREEN_PLAYER_OPTIONS = "player_options";
    *///?}

    private final Minecraft mc = Minecraft.getInstance();

    //? if >=26.2 {
    /*/^*
     * Reports whether Minecraft reports the friends feature as available for this account. This is
     * the account's friends user flag combined with not being in offline developer mode; it is not
     * the user's friend-list toggle. Use {@link #isFriendListEnabled()} for that state.
     *
     * @return {@code true} when the account reports friends as available
     ^/
    public boolean isFriendsEnabled() {
        requireClientThread();
        return mc.friendsEnabled();
    }

    /^*
     * Reports whether the friend list is currently enabled. This can differ from
     * {@link #isFriendsEnabled()} after the user turns the list off.
     *
     * @return {@code true} when the friend list is enabled
     ^/
    public boolean isFriendListEnabled() {
        requireClientThread();
        return mc.getPlayerSocialManager().isFriendListEnabled();
    }

    /^*
     * Reports whether the client currently accepts incoming friend requests.
     *
     * @return {@code true} when friend requests are allowed
     ^/
    public boolean isAllowFriendRequests() {
        requireClientThread();
        return mc.getPlayerSocialManager().isAllowFriendRequests();
    }

    /^*
     * Returns the friend service state as a lower-case name, such as {@code "loading"} or
     * {@code "success"}.
     *
     * @return the friend list state
     ^/
    public String getFriendListState() {
        requireClientThread();
        return mc.getPlayerSocialManager().getFriendListState().name().toLowerCase(Locale.ROOT);
    }

    /^*
     * Returns the current friend list. The list is empty until the friend service has loaded.
     * Presence is {@code "unknown"} when the service has not reported it yet.
     *
     * @return read-only friend snapshots
     ^/
    public List<PlayerSnapshot> getFriends() {
        requireClientThread();
        PlayerSocialManager manager = mc.getPlayerSocialManager();
        Map<UUID, String> presence = presenceByPlayer();
        List<PlayerSnapshot> result = new ArrayList<>();
        for (PlayerSocialManager.PlayerData friend : manager.getFriends()) {
            result.add(snapshot(friend.id(), friend.name(), presence.getOrDefault(friend.id(), "unknown")));
        }
        return result;
    }

    /^*
     * Returns pending incoming friend requests. Presence is {@code "unknown"} when the service has
     * not reported it yet.
     *
     * @return read-only request snapshots
     ^/
    public List<PlayerSnapshot> getIncomingRequests() {
        requireClientThread();
        PlayerSocialManager manager = mc.getPlayerSocialManager();
        Map<UUID, String> presence = presenceByPlayer();
        List<PlayerSnapshot> result = new ArrayList<>();
        for (PlayerSocialManager.PlayerData request : manager.getIncomingRequests()) {
            result.add(snapshot(request.id(), request.name(), presence.getOrDefault(request.id(), "unknown")));
        }
        return result;
    }

    /^*
     * Returns pending outgoing friend requests. Presence is {@code "unknown"} when the service has
     * not reported it yet.
     *
     * @return read-only request snapshots
     ^/
    public List<PlayerSnapshot> getOutgoingRequests() {
        requireClientThread();
        PlayerSocialManager manager = mc.getPlayerSocialManager();
        Map<UUID, String> presence = presenceByPlayer();
        List<PlayerSnapshot> result = new ArrayList<>();
        for (PlayerSocialManager.PlayerData request : manager.getOutgoingRequests()) {
            result.add(snapshot(request.id(), request.name(), presence.getOrDefault(request.id(), "unknown")));
        }
        return result;
    }
    *///?}

    /**
     * Returns players in the current connection's player list, excluding the local player. The
     * native Other Players screen is only available on a multiplayer server, so this returns an
     * empty list in a single-player world that is not published to LAN. Each entry reports
     * presence {@code "online"}.
     *
     * @return online player snapshots, or an empty list when not on a multiplayer server
     */
    public List<PlayerSnapshot> getOnlinePlayers() {
        requireClientThread();
        ClientPacketListener connection = mc.getConnection();
        if (connection == null || !isMultiplayerServer()) {
            return new ArrayList<>();
        }
        List<PlayerSnapshot> result = new ArrayList<>();
        for (UUID id : connection.getOnlinePlayerIds()) {
            if (mc.isLocalPlayer(id)) {
                continue;
            }
            PlayerInfo info = connection.getPlayerInfo(id);
            if (info != null) {
                result.add(snapshot(id, profileName(info.getProfile()), "online"));
            }
        }
        return result;
    }

    //? if >=1.21.10 {
    /*/^*
     * Returns players the client has seen in the current connection or in signed chat messages:
     * the same union the native Other Players list builds for its All page. The local player is
     * excluded unless the game's social-interaction debug flag is set. Entries that are still in
     * the connection's player list report {@code "online"}; the rest report {@code "offline"}.
     * Unsigned or system chat is not included.
     *
     * @return recently seen player snapshots, or an empty list when no connection exists
     * @since 2.4.0
     ^/
    public List<PlayerSnapshot> getRecentlySeenPlayers() {
        requireClientThread();
        ClientPacketListener connection = mc.getConnection();
        if (connection == null) {
            return new ArrayList<>();
        }
        Set<UUID> online = new HashSet<>(connection.getOnlinePlayerIds());
        Map<UUID, String> names = new LinkedHashMap<>();
        for (Map.Entry<UUID, PlayerInfo> entry : connection.getSeenPlayers().entrySet()) {
            names.put(entry.getKey(), entry.getValue().getProfile().name());
        }
        //? if >=26.4 {
        /^for (Map.Entry<UUID, GameProfile> entry : SocialInteractionsPlayerList
                .collectProfilesFromChatLog(mc.getReportingContext().chatLog()).entrySet()) {
            names.putIfAbsent(entry.getKey(), entry.getValue().name());
        }
        ^///?} else {
        var chatLog = mc.getReportingContext().chatLog();
        for (int index = chatLog.end(); index >= chatLog.start(); index--) {
            if (chatLog.lookup(index) instanceof LoggedChatMessage.Player message && message.message().hasSignature()) {
                names.putIfAbsent(message.profileId(), message.profile().name());
            }
        }
        //?}
        List<PlayerSnapshot> result = new ArrayList<>();
        for (Map.Entry<UUID, String> entry : names.entrySet()) {
            if (!SharedConstants.DEBUG_SOCIAL_INTERACTIONS && mc.isLocalPlayer(entry.getKey())) {
                continue;
            }
            result.add(snapshot(entry.getKey(), entry.getValue(), online.contains(entry.getKey()) ? "online" : "offline"));
        }
        return result;
    }
    *///?}

    /**
     * Returns online players that the account's block list currently marks as blocked. This
     * matches the native Other Players Blocked page: muted players and offline players are not
     * included. While the block list refresh is still pending, this returns an empty list instead
     * of waiting for it; call it again after the refresh to see blocked players.
     *
     * @return blocked online player snapshots, or an empty list when the list is unavailable
     * @since 2.4.0
     */
    public List<PlayerSnapshot> getBlockedPlayers() {
        requireClientThread();
        ClientPacketListener connection = mc.getConnection();
        if (connection == null || !isMultiplayerServer()) {
            return new ArrayList<>();
        }
        PlayerSocialManager manager = mc.getPlayerSocialManager();
        IPlayerSocialManager access = (IPlayerSocialManager) manager;
        if (!access.jsmacros_isBlockListReady()) {
            return new ArrayList<>();
        }
        List<PlayerSnapshot> result = new ArrayList<>();
        for (UUID id : connection.getOnlinePlayerIds()) {
            if (mc.isLocalPlayer(id) || !access.jsmacros_isBlockedNow(id)) {
                continue;
            }
            PlayerInfo info = connection.getPlayerInfo(id);
            if (info != null) {
                result.add(snapshot(id, profileName(info.getProfile()), "online"));
            }
        }
        return result;
    }

    //? if >=26.2 {
    /*/^*
     * Returns the client's presence-sharing option: {@code "none"}, {@code "limited"}, or
     * {@code "all"}.
     *
     * @return the serialized presence-sharing value
     ^/
    public String getPresenceSharing() {
        requireClientThread();
        return mc.options.sharePresence().get().getSerializedName();
    }
    *///?}

    /**
     * Returns a stable identity for the social screen that is open.
     *
     * @return {@code "other_players"}, {@code "friends_list"} on 26.2 and later,
     *         {@code "player_options"} on 26.4 and later, or {@code null} for other screens
     */
    public @Nullable String getOpenScreen() {
        requireClientThread();
        Screen screen = GuiCompat.screen(mc);
        //? if >=26.2 {
        /*if (screen instanceof FriendsOverlayScreen) {
            return SCREEN_FRIENDS_LIST;
        }
        *///?}
        if (screen instanceof SocialInteractionsScreen) {
            return SCREEN_OTHER_PLAYERS;
        }
        //? if >=26.4 {
        /*if (screen instanceof PlayerOptionsScreen) {
            return SCREEN_PLAYER_OPTIONS;
        }
        *///?}
        return null;
    }

    /**
     * Returns the selected tab or page of the open social screen. Other Players reports
     * {@code "all"}, {@code "muted"}, or {@code "blocked"}; the Friends List reports
     * {@code "friends"} or {@code "requests"}.
     *
     * @return the selected tab identity, or {@code null} when no social screen is open
     */
    public @Nullable String getOpenTab() {
        requireClientThread();
        Screen screen = GuiCompat.screen(mc);
        if (screen instanceof SocialInteractionsScreen interactions) {
            return ((ISocialInteractionsScreen) interactions).jsmacros_getPage();
        }
        //? if >=26.2 {
        /*if (screen instanceof FriendsOverlayScreen friends) {
            return ((IFriendsOverlayScreen) friends).jsmacros_getTab();
        }
        *///?}
        return null;
    }

    /**
     * Returns the text currently in the open social screen's search field. The Friends List uses
     * the active tab's filter on 26.4 and later, which the game stores in lower case.
     *
     * @return the search text, an empty string when the screen has no active search field, or
     *         {@code null} when no social screen is open
     */
    public @Nullable String getSearchText() {
        requireClientThread();
        Screen screen = GuiCompat.screen(mc);
        if (screen instanceof SocialInteractionsScreen interactions) {
            return ((ISocialInteractionsScreen) interactions).jsmacros_getSearch();
        }
        //? if >=26.2 {
        /*if (screen instanceof FriendsOverlayScreen friends) {
            return ((IFriendsOverlayScreen) friends).jsmacros_getSearch();
        }
        *///?}
        return null;
    }

    //? if >=26.4 {
    /*/^*
     * Returns the selected sort order for the open social screen: {@code "presence"} or
     * {@code "alphabetical"}. The Friends List's requests tab has no sort order.
     *
     * @return the sort order, or {@code null} when the open screen has none
     ^/
    public @Nullable String getSort() {
        requireClientThread();
        Screen screen = GuiCompat.screen(mc);
        if (screen instanceof SocialInteractionsScreen interactions) {
            return ((ISocialInteractionsScreen) interactions).jsmacros_getSort();
        }
        if (screen instanceof FriendsOverlayScreen friends) {
            return ((IFriendsOverlayScreen) friends).jsmacros_getSort();
        }
        return null;
    }
    *///?}

    //? if >=26.2 {
    /*/^*
     * Opens or closes the Friends List using the same action as the native key. The game checks
     * whether the screen can open and can show a confirmation when the friend list is disabled.
     *
     * @return {@code true} when the native action succeeds on the client thread or when a request
     *         was queued from a script thread; the screen may open after confirmation
     ^/
    public boolean openFriendsList() {
        MixinMinecraftSocial social = (MixinMinecraftSocial) mc;
        if (mc.isSameThread()) {
            return social.jsmacros_toggleFriendsScreen();
        }
        mc.execute(social::jsmacros_toggleFriendsScreen);
        return true;
    }
    *///?}

    /**
     * Opens the native Other Players screen. Like the native key, this requires a multiplayer
     * server unless the game's social-interaction debug flag is set; a local single-player world
     * without LAN publishing is not enough. The native screen has no background screen, so closing
     * it returns to the game. The world, player and connection are checked again on the client
     * thread before the screen opens.
     *
     * @return {@code true} when the request was accepted
     */
    public boolean openOtherPlayers() {
        if (!canOpenOtherPlayers()) {
            return false;
        }
        if (mc.isSameThread()) {
            return openOtherPlayersOnClient();
        }
        mc.execute(this::openOtherPlayersOnClient);
        return true;
    }

    private boolean openOtherPlayersOnClient() {
        if (!canOpenOtherPlayers()) {
            return false;
        }
        GuiCompat.setScreen(mc, new SocialInteractionsScreen());
        return true;
    }

    private boolean canOpenOtherPlayers() {
        return mc.player != null && mc.getConnection() != null
                && (isMultiplayerServer() || SharedConstants.DEBUG_SOCIAL_INTERACTIONS);
    }

    private boolean isMultiplayerServer() {
        return ((MixinMinecraftSocial) mc).jsmacros_isMultiplayerServer();
    }

    //? if >=26.4 {
    /*/^*
     * Opens native player options for an online player in the current connection's player list,
     * using the same screen the native Other Players list opens. Closing it returns to the
     * currently open screen, which is the social screen when called from that list. Offline
     * friends and recently seen players are not resolved by this method.
     *
     * @param playerId the player's UUID string
     * @return {@code true} when the player was found and the screen request was accepted, or when
     *         the request was queued from another thread; the player may leave before it runs
     * @throws IllegalArgumentException if {@code playerId} is not a UUID
     ^/
    public boolean openPlayerOptions(String playerId) {
        UUID id = parseId(playerId);
        if (mc.getConnection() == null) {
            return false;
        }
        if (mc.isSameThread()) {
            return openPlayerOptionsOnClient(id);
        }
        mc.execute(() -> openPlayerOptionsOnClient(id));
        return true;
    }

    private boolean openPlayerOptionsOnClient(UUID id) {
        ClientPacketListener connection = mc.getConnection();
        if (connection == null) {
            return false;
        }
        PlayerInfo info = connection.getPlayerInfo(id);
        if (info == null) {
            return false;
        }
        boolean hasRecentMessages = SocialInteractionsPlayerList
                .collectProfilesFromChatLog(mc.getReportingContext().chatLog()).containsKey(id);
        Screen current = GuiCompat.screen(mc);
        GuiCompat.setScreen(mc, new PlayerOptionsScreen(current, id, info.getProfile().name(),
                new FriendsListActions(mc), info::getSkin, true, info.hasVerifiableChat(), hasRecentMessages));
        return true;
    }
    *///?}

    /**
     * Reports whether the client has muted a player. Muting is client-side and does not contact
     * the server or wait for the account block list.
     *
     * @param playerId the player's UUID string
     * @return {@code true} when the player is in the client's hidden-player set
     * @throws IllegalArgumentException if {@code playerId} is not a UUID
     */
    public boolean isMuted(String playerId) {
        requireClientThread();
        return mc.getPlayerSocialManager().isHidden(parseId(playerId));
    }

    /**
     * Returns the UUIDs of players muted by the client, sorted for stable output.
     *
     * @return the muted players' UUID strings
     */
    public List<String> getMutedPlayers() {
        requireClientThread();
        List<String> result = new ArrayList<>();
        for (UUID id : mc.getPlayerSocialManager().getHiddenPlayers()) {
            result.add(id.toString());
        }
        result.sort(String::compareTo);
        return result;
    }

    /**
     * Mutes a player by adding them to the client's hidden-player set.
     *
     * @param playerId the player's UUID string
     * @throws IllegalArgumentException if {@code playerId} is not a UUID
     */
    public void mute(String playerId) {
        UUID id = parseId(playerId);
        runOnClient(() -> mc.getPlayerSocialManager().hidePlayer(id));
    }

    /**
     * Unmutes a player by removing them from the client's hidden-player set.
     *
     * @param playerId the player's UUID string
     * @throws IllegalArgumentException if {@code playerId} is not a UUID
     */
    public void unmute(String playerId) {
        UUID id = parseId(playerId);
        runOnClient(() -> mc.getPlayerSocialManager().showPlayer(id));
    }

    //? if >=26.2 {
    /*/^*
     * Sends a friend request through the vanilla social manager. The callback receives the
     * lower-case vanilla result code, such as {@code "success"} or {@code "too_many_requests"},
     * or {@code "error"} if the request completed exceptionally. The manager keeps its native
     * failure toast and friend-list refresh behavior.
     *
     * @param player a player name, or a UUID string on 26.4 and later
     * @param callback receives the result code when the request completes
     ^/
    public void sendFriendRequest(String player, MethodWrapper<String, Object, Object, ?> callback) {
        runOnClient(() -> {
            PlayerSocialManager manager = mc.getPlayerSocialManager();
            //? if >=26.4 {
            /^UUID id = tryParseId(player);
            complete(id == null ? manager.sendFriendRequest(player) : manager.sendFriendRequest(id), callback);
            ^///?} else {
            complete(manager.sendFriendRequest(player), callback);
            //?}
        });
    }

    /^*
     * Removes a friend through the vanilla social manager.
     *
     * @param playerId the player's UUID string
     * @param callback receives the lower-case result code or {@code "error"}
     * @throws IllegalArgumentException if {@code playerId} is not a UUID
     ^/
    public void removeFriend(String playerId, MethodWrapper<String, Object, Object, ?> callback) {
        UUID id = parseId(playerId);
        runOnClient(() -> complete(mc.getPlayerSocialManager().removeFriend(id), callback));
    }

    /^*
     * Accepts an incoming friend request through the vanilla social manager.
     *
     * @param playerId the player's UUID string
     * @param callback receives the lower-case result code or {@code "error"}
     * @throws IllegalArgumentException if {@code playerId} is not a UUID
     ^/
    public void acceptIncomingFriendRequest(String playerId, MethodWrapper<String, Object, Object, ?> callback) {
        UUID id = parseId(playerId);
        runOnClient(() -> complete(mc.getPlayerSocialManager().acceptIncomingFriendRequest(id), callback));
    }

    /^*
     * Declines an incoming friend request through the vanilla social manager.
     *
     * @param playerId the player's UUID string
     * @param callback receives the lower-case result code or {@code "error"}
     * @throws IllegalArgumentException if {@code playerId} is not a UUID
     ^/
    public void declineIncomingFriendRequest(String playerId, MethodWrapper<String, Object, Object, ?> callback) {
        UUID id = parseId(playerId);
        runOnClient(() -> complete(mc.getPlayerSocialManager().declineIncomingFriendRequest(id), callback));
    }

    /^*
     * Revokes an outgoing friend request through the vanilla social manager.
     *
     * @param playerId the player's UUID string
     * @param callback receives the lower-case result code or {@code "error"}
     * @throws IllegalArgumentException if {@code playerId} is not a UUID
     ^/
    public void revokeOutgoingFriendRequest(String playerId, MethodWrapper<String, Object, Object, ?> callback) {
        UUID id = parseId(playerId);
        runOnClient(() -> complete(mc.getPlayerSocialManager().revokeOutgoingFriendRequest(id), callback));
    }

    private Map<UUID, String> presenceByPlayer() {
        var latest = mc.getPlayerSocialManager().getPresenceHandler().getLatestPresence();
        Map<UUID, String> result = new HashMap<>();
        for (var status : latest.presence()) {
            result.put(status.profileId(), status.status().name().toLowerCase(Locale.ROOT));
        }
        return result;
    }

    private void complete(CompletableFuture<? extends Enum<?>> future, MethodWrapper<String, Object, Object, ?> callback) {
        future.whenComplete((result, error) -> {
            // A callback owned by a closed run cannot execute; do not log a context-closed failure.
            if (callback.getCtx() != null && callback.getCtx().isContextClosed()) {
                return;
            }
            String code = error != null || result == null ? "error" : result.name().toLowerCase(Locale.ROOT);
            // Run the script callback on the script worker pool, not the render thread.
            JsMacrosClient.clientCore.threadPool.runTask(() -> {
                if (callback.getCtx() != null && callback.getCtx().isContextClosed()) {
                    return;
                }
                try {
                    callback.accept(code);
                } catch (Throwable failure) {
                    if (!(failure instanceof BaseScriptContext.ScriptContextClosedException)) {
                        JsMacrosClient.clientCore.profile.logError(failure);
                    }
                }
            });
        });
    }
    *///?}

    private static String profileName(GameProfile profile) {
        //? if >1.21.8 {
        /*return profile.name();
        *///?} else {
        return profile.getName();
        //?}
    }

    private PlayerSnapshot snapshot(UUID id, String name, String presence) {
        return new PlayerSnapshot(id.toString(), name, presence, mc.getPlayerSocialManager().isHidden(id));
    }

    private void requireClientThread() {
        if (!mc.isSameThread()) {
            throw new IllegalStateException("Social state must be read on the client thread; use Client.runOnMainThread(...)");
        }
    }

    private void runOnClient(Runnable action) {
        if (mc.isSameThread()) {
            action.run();
        } else {
            mc.execute(action);
        }
    }

    private static UUID parseId(String playerId) {
        try {
            return UUID.fromString(playerId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid player UUID: " + playerId, e);
        }
    }

    //? if >=26.4 {
    /*private static @Nullable UUID tryParseId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    *///?}

    /**
     * A read-only copy of one player or friend entry.
     */
    public static final class PlayerSnapshot {

        /**
         * Player profile UUID in dashed form.
         */
        public final String id;

        /**
         * Profile name shown by the social screen.
         */
        public final String name;

        /**
         * Lower-case presence value, such as {@code "online"}, {@code "offline"}, or
         * {@code "playing_server"}. Friends and requests use the friend service's latest
         * presence and report {@code "unknown"} when it has not arrived; players in the Other
         * Players list report {@code "online"}. Recently seen players report {@code "online"} or
         * {@code "offline"} from the current connection.
         */
        public final String presence;

        /**
         * Whether the client has muted this player.
         */
        public final boolean muted;

        private PlayerSnapshot(String id, String name, String presence, boolean muted) {
            this.id = id;
            this.name = name;
            this.presence = presence;
            this.muted = muted;
        }

    }

}
